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
            url = CYAN + shorten(url, LINE_WIDTH - 11) + RESET;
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

    static String shorten(String text, int max) {
        if (text.length() > max) {
            return text.substring(0, max - 3) + "...";
        }
        return text;
    }

    static String okText(String text) {
        return GREEN + "[OK]" + RESET + "  " + shorten(text, LINE_WIDTH - 6);
    }

    static String errorText(String text) {
        return RED + "[ERR]" + RESET + " " + shorten(text, LINE_WIDTH - 6);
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
                history.back();
                break;
            case 3:
                history.forward();
                break;
            case 4:
                historyView();
                break;
            case 5:
                searchView();
                break;
            case 6:
                history.clear();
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
        }
    }

    static void historyView() {
        if (history.countPages() == 0) {
            error("History is empty.");
            return;
        }

        openView("HISTORY");
        history.showHistory();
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
            openView("SEARCH: " + shorten(name, 40));
            history.search(name);
            waitForEnter();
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
