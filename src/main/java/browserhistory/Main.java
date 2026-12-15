package browserhistory;

import browserhistory.core.BrowserHistory;
import browserhistory.util.Text;
import java.util.Scanner;

public class Main {
    static final String RESET = "\u001B[0m";
    static final String RED = "\u001B[31m";
    static final String GREEN = "\u001B[32m";
    static final String CYAN = "\u001B[36m";
    static final String GRAY = "\u001B[90m";
    static final String OPEN_SCREEN = "\u001B[?1049h";
    static final String CLOSE_SCREEN = "\u001B[?1049l";
    static final String CLEAR = "\u001B[2J\u001B[H";

    static final int LINE_WIDTH = 60;
    static final int TITLE_PADDING = 4;
    static final int LABEL_WIDTH = 11;
    static final int MESSAGE_PADDING = 6;
    static final int SEARCH_TITLE_WIDTH = 40;

    static final int CHOICE_EXIT = 0;
    static final int CHOICE_VISIT = 1;
    static final int CHOICE_BACK = 2;
    static final int CHOICE_FORWARD = 3;
    static final int CHOICE_HISTORY = 4;
    static final int CHOICE_SEARCH = 5;
    static final int CHOICE_CLEAR = 6;
    static final int CHOICE_INVALID = -1;

    static Scanner input = new Scanner(System.in);
    static BrowserHistory history = new BrowserHistory();
    static String message = "";

    public static void main(String[] args) {
        enableColors();
        Runtime.getRuntime().addShutdownHook(new Thread(Main::closeScreen));
        System.out.print(OPEN_SCREEN);

        int choice = CHOICE_INVALID;

        while (choice != CHOICE_EXIT) {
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
        String page = "page " + history.getPosition() + "/" + history.countPages();
        int gap = LINE_WIDTH - TITLE_PADDING - title.length() - page.length();
        String border = GRAY + "+" + "-".repeat(LINE_WIDTH - 2) + "+" + RESET;
        String side = GRAY + "|" + RESET;

        System.out.println(border);
        System.out.println(side + " " + title + " ".repeat(gap) + page + " " + side);
        System.out.println(border);
    }

    static void statusBlock() {
        String url = history.getCurrentUrl();

        if (url.isEmpty()) {
            url = "(none)";
        } else {
            url = CYAN + Text.shorten(url, LINE_WIDTH - LABEL_WIDTH) + RESET;
        }

        System.out.println("  url      " + url);
        System.out.println("  back     " + neighbor(history.getPreviousUrl()));
        System.out.println("  forward  " + neighbor(history.getNextUrl()));

        if (history.countPages() == 0) {
            System.out.println(GRAY + "  Type 1 to visit your first site." + RESET);
        }
    }

    static String neighbor(String url) {
        if (url.isEmpty()) {
            return "-";
        }
        return "-> " + CYAN + Text.shorten(url, LINE_WIDTH - LABEL_WIDTH - 3) + RESET;
    }

    static void menu() {
        line();
        System.out.println("  " + key(CHOICE_VISIT) + " visit    " + key(CHOICE_BACK) + " back     " + key(CHOICE_FORWARD) + " forward");
        System.out.println("  " + key(CHOICE_HISTORY) + " history  " + key(CHOICE_SEARCH) + " search   " + key(CHOICE_CLEAR) + " clear");
        System.out.println("  " + key(CHOICE_EXIT) + " exit");
        line();
    }

    static void line() {
        System.out.println(GRAY + "-".repeat(LINE_WIDTH) + RESET);
    }

    static String key(int number) {
        return CYAN + "[" + number + "]" + RESET;
    }

    static String okLabel() {
        return GREEN + "[OK]" + RESET + "  ";
    }

    static String okText(String text) {
        return okLabel() + Text.shorten(text, LINE_WIDTH - MESSAGE_PADDING);
    }

    static String errorText(String text) {
        return RED + "[ERR]" + RESET + " " + Text.shorten(text, LINE_WIDTH - MESSAGE_PADDING);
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
            return CHOICE_INVALID;
        }
    }

    static void runChoice(int choice) {
        switch (choice) {
            case CHOICE_VISIT:
                visitSite();
                break;
            case CHOICE_BACK:
                goBack();
                break;
            case CHOICE_FORWARD:
                goForward();
                break;
            case CHOICE_HISTORY:
                historyView();
                break;
            case CHOICE_SEARCH:
                searchView();
                break;
            case CHOICE_CLEAR:
                clearHistory();
                break;
            case CHOICE_EXIT:
                break;
            default:
                error("Invalid choice, enter a number from the menu.");
        }
    }

    static void visitSite() {
        System.out.print("url> ");
        String url = readLine();
        String problem = Text.urlProblem(url);

        if (problem.isEmpty()) {
            history.visit(url);
            success("Visited: " + url);
        } else {
            error(problem);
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
        int pages = history.countPages();

        if (pages == 0) {
            error("History is empty.");
            return;
        }

        System.out.print("Clear " + pages + pagesWord(pages) + "? (y/n) ");

        if (readLine().equalsIgnoreCase("y")) {
            history.clear();
            success("History cleared.");
        } else {
            message = GRAY + "Clear cancelled." + RESET;
        }
    }

    static String pagesWord(int pages) {
        if (pages == 1) {
            return " page";
        }
        return " pages";
    }

    static void historyView() {
        if (history.countPages() == 0) {
            error("History is empty.");
            return;
        }

        openView("HISTORY");
        System.out.println(history.showHistory(LINE_WIDTH, CYAN, RESET));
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
        String result = history.search(name, CYAN, RESET);

        openView("SEARCH: " + Text.shorten(name, SEARCH_TITLE_WIDTH));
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
            System.out.println(okLabel() + lines[i]);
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
