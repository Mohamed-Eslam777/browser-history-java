public class Text {
    public static String shorten(String text, int max) {
        if (text.length() > max) {
            return text.substring(0, max - 3) + "...";
        }
        return text;
    }
}
