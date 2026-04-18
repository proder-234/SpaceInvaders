package spaceinvaders.util;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.UnsupportedAudioFileException;

public class SoundManager {

    public enum BackgroundTrack {
    RETRO_CONSOLE("8-bit Console", "/spaceinvaders/resources/BGMusic/8-bit-console.wav"),
    COMPUTER_GAME("Computer Game", "/spaceinvaders/resources/BGMusic/computer-game.wav"),
    THE_MOUNTAIN ("The Mountain",  "/spaceinvaders/resources/BGMusic/the-mountain.wav"),
    CUSTOM       ("Custom",        null);

    private final String label;
    private final String resourcePath;
    BackgroundTrack(String label, String path) { this.label = label; this.resourcePath = path; }
    public String getLabel()        { return label; }
    public String getResourcePath() { return resourcePath; }
}

    private volatile boolean muted = false;

    public boolean isMuted() { return muted; }
    public void toggleMute() { muted = !muted; }

    private static final double BGM_VOLUME_SCALE  = 0.32;
    private static final int    BGM_CHUNK_BYTES   = 4096;
    private volatile double volume = 1.0;

    private volatile boolean        bgmEnabled    = true;
    private volatile boolean        bgmPaused     = false;
    private volatile Thread         bgmThread;
    private volatile BackgroundTrack bgmTrack     = BackgroundTrack.RETRO_CONSOLE;
    private volatile byte[]         customBgmData;
    private volatile String         customBgmSource;

    private static final float SAMPLE_RATE = 22050f;
    /** 16-bit signed LE mono — used for playback (8-bit SourceDataLine is often unavailable on macOS). */
    private static final AudioFormat PCM_SIGNED_16_MONO = new AudioFormat(
            AudioFormat.Encoding.PCM_SIGNED, SAMPLE_RATE, 16, 1, 2, SAMPLE_RATE, false);

    private final java.util.Map<BackgroundTrack, byte[]> bgmCache = new java.util.HashMap<>();


    private interface StreamSupplier {
        InputStream open() throws IOException;
    }

    private byte[] loadPcm16FromStream(StreamSupplier supplier) {
        try (InputStream input = supplier.open();
             AudioInputStream original = AudioSystem.getAudioInputStream(input);
             AudioInputStream converted = AudioSystem.getAudioInputStream(PCM_SIGNED_16_MONO, original);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int read;
            while ((read = converted.read(buf)) != -1) {
                out.write(buf, 0, read);
            }
            return out.toByteArray();
        } catch (UnsupportedAudioFileException | IOException e) {
            return null;
        }
    }

    private byte[] loadBackgroundTrackPcm16(String resourcePath) {
        if (resourcePath == null || resourcePath.isEmpty()) return null;
        try (InputStream in = SoundManager.class.getResourceAsStream(resourcePath)) {
            if (in == null) return null;
            try (BufferedInputStream buffered = new BufferedInputStream(in);
                 AudioInputStream original = AudioSystem.getAudioInputStream(buffered);
                 AudioInputStream converted = AudioSystem.getAudioInputStream(PCM_SIGNED_16_MONO, original);
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192];
                int read;
                while ((read = converted.read(buf)) != -1) {
                    out.write(buf, 0, read);
                }
                return out.toByteArray();
            }
        } catch (UnsupportedAudioFileException | IOException ignored) {
            return null;
        }
    }

    private byte[] getOrLoadBackgroundTrack(BackgroundTrack track) {
        synchronized (bgmCache) {
            byte[] cached = bgmCache.get(track);
            if (cached != null) return cached;
            byte[] loaded = loadBackgroundTrackPcm16(track.getResourcePath());
            if (loaded != null && loaded.length > 0) {
                bgmCache.put(track, loaded);
            }
            return loaded;
        }
    }


    private byte[] getOrBuildBgmLoop() {
        BackgroundTrack selected = bgmTrack;
        if (selected == BackgroundTrack.CUSTOM) {
            byte[] custom = customBgmData;
            return custom != null ? custom : new byte[0];
        }
        byte[] fromResource = getOrLoadBackgroundTrack(selected);
        return (fromResource != null && fromResource.length > 0) ? fromResource : new byte[0];
    }

    private byte[] applyVolume16(byte[] data, double vol) {
        if (vol >= 0.99) return data;
        byte[] out = new byte[data.length];
        for (int i = 0; i + 1 < data.length; i += 2) {
            int sample = (data[i] & 0xFF) | (data[i + 1] << 8);
            sample = (int) (sample * vol);
            out[i]     = (byte) (sample & 0xFF);
            out[i + 1] = (byte) ((sample >> 8) & 0xFF);
        }
        return out;
    }

    private static int nextBgmChunkLength(int loopBytes, int pos, int maxBytes) {
        int len = Math.min(maxBytes, loopBytes - pos);
        if (len <= 0) return 0;
        if ((len & 1) != 0) len--;
        return len;
    }

    private void runBackgroundMusicLoop() {
        byte[] loop = getOrBuildBgmLoop();
        if (loop.length == 0) return;
        SourceDataLine line = null;
        try {
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, PCM_SIGNED_16_MONO);
            line = (SourceDataLine) AudioSystem.getLine(info);
            line.open(PCM_SIGNED_16_MONO);
            line.start();
            int pos = 0;
            while (bgmEnabled) {
                if (Thread.currentThread().isInterrupted()) break;
                if (bgmPaused) {
                    line.stop();
                    line.flush();
                    while (bgmPaused && bgmEnabled) {
                        try { Thread.sleep(80); }
                        catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
                    }
                    if (!bgmEnabled) break;
                    line.start();
                }
                int len = nextBgmChunkLength(loop.length, pos, BGM_CHUNK_BYTES);
                if (len <= 0) { pos = 0; continue; }
                byte[] chunk = new byte[len];
                System.arraycopy(loop, pos, chunk, 0, len);
                double gain = Math.max(0.0, Math.min(1.0, volume * BGM_VOLUME_SCALE));
                line.write(applyVolume16(chunk, gain), 0, len);
                pos = (pos + len) % loop.length;
            }
        } catch (LineUnavailableException ignored) {
        } finally {
            if (line != null) { line.stop(); line.flush(); line.close(); }
        }
    }

    public double  getVolume()              { return volume; }
    public void    setVolume(double v)      { this.volume = Math.max(0.0, Math.min(1.0, v)); }

    public boolean isBackgroundMusicUserEnabled()  { return bgmEnabled; }
    public boolean isBackgroundMusicPaused()       { return bgmEnabled && bgmPaused; }
    public boolean isBackgroundMusicThreadAlive()  { return bgmThread != null && bgmThread.isAlive(); }

    public synchronized BackgroundTrack getBackgroundTrack() { return bgmTrack; }

    public synchronized void startBackgroundMusic() {
        bgmEnabled = true;
        bgmPaused = false;
        if (bgmThread != null && bgmThread.isAlive()) return;
        bgmThread = new Thread(this::runBackgroundMusicLoop, "SpaceInvaders-BGM");
        bgmThread.setDaemon(true);
        bgmThread.start();
    }

    public void pauseBackgroundMusic() {
        if (bgmThread != null && bgmThread.isAlive()) bgmPaused = true;
    }

    public void resumeBackgroundMusic() {
        if (!bgmEnabled) return;
        bgmPaused = false;
        if (bgmThread == null || !bgmThread.isAlive()) startBackgroundMusic();
    }

    public synchronized void stopBackgroundMusic() {
        bgmEnabled = false;
        bgmPaused = false;
        Thread t = bgmThread;
        if (t != null) {
            t.interrupt();
            try { t.join(2500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            bgmThread = null;
        }
    }

    public synchronized void setBackgroundTrack(BackgroundTrack track) {
        bgmTrack = (track != null) ? track : BackgroundTrack.RETRO_CONSOLE;
        boolean wasEnabled = bgmEnabled;
        boolean wasPaused  = bgmPaused;
        if (bgmThread != null && bgmThread.isAlive()) stopBackgroundMusic();
        if (wasEnabled) {
            startBackgroundMusic();
            if (wasPaused) pauseBackgroundMusic();
        }
    }

    public synchronized boolean loadCustomBackgroundTrack(File file) {
        if (file == null) return false;
        byte[] loaded = loadPcm16FromStream(() -> new BufferedInputStream(new FileInputStream(file)));
        if (loaded == null || loaded.length == 0) return false;
        customBgmData = loaded;
        customBgmSource = file.getAbsolutePath();
        return true;
    }

    public synchronized boolean loadCustomBackgroundTrackFromUrl(String url) {
        try {
            URI uri = new URI(url);
            byte[] loaded = loadPcm16FromStream(() -> new BufferedInputStream(uri.toURL().openStream()));
            if (loaded == null || loaded.length == 0) return false;
            customBgmData = loaded;
            customBgmSource = url;
            return true;
        } catch (URISyntaxException e) { return false; }
    }

    public synchronized String getCustomBackgroundSource() { return customBgmSource; }

    public void shutdown() {
        stopBackgroundMusic();
    }

}