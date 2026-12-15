import java.util.Scanner;

public class Main {
    static Scanner input = new Scanner(System.in);
    static BrowserHistory history = new BrowserHistory();
    static String message = "";

    static final String RESET = "\u001B[0m";
    static final String RED = "\u001B[31m";
    static final String GREEN = "\u001B[32m";
    static final String CYAN = "\u001B[36m";
    static final String GRAY = "\u001B[90m";
    static final String OPEN_SCREEN = "\u001B[?1049h";
    static final String CLOSE_SCREEN = "\u001B[?1049l";
    static final String CLEAR = "\u001B[2J\u001B[H";

    static final int LINE_WIDTH = 60;

    public static void main(String[] args) {
        enableColors();
        Runtime.getRuntime().addShutdownHook(new Thread(Main::closeScreen));
        System.out.print(OPEN_SCREEN);

        int choice = -1;

        while (choice != 0) {
            drawMainScreen();
            choice = readChoice();
            runChoice(choice);
        }
    }

    static void enableColors() {
        try {
            new ProcessBuilder("cmd", "/c", "").inheritIO().start().waitFor();
        } catch (Exception e) {
            return;
        }
    }

    static void closeScreen() {
        System.out.print(RESET + CLOSE_SCREEN);
        System.out.println("Browser History closed.");
    }

    static void drawMainScreen() {
        System.out.print(CLEAR);
        titleBar();
        statusBlock();
        menu();
        System.out.println(message);
        System.out.print("history> ");
        message = "";
    }

    static void titleBar() {
        String title = "BROWSER HISTORY";
        String pages = "pages: " + history.countPages();
        int gap = LINE_WIDTH - 4 - title.length() - pages.length();
        String border = GRAY + "+" + "-".repeat(LINE_WIDTH - 2) + "+" + RESET;
        String side = GRAY + "|" + RESET;

        System.out.println(border);
        System.out.println(side + " " + title + " ".repeat(gap) + pages + " " + side);
        System.out.println(border);
    }

    static void statusBlock() {
        String url = history.getCurrentUrl();

        if (url.isEmpty()) {
            url = "(none)";
        } else {
            url = CYAN + Text.shorten(url, LINE_WIDTH - 11) + RESET;
        }

        System.out.println("  url      " + url);
        System.out.println("  back     " + yesNo(history.canGoBack()));
        System.out.println("  forward  " + yesNo(history.canGoForward()));
    }

    static void menu() {
        line();
        System.out.println("  " + key(1) + " visit    " + key(2) + " back     " + key(3) + " forward");
        System.out.println("  " + key(4) + " history  " + key(5) + " search   " + key(6) + " clear");
        System.out.println("  " + key(0) + " exit");
        line();
    }

    static void line() {
        System.out.println(GRAY + "-".repeat(LINE_WIDTH) + RESET);
    }

    static String key(int number) {
        return CYAN + "[" + number + "]" + RESET;
    }

    static String yesNo(boolean value) {
        if (value) {
            return "yes";
        }
        return "no";
    }

    static String okText(String text) {
        return GREEN + "[OK]" + RESET + "  " + Text.shorten(text, LINE_WIDTH - 6);
    }

    static String errorText(String text) {
        return RED + "[ERR]" + RESET + " " + Text.shorten(text, LINE_WIDTH - 6);
    }

    static void success(String text) {
        message = okText(text);
    }

    static void error(String text) {
        message = errorText(text);
    }

    static String readLine() {
        if (!input.hasNextLine()) {
            System.exit(0);
        }
        return input.nextLine().trim();
    }

    static int readChoice() {
        try {
            return Integer.parseInt(readLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static void runChoice(int choice) {
        switch (choice) {
            case 1:
                visitSite();
                break;
            case 2:
                goBack();
                break;
            case 3:
                goForward();
                break;
            case 4:
                historyView();
                break;
            case 5:
                searchView();
                break;
            case 6:
                clearHistory();
                break;
            case 0:
                break;
            default:
                error("Invalid choice, enter a number from the menu.");
        }
    }

    static void visitSite() {
        System.out.print("url> ");
        String url = readLine();

        if (url.isEmpty()) {
            error("Input cannot be empty.");
        } else {
            history.visit(url);
            success("Visited: " + url);
        }
    }

    static void goBack() {
        if (history.countPages() == 0) {
            error("History is empty.");
        } else if (history.back()) {
            success("Went back to: " + history.getCurrentUrl());
        } else {
            error("No previous page.");
        }
    }

    static void goForward() {
        if (history.countPages() == 0) {
            error("History is empty.");
        } else if (history.forward()) {
            success("Went forward to: " + history.getCurrentUrl());
        } else {
            error("No next page.");
        }
    }

    static void clearHistory() {
        if (history.countPages() == 0) {
            error("History is empty.");
        } else {
            history.clear();
            success("History cleared.");
        }
    }

    static void historyView() {
        if (history.countPages() == 0) {
            error("History is empty.");
            return;
        }

        openView("HISTORY");
        System.out.println(history.showHistory(LINE_WIDTH));
        waitForEnter();
    }

    static void searchView() {
        System.out.print("search> ");
        String name = readLine();

        if (name.isEmpty()) {
            error("Input cannot be empty.");
        } else if (history.countPages() == 0) {
            error("History is empty.");
        } else {
            showSearchResult(name);
        }
    }

    static void showSearchResult(String name) {
        String result = history.search(name);

        openView("SEARCH: " + Text.shorten(name, 40));
        if (result.isEmpty()) {
            System.out.println(errorText("Site not found."));
        } else {
            printResultLines(result);
        }
        waitForEnter();
    }

    static void printResultLines(String result) {
        String[] lines = result.split("\n");

        for (int i = 0; i < lines.length; i++) {
            System.out.println(okText(lines[i]));
        }
    }

    static void openView(String title) {
        System.out.print(CLEAR);
        titleBar();
        System.out.println(title);
        line();
    }

    static void waitForEnter() {
        line();
        System.out.print("Press Enter to return...");
        readLine();
    }
}
