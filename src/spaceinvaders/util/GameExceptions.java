package spaceinvaders.util;

import javax.swing.*;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URISyntaxException;

public class GameExceptions {
    public static void showErrorDialog(String message) {
        log("ERROR", message, null);
        showDialog("Error", message);
    }

    public static void handleUnexpectedGameError(String context, Exception e) {
        log("FATAL", "Unexpected error in " + context, e);
        showDialog("Unexpected Error",
                "An unexpected error occurred in the game engine.\n\n"
                + "The game may be unstable. Try restarting.\n\n"
                + "Context: " + context + "\n"
                + detail(e));
    }

    private static void log(String category, String message, Exception cause) {
        System.err.println("[SpaceInvaders][" + category + "] " + message);
        if (cause != null) cause.printStackTrace(System.err);
    }

    private static String detail(Exception e) {
        if (e == null) return "";
        String msg = e.getMessage();
        return "Details: " + (msg != null ? msg : e.getClass().getSimpleName());
    }

    private static void showDialog(String title, String message) {
        if (SwingUtilities.isEventDispatchThread()) {
            JOptionPane.showMessageDialog(null, message, title, JOptionPane.ERROR_MESSAGE);
        } else {
            SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(null, message, title, JOptionPane.ERROR_MESSAGE));
        }
    }

                //Image loading exceptions
    public static void handleDefaultImageLoadFailure(String imageType, IOException e) {
        log("IMAGE", "Default " + imageType + " image could not be loaded", e);
        showDialog("Image Error",
                "Could not load the default " + imageType + " image.\n\n"
                + "The game will continue but the sprite may be missing.\n"
                + detail(e));
    }

    public static void handleImageUrlInvalid(String url) {
        log("IMAGE", "URL does not point to a valid image: " + url, null);
        showDialog("Invalid Image URL",
                "The URL does not point to a recognised image:\n"
                + url + "\n\n"
                + "Supported formats: PNG, JPG, GIF, BMP.\n"
                + "The previous image has been kept.");
    }

    public static void handleImageUrlSyntaxError(String url, URISyntaxException e) {
        log("IMAGE", "Bad URL syntax: " + url, e);
        showDialog("Invalid URL",
                "The URL you entered is not valid:\n"
                + url + "\n\n"
                + "Make sure it starts with http:// or https://\n"
                + detail(e));
    }

    public static void handleImageMalformedUrl(String url, MalformedURLException e) {
        log("IMAGE", "Malformed URL: " + url, e);
        showDialog("Malformed URL",
                "The URL you entered could not be parsed:\n"
                + url + "\n\n"
                + detail(e));
    }

    public static void handleImageFileReadFailure(String path, IOException e) {
        log("IMAGE", "Cannot read image file: " + path, e);
        showDialog("Image File Error",
                "Could not read the image file:\n"
                + path + "\n\n"
                + "Make sure the file is a valid PNG, JPG, GIF or BMP.\n"
                + detail(e));
    }

    public static void handleImageFileNotFound(FileNotFoundException e) {
        log("IMAGE", "Image file not found", e);
        showDialog("File Not Found",
                "The file could not be found:\n\n"
                + e.getMessage() + "\n\n"
                + "Please check the path and try again.");
    }

    public static void handleImageUrlLoadFailure(String url, IOException e) {
        log("IMAGE", "Failed to load image from URL: " + url, e);
        showDialog("Image Download Failed",
                "Could not load the image from:\n"
                + url + "\n\n"
                + "Check your internet connection or try a different URL.\n"
                + detail(e));
    }

            //Audio loading exceptions
    public static void handleAudioUrlInvalid(String input) {
        log("AUDIO", "Invalid or unsupported audio URL: " + input, null);
        showDialog("Invalid Audio URL",
                "The URL or content is not a supported audio format:\n"
                + input + "\n\n"
                + "Supported formats: WAV, AIFF, AU.\n"
                + "The previous audio has been kept.");
    }

    public static void handleAudioFileInvalid(String input) {
        log("AUDIO", "Unsupported or invalid audio file: " + input, null);
        showDialog("Unsupported Audio File",
                "The file is not a supported audio format:\n"
                + input + "\n\n"
                + "Please use a WAV file (PCM, 8-bit or 16-bit).\n"
                + "The previous audio has been kept.");
    }

    public static void handleAudioFileNotFound(FileNotFoundException e) {
        log("AUDIO", "Audio file not found", e);
        showDialog("Audio File Not Found",
                "The audio file could not be found:\n\n"
                + e.getMessage() + "\n\n"
                + "Please check the path and try again.");
    }

            //High score exceptions
    public static void handleHighScoreLoadFailure(IOException e) {
        log("SCORES", "Cannot load high scores", e);
        showDialog("High Scores Unavailable",
                "Your saved high scores could not be loaded.\n\n"
                + "The leaderboard will start fresh this session.\n"
                + detail(e));
    }

    public static void handleHighScoreSaveFailure(IOException e) {
        log("SCORES", "Cannot save high scores", e);
        showDialog("Could Not Save Score",
                "Your score could not be saved to disk.\n\n"
                + "The leaderboard will not be updated this session.\n"
                + detail(e));
    }
}