package browserhistory.util;

public class Text {
    public static final String DOTS = "...";
    public static final int MAX_URL_LENGTH = 100;

    public static String shorten(String text, int max) {
        if (text.length() > max) {
            return text.substring(0, max - DOTS.length()) + DOTS;
        }
        return text;
    }

    public static String urlProblem(String url) {
        if (url.isEmpty()) {
            return "Input cannot be empty.";
        }
        if (url.length() > MAX_URL_LENGTH) {
            return "URL is too long (max " + MAX_URL_LENGTH + " characters).";
        }
        if (hasWhitespace(url)) {
            return "URL cannot contain spaces.";
        }
        return "";
    }

    private static boolean hasWhitespace(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.isWhitespace(text.charAt(i))) {
                return true;
            }
        }
        return false;
    }
}
