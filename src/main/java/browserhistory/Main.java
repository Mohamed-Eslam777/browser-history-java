package browserhistory;

import browserhistory.core.BrowserHistory;
import browserhistory.ui.Ansi;
import browserhistory.ui.Choice;
import browserhistory.ui.Input;
import browserhistory.ui.Screen;
import browserhistory.util.Text;

public class Main {
    private static BrowserHistory history = new BrowserHistory();
    private static Screen screen = new Screen(history);

    public static void main(String[] args) {
        Ansi.enable();
        Runtime.getRuntime().addShutdownHook(new Thread(screen::closeScreen));
        screen.openScreen();

        int choice = Choice.INVALID;

        while (choice != Choice.EXIT) {
            screen.drawMainScreen();
            choice = Input.readChoice();
            runChoice(choice);
        }
    }

    private static void runChoice(int choice) {
        switch (choice) {
            case Choice.VISIT:
                visitSite();
                break;
            case Choice.BACK:
                goBack();
                break;
            case Choice.FORWARD:
                goForward();
                break;
            case Choice.HISTORY:
                showHistory();
                break;
            case Choice.SEARCH:
                searchSite();
                break;
            case Choice.CLEAR:
                clearHistory();
                break;
            case Choice.EXIT:
                break;
            default:
                screen.error("Invalid choice, enter a number from the menu.");
        }
    }

    private static void visitSite() {
        String url = Input.ask("url> ");
        String problem = Text.urlProblem(url);

        if (problem.isEmpty()) {
            history.visit(url);
            screen.success("Visited: " + url);
        } else {
            screen.error(problem);
        }
    }

    private static void goBack() {
        if (history.countPages() == 0) {
            screen.error("History is empty.");
        } else if (history.back()) {
            screen.success("Went back to: " + history.getCurrentUrl());
        } else {
            screen.error("No previous page.");
        }
    }

    private static void goForward() {
        if (history.countPages() == 0) {
            screen.error("History is empty.");
        } else if (history.forward()) {
            screen.success("Went forward to: " + history.getCurrentUrl());
        } else {
            screen.error("No next page.");
        }
    }

    private static void showHistory() {
        if (history.countPages() == 0) {
            screen.error("History is empty.");
        } else {
            screen.showHistoryView();
        }
    }

    private static void searchSite() {
        String name = Input.ask("search> ");

        if (name.isEmpty()) {
            screen.error("Input cannot be empty.");
        } else if (history.countPages() == 0) {
            screen.error("History is empty.");
        } else {
            screen.showSearchResult(name);
        }
    }

    private static void clearHistory() {
        int pages = history.countPages();

        if (pages == 0) {
            screen.error("History is empty.");
            return;
        }

        String answer = Input.ask("Clear " + pages + pagesWord(pages) + "? (y/n) ");

        if (answer.equalsIgnoreCase("y")) {
            history.clear();
            screen.success("History cleared.");
        } else {
            screen.info("Clear cancelled.");
        }
    }

    private static String pagesWord(int pages) {
        if (pages == 1) {
            return " page";
        }
        return " pages";
    }
}
