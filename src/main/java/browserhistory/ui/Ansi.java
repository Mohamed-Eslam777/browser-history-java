package browserhistory.ui;

public class Ansi {
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String CYAN = "\u001B[36m";
    public static final String GRAY = "\u001B[90m";
    public static final String OPEN_SCREEN = "\u001B[?1049h";
    public static final String CLOSE_SCREEN = "\u001B[?1049l";
    public static final String CLEAR = "\u001B[2J\u001B[H";

    public static void enable() {
        try {
            new ProcessBuilder("cmd", "/c", "").inheritIO().start().waitFor();
        } catch (Exception e) {
            return;
        }
    }
}
