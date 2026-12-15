package browserhistory;

import browserhistory.core.BrowserHistory;
import browserhistory.util.Text;

public class BrowserHistoryTest {
    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args) {
        testEmptyHistory();
        testVisit();
        testBackAndForward();
        testBoundaries();
        testCutForwardPages();
        testCountVisits();
        testSearch();
        testShowHistory();
        testClear();
        testPositionAndNeighbors();
        testHighlightMarkers();
        testUrlProblem();
        testShorten();

        System.out.println();
        System.out.println("Passed: " + passed + "  Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    static void checkInt(String name, int expected, int actual) {
        check(name + " (expected " + expected + ", got " + actual + ")", expected == actual);
    }

    static void checkText(String name, String expected, String actual) {
        String shownExpected = expected.replace("\n", "\\n");
        String shownActual = actual.replace("\n", "\\n");
        check(name + " (expected \"" + shownExpected + "\", got \"" + shownActual + "\")", expected.equals(actual));
    }

    static BrowserHistory threePages() {
        BrowserHistory history = new BrowserHistory();
        history.visit("a.com");
        history.visit("b.com");
        history.visit("c.com");
        return history;
    }

    static void testEmptyHistory() {
        BrowserHistory history = new BrowserHistory();

        checkInt("empty: countPages", 0, history.countPages());
        checkText("empty: getCurrentUrl", "", history.getCurrentUrl());
        check("empty: back returns false", !history.back());
        check("empty: forward returns false", !history.forward());
        check("empty: canGoBack false", !history.canGoBack());
        check("empty: canGoForward false", !history.canGoForward());
        checkText("empty: showHistory", "", history.showHistory(60, "", ""));
        checkText("empty: search", "", history.search("a", "", ""));
        checkInt("empty: countVisits", 0, history.countVisits("a.com"));
        checkInt("empty: getPosition", 0, history.getPosition());
        checkText("empty: getPreviousUrl", "", history.getPreviousUrl());
        checkText("empty: getNextUrl", "", history.getNextUrl());
        history.clear();
        checkInt("empty: clear keeps it empty", 0, history.countPages());
    }

    static void testVisit() {
        BrowserHistory history = new BrowserHistory();

        history.visit("a.com");
        checkInt("visit first: countPages", 1, history.countPages());
        checkText("visit first: current", "a.com", history.getCurrentUrl());
        check("visit first: no back", !history.canGoBack());
        check("visit first: no forward", !history.canGoForward());

        history.visit("b.com");
        checkInt("visit second: countPages", 2, history.countPages());
        checkText("visit second: current", "b.com", history.getCurrentUrl());
        check("visit second: can go back", history.canGoBack());
    }

    static void testBackAndForward() {
        BrowserHistory history = threePages();

        check("back moves", history.back());
        checkText("back: current", "b.com", history.getCurrentUrl());
        check("back moves again", history.back());
        checkText("back twice: current", "a.com", history.getCurrentUrl());
        check("forward moves", history.forward());
        checkText("forward: current", "b.com", history.getCurrentUrl());
        checkInt("moving does not change countPages", 3, history.countPages());
    }

    static void testBoundaries() {
        BrowserHistory history = threePages();

        check("at end: forward returns false", !history.forward());
        checkText("at end: current unchanged", "c.com", history.getCurrentUrl());

        history.back();
        history.back();
        check("at start: back returns false", !history.back());
        checkText("at start: current unchanged", "a.com", history.getCurrentUrl());

        BrowserHistory single = new BrowserHistory();
        single.visit("only.com");
        check("one page: back returns false", !single.back());
        check("one page: forward returns false", !single.forward());
    }

    static void testCutForwardPages() {
        BrowserHistory history = threePages();

        history.back();
        history.back();
        history.visit("d.com");

        checkInt("cut: countPages", 2, history.countPages());
        checkText("cut: current", "d.com", history.getCurrentUrl());
        check("cut: no forward pages", !history.canGoForward());
        checkText("cut: b.com is gone", "", history.search("b.com", "", ""));
        checkText("cut: c.com is gone", "", history.search("c.com", "", ""));
        check("cut: back goes to a.com", history.back());
        checkText("cut: current after back", "a.com", history.getCurrentUrl());
    }

    static void testCountVisits() {
        BrowserHistory history = new BrowserHistory();
        history.visit("a.com");
        history.visit("b.com");
        history.visit("a.com");

        checkInt("countVisits: repeated page", 2, history.countVisits("a.com"));
        checkInt("countVisits: single page", 1, history.countVisits("b.com"));
        checkInt("countVisits: missing page", 0, history.countVisits("z.com"));
        checkInt("countVisits: ignores case", 2, history.countVisits("A.COM"));
        checkInt("countVisits: partial text is not a match", 0, history.countVisits("a.co"));
    }

    static void testSearch() {
        BrowserHistory history = new BrowserHistory();
        history.visit("google.com");
        history.visit("youtube.com");
        history.visit("GOOGLE.com/maps");

        checkText("search: one match", "Found at 2: youtube.com (x1)", history.search("tube", "", ""));
        checkText("search: ignores case and finds two",
                "Found at 1: google.com (x1)\nFound at 3: GOOGLE.com/maps (x1)",
                history.search("Google", "", ""));
        checkText("search: no match", "", history.search("zzz", "", ""));

        history.visit("google.com");
        checkText("search: shows visit count", "Found at 1: google.com (x2)\nFound at 3: GOOGLE.com/maps (x1)\nFound at 4: google.com (x2)",
                history.search("google", "", ""));
    }

    static void testShowHistory() {
        BrowserHistory history = threePages();

        checkText("showHistory: current is marked",
                "[ a.com x1 ] <-> [ b.com x1 ] <-> [*c.com x1*]", history.showHistory(100, "", ""));

        history.back();
        checkText("showHistory: mark moves after back",
                "[ a.com x1 ] <-> [*b.com x1*] <-> [ c.com x1 ]", history.showHistory(100, "", ""));

        checkText("showHistory: markers wrap only the current page",
                "[ a.com x1 ] <-> {[*b.com x1*]} <-> [ c.com x1 ]", history.showHistory(100, "{", "}"));

        checkText("showHistory: wraps long line",
                "[ a.com x1 ]\n <-> [*b.com x1*]\n <-> [ c.com x1 ]", history.showHistory(20, "", ""));
    }

    static void testClear() {
        BrowserHistory history = threePages();

        history.clear();
        checkInt("clear: countPages", 0, history.countPages());
        checkText("clear: current", "", history.getCurrentUrl());
        check("clear: back returns false", !history.back());
        checkInt("clear: countVisits", 0, history.countVisits("a.com"));

        history.visit("new.com");
        checkInt("clear then visit: countPages", 1, history.countPages());
        checkText("clear then visit: current", "new.com", history.getCurrentUrl());
        check("clear then visit: no back", !history.canGoBack());
    }

    static void testPositionAndNeighbors() {
        BrowserHistory history = threePages();

        checkInt("position: at the end", 3, history.getPosition());
        checkText("neighbors: previous at the end", "b.com", history.getPreviousUrl());
        checkText("neighbors: no next at the end", "", history.getNextUrl());

        history.back();
        checkInt("position: in the middle", 2, history.getPosition());
        checkText("neighbors: previous in the middle", "a.com", history.getPreviousUrl());
        checkText("neighbors: next in the middle", "c.com", history.getNextUrl());

        history.back();
        checkInt("position: at the start", 1, history.getPosition());
        checkText("neighbors: no previous at the start", "", history.getPreviousUrl());

        BrowserHistory single = new BrowserHistory();
        single.visit("only.com");
        checkInt("position: single page", 1, single.getPosition());
        checkText("neighbors: single page has no previous", "", single.getPreviousUrl());
        checkText("neighbors: single page has no next", "", single.getNextUrl());
    }

    static void testHighlightMarkers() {
        BrowserHistory history = new BrowserHistory();
        history.visit("YouTube.com");

        checkText("highlight: keeps original case",
                "Found at 1: You{Tube}.com (x1)", history.search("tube", "{", "}"));
        checkText("highlight: match at the start",
                "Found at 1: {You}Tube.com (x1)", history.search("you", "{", "}"));
        checkText("highlight: match at the end",
                "Found at 1: YouTube.{com} (x1)", history.search("COM", "{", "}"));
        checkText("highlight: no match gives nothing", "", history.search("zzz", "{", "}"));

        BrowserHistory longUrl = new BrowserHistory();
        longUrl.visit("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.com");
        checkText("highlight: match inside shortened url",
                "Found at 1: {aaa}aaaaaaaaaaaaaaaaaaaaaaaa... (x1)", longUrl.search("aaa", "{", "}"));
        checkText("highlight: match hidden by shortening is not marked",
                "Found at 1: aaaaaaaaaaaaaaaaaaaaaaaaaaa... (x1)", longUrl.search(".com", "{", "}"));
    }

    static void testUrlProblem() {
        checkText("url: valid", "", Text.urlProblem("google.com"));
        checkText("url: empty", "Input cannot be empty.", Text.urlProblem(""));
        checkText("url: has a space", "URL cannot contain spaces.", Text.urlProblem("my site.com"));
        checkText("url: has a tab", "URL cannot contain spaces.", Text.urlProblem("my\tsite.com"));
        checkText("url: exactly 100 characters", "", Text.urlProblem("a".repeat(100)));
        checkText("url: 101 characters", "URL is too long (max 100 characters).", Text.urlProblem("a".repeat(101)));
        checkText("url: too long wins over spaces", "URL is too long (max 100 characters).",
                Text.urlProblem("a ".repeat(60)));
    }

    static void testShorten() {
        checkText("shorten: short text unchanged", "abc", Text.shorten("abc", 10));
        checkText("shorten: exact length unchanged", "abcde", Text.shorten("abcde", 5));
        checkText("shorten: long text is cut", "ab...", Text.shorten("abcdef", 5));
    }
}
