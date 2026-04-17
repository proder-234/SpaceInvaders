package spaceinvaders.util;

import javax.swing.*;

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
}