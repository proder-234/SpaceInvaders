package spaceinvaders.menu;

import spaceinvaders.core.GameState;
import spaceinvaders.util.GameExceptions;
import spaceinvaders.util.SoundManager;
import spaceinvaders.util.SoundManager.BackgroundTrack;

import java.io.File;
import java.io.FileNotFoundException;

import javax.swing.event.ChangeListener;
import java.awt.*;
import java.util.Hashtable;

import javax.swing.*;
import java.util.EnumMap;
import java.util.Map;

public class AudioMenu extends JMenu {

    private final GameState state;
    private JMenuItem bgmPauseItem;
    private JMenuItem bgmResumeItem;
    private JMenuItem bgmStopItem;
    private JMenuItem bgmStartItem;
    private final ButtonGroup bgmTrackGroup = new ButtonGroup();
    private final Map<BackgroundTrack, JRadioButtonMenuItem> bgmTrackItems = new EnumMap<>(BackgroundTrack.class);

    public AudioMenu(GameState state) {
    super("Music");
    this.state = state;

    add(createVolumeItem());

    bgmPauseItem = new JMenuItem("Pause");
    bgmPauseItem.addActionListener(e -> state.getSoundManager().pauseBackgroundMusic());
    add(bgmPauseItem);

    bgmResumeItem = new JMenuItem("Resume");
    bgmResumeItem.addActionListener(e -> state.getSoundManager().resumeBackgroundMusic());
    add(bgmResumeItem);

    bgmStopItem = new JMenuItem("Stop");
    bgmStopItem.addActionListener(e -> state.getSoundManager().stopBackgroundMusic());
    add(bgmStopItem);

    bgmStartItem = new JMenuItem("Start");
    bgmStartItem.addActionListener(e -> state.getSoundManager().startBackgroundMusic());
    add(bgmStartItem);

    addSeparator();
    add(createTrackMenu());

    addMenuListener(new javax.swing.event.MenuListener() {
        @Override public void menuSelected(javax.swing.event.MenuEvent e) {
            refreshBackgroundMusicMenuItems();
            refreshBackgroundTrackSelection();
        }
        @Override public void menuDeselected(javax.swing.event.MenuEvent e) {}
        @Override public void menuCanceled(javax.swing.event.MenuEvent e) {}
    });
}

    private JMenuItem createVolumeItem() {
        JMenuItem item = new JMenuItem("Volume");
        item.addActionListener(e -> showVolumeDialog());
        return item;
    }

    private void showVolumeDialog() {
        SoundManager sm = state.getSoundManager();
        JSlider slider = new JSlider(0, 100, (int) (sm.getVolume() * 100));
        slider.setMajorTickSpacing(25);
        slider.setMinorTickSpacing(5);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);

        Hashtable<Integer, JLabel> labels = new Hashtable<>();
        labels.put(0,   new JLabel("0%"));
        labels.put(25,  new JLabel("25%"));
        labels.put(50,  new JLabel("50%"));
        labels.put(75,  new JLabel("75%"));
        labels.put(100, new JLabel("100%"));
        slider.setLabelTable(labels);

        slider.addChangeListener(ce -> sm.setVolume(slider.getValue() / 100.0));

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(new JLabel("Master volume (background music):"), BorderLayout.NORTH);
        panel.add(slider, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(null, panel, "Volume", JOptionPane.PLAIN_MESSAGE);
    }

    private JMenu createPlaybackMenu() {
        JMenu playbackMenu = new JMenu("Playback");
        playbackMenu.setToolTipText("Pause, resume, stop, or start the music thread.");

        bgmPauseItem = new JMenuItem("Pause");
        bgmPauseItem.addActionListener(e -> state.getSoundManager().pauseBackgroundMusic());
        playbackMenu.add(bgmPauseItem);

        bgmResumeItem = new JMenuItem("Resume");
        bgmResumeItem.addActionListener(e -> state.getSoundManager().resumeBackgroundMusic());
        playbackMenu.add(bgmResumeItem);

        bgmStopItem = new JMenuItem("Stop");
        bgmStopItem.addActionListener(e -> state.getSoundManager().stopBackgroundMusic());
        playbackMenu.add(bgmStopItem);

        bgmStartItem = new JMenuItem("Start");
        bgmStartItem.addActionListener(e -> state.getSoundManager().startBackgroundMusic());
        playbackMenu.add(bgmStartItem);

        return playbackMenu;
    }

    private void refreshBackgroundMusicMenuItems() {
        SoundManager sm = state.getSoundManager();
        boolean alive  = sm.isBackgroundMusicThreadAlive();
        boolean want   = sm.isBackgroundMusicUserEnabled();
        boolean paused = sm.isBackgroundMusicPaused();
        boolean playing = alive && want && !paused;
        bgmPauseItem.setEnabled(playing);
        bgmResumeItem.setEnabled(paused);
        bgmStopItem.setEnabled(alive && want);
        bgmStartItem.setEnabled(!want || !alive);
    }

    private JMenu createTrackMenu() {
    JMenu bgmTrackMenu = new JMenu("Track");

    for (BackgroundTrack track : BackgroundTrack.values()) {
        if (track == BackgroundTrack.CUSTOM) continue;
        JRadioButtonMenuItem trackItem = new JRadioButtonMenuItem(track.getLabel());
        trackItem.setSelected(state.getSoundManager().getBackgroundTrack() == track);
        trackItem.addActionListener(e -> {
            SoundManager sm = state.getSoundManager();
            sm.setBackgroundTrack(track);
            sm.startBackgroundMusic();
        });
        bgmTrackGroup.add(trackItem);
        bgmTrackItems.put(track, trackItem);
        bgmTrackMenu.add(trackItem);
    }

    bgmTrackMenu.addSeparator();
    JMenuItem customTrackItem = new JMenuItem("Custom file or URL");
    customTrackItem.setToolTipText("Looping music from a local path or http(s) URL.");
    customTrackItem.addActionListener(e -> chooseCustomBackgroundMusic());
    bgmTrackMenu.add(customTrackItem);

    return bgmTrackMenu;
}

    private void refreshBackgroundTrackSelection() {
        BackgroundTrack selected = state.getSoundManager().getBackgroundTrack();
        if (selected == BackgroundTrack.CUSTOM) {
            bgmTrackGroup.clearSelection();
            return;
        }
        JRadioButtonMenuItem selectedItem = bgmTrackItems.get(selected);
        if (selectedItem != null) selectedItem.setSelected(true);
    }

    private void chooseCustomBackgroundMusic() {
        String input = JOptionPane.showInputDialog(
                null,
                "Enter local path or URL for looping music:");
        if (input == null || input.trim().isEmpty()) return;
        input = input.trim();
        SoundManager sm = state.getSoundManager();
        boolean loaded;
        if (input.startsWith("http://") || input.startsWith("https://")) {
            loaded = sm.loadCustomBackgroundTrackFromUrl(input);
            if (!loaded) {
                GameExceptions.handleAudioUrlInvalid(input);

                return;
            }
        } else {
            try {
                File file = new File(input);
                if (!file.exists()) throw new FileNotFoundException("File not found: " + input);
                loaded = sm.loadCustomBackgroundTrack(file);
                if (!loaded) {
                    GameExceptions.handleAudioFileInvalid(input);
                    return;
                }
            } catch (FileNotFoundException ex) {
                GameExceptions.handleAudioFileNotFound(ex);
                return;
            }
        }
        sm.setBackgroundTrack(BackgroundTrack.CUSTOM);
        sm.startBackgroundMusic();
        JOptionPane.showMessageDialog(null,
                "Now playing custom music loop:\n" + sm.getCustomBackgroundSource(),
                "Background music",
                JOptionPane.INFORMATION_MESSAGE);
    }

}