package spaceinvaders.util;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class HighScoreManager {
    private static final int    MAX_ENTRIES = 5;
    private static final String FILE_NAME   = ".spaceinvaders_scores";

    private final Path         filePath;
    private final List<Integer> scores;

    public HighScoreManager() {
        filePath = Paths.get(System.getProperty("user.home"), FILE_NAME);
        scores   = new ArrayList<>();
        load();
    }

    public synchronized List<Integer> getScores()    { return Collections.unmodifiableList(scores); }
    public synchronized int           getHighScore() { return scores.isEmpty() ? 0 : scores.get(0); }

    public synchronized boolean submit(int score) {
        int idx = Collections.binarySearch(scores, score, Comparator.reverseOrder());
        if (idx < 0) idx = -(idx + 1);
        if (idx >= MAX_ENTRIES) return false;
        scores.add(idx, score);
        if (scores.size() > MAX_ENTRIES) scores.subList(MAX_ENTRIES, scores.size()).clear();
        save();
        return true;
    }

    public synchronized void clear() { scores.clear(); save(); }

    private void load() {
        if (!Files.exists(filePath)) return;
        try {
            for (String line : Files.readAllLines(filePath)) {
                String t = line.trim();
                if (!t.isEmpty()) scores.add(Integer.parseInt(t));
            }
            scores.sort(Comparator.reverseOrder());
            if (scores.size() > MAX_ENTRIES)
                scores.subList(MAX_ENTRIES, scores.size()).clear();
        } catch (IOException | NumberFormatException e) {
            IOException ioe = (e instanceof IOException)
                    ? (IOException) e
                    : new IOException(e.getMessage(), e);
            GameExceptions.handleHighScoreLoadFailure(ioe);
            scores.clear();
        }
    }

    private void save() {
        try {
            List<String> lines = new ArrayList<>();
            for (int s : scores) lines.add(String.valueOf(s));
            Files.write(filePath, lines,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            GameExceptions.handleHighScoreSaveFailure(e);
        }
    }
}