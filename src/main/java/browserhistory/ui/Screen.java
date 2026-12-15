package browserhistory.ui;

import browserhistory.core.BrowserHistory;
import browserhistory.util.Text;

public class Screen {
    public static final int LINE_WIDTH = 60;

    private static final int TITLE_PADDING = 4;
    private static final int LABEL_WIDTH = 11;
    private static final int MESSAGE_PADDING = 6;
    private static final int SEARCH_TITLE_WIDTH = 40;

    private BrowserHistory history;
    private String message = "";

    public Screen(BrowserHistory history) {
        this.history = history;
    }

    public void openScreen() {
        System.out.print(Ansi.OPEN_SCREEN);
    }

    public void closeScreen() {
        System.out.print(Ansi.RESET + Ansi.CLOSE_SCREEN);
        System.out.println("Browser History closed.");
    }

    public void drawMainScreen() {
        System.out.print(Ansi.CLEAR);
        titleBar();
        statusBlock();
        menu();
        System.out.println(message);
        System.out.print("history> ");
        message = "";
    }

    public void success(String text) {
        message = okText(text);
    }

    public void error(String text) {
        message = errorText(text);
    }

    public void info(String text) {
        message = Ansi.GRAY + text + Ansi.RESET;
    }

    public void showHistoryView() {
        openView("HISTORY");
        System.out.println(history.showHistory(LINE_WIDTH, Ansi.CYAN, Ansi.RESET));
        waitForEnter();
    }

    public void showSearchResult(String name) {
        String result = history.search(name, Ansi.CYAN, Ansi.RESET);

        openView("SEARCH: " + Text.shorten(name, SEARCH_TITLE_WIDTH));
        if (result.isEmpty()) {
            System.out.println(errorText("Site not found."));
        } else {
            printResultLines(result);
        }
        waitForEnter();
    }

    private void titleBar() {
        String title = "BROWSER HISTORY";
        String page = "page " + history.getPosition() + "/" + history.countPages();
        int gap = LINE_WIDTH - TITLE_PADDING - title.length() - page.length();
        String border = Ansi.GRAY + "+" + "-".repeat(LINE_WIDTH - 2) + "+" + Ansi.RESET;
        String side = Ansi.GRAY + "|" + Ansi.RESET;

        System.out.println(border);
        System.out.println(side + " " + title + " ".repeat(gap) + page + " " + side);
        System.out.println(border);
    }

    private void statusBlock() {
        String url = history.getCurrentUrl();

        if (url.isEmpty()) {
            url = "(none)";
        } else {
            url = Ansi.CYAN + Text.shorten(url, LINE_WIDTH - LABEL_WIDTH) + Ansi.RESET;
        }

        System.out.println("  url      " + url);
        System.out.println("  back     " + neighbor(history.getPreviousUrl()));
        System.out.println("  forward  " + neighbor(history.getNextUrl()));

        if (history.countPages() == 0) {
            System.out.println(Ansi.GRAY + "  Type 1 to visit your first site." + Ansi.RESET);
        }
    }

    private String neighbor(String url) {
        if (url.isEmpty()) {
            return "-";
        }
        return "-> " + Ansi.CYAN + Text.shorten(url, LINE_WIDTH - LABEL_WIDTH - 3) + Ansi.RESET;
    }

    private void menu() {
        line();
        System.out.println("  " + key(Choice.VISIT) + " visit    " + key(Choice.BACK) + " back     " + key(Choice.FORWARD) + " forward");
        System.out.println("  " + key(Choice.HISTORY) + " history  " + key(Choice.SEARCH) + " search   " + key(Choice.CLEAR) + " clear");
        System.out.println("  " + key(Choice.EXIT) + " exit");
        line();
    }

    private void line() {
        System.out.println(Ansi.GRAY + "-".repeat(LINE_WIDTH) + Ansi.RESET);
    }

    private String key(int number) {
        return Ansi.CYAN + "[" + number + "]" + Ansi.RESET;
    }

    private String okLabel() {
        return Ansi.GREEN + "[OK]" + Ansi.RESET + "  ";
    }

    private String okText(String text) {
        return okLabel() + Text.shorten(text, LINE_WIDTH - MESSAGE_PADDING);
    }

    private String errorText(String text) {
        return Ansi.RED + "[ERR]" + Ansi.RESET + " " + Text.shorten(text, LINE_WIDTH - MESSAGE_PADDING);
    }

    private void printResultLines(String result) {
        String[] lines = result.split("\n");

        for (int i = 0; i < lines.length; i++) {
            System.out.println(okLabel() + lines[i]);
        }
    }

    private void openView(String title) {
        System.out.print(Ansi.CLEAR);
        titleBar();
        System.out.println(title);
        line();
    }

    private void waitForEnter() {
        line();
        Input.ask("Press Enter to return...");
    }
}
