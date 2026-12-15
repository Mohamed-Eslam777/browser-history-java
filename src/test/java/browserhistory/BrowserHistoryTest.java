package browserhistory;

import browserhistory.core.BrowserHistory;

public class BrowserHistoryTest {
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

        Check.finish();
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

        Check.checkInt("empty: countPages", 0, history.countPages());
        Check.checkText("empty: getCurrentUrl", "", history.getCurrentUrl());
        Check.check("empty: back returns false", !history.back());
        Check.check("empty: forward returns false", !history.forward());
        Check.check("empty: canGoBack false", !history.canGoBack());
        Check.check("empty: canGoForward false", !history.canGoForward());
        Check.checkText("empty: showHistory", "", history.showHistory(60, "", ""));
        Check.checkText("empty: search", "", history.search("a", "", ""));
        Check.checkInt("empty: countVisits", 0, history.countVisits("a.com"));
        Check.checkInt("empty: getPosition", 0, history.getPosition());
        Check.checkText("empty: getPreviousUrl", "", history.getPreviousUrl());
        Check.checkText("empty: getNextUrl", "", history.getNextUrl());
        history.clear();
        Check.checkInt("empty: clear keeps it empty", 0, history.countPages());
    }

    static void testVisit() {
        BrowserHistory history = new BrowserHistory();

        history.visit("a.com");
        Check.checkInt("visit first: countPages", 1, history.countPages());
        Check.checkText("visit first: current", "a.com", history.getCurrentUrl());
        Check.check("visit first: no back", !history.canGoBack());
        Check.check("visit first: no forward", !history.canGoForward());

        history.visit("b.com");
        Check.checkInt("visit second: countPages", 2, history.countPages());
        Check.checkText("visit second: current", "b.com", history.getCurrentUrl());
        Check.check("visit second: can go back", history.canGoBack());
    }

    static void testBackAndForward() {
        BrowserHistory history = threePages();

        Check.check("back moves", history.back());
        Check.checkText("back: current", "b.com", history.getCurrentUrl());
        Check.check("back moves again", history.back());
        Check.checkText("back twice: current", "a.com", history.getCurrentUrl());
        Check.check("forward moves", history.forward());
        Check.checkText("forward: current", "b.com", history.getCurrentUrl());
        Check.checkInt("moving does not change countPages", 3, history.countPages());
    }

    static void testBoundaries() {
        BrowserHistory history = threePages();

        Check.check("at end: forward returns false", !history.forward());
        Check.checkText("at end: current unchanged", "c.com", history.getCurrentUrl());

        history.back();
        history.back();
        Check.check("at start: back returns false", !history.back());
        Check.checkText("at start: current unchanged", "a.com", history.getCurrentUrl());

        BrowserHistory single = new BrowserHistory();
        single.visit("only.com");
        Check.check("one page: back returns false", !single.back());
        Check.check("one page: forward returns false", !single.forward());
    }

    static void testCutForwardPages() {
        BrowserHistory history = threePages();

        history.back();
        history.back();
        history.visit("d.com");

        Check.checkInt("cut: countPages", 2, history.countPages());
        Check.checkText("cut: current", "d.com", history.getCurrentUrl());
        Check.check("cut: no forward pages", !history.canGoForward());
        Check.checkText("cut: b.com is gone", "", history.search("b.com", "", ""));
        Check.checkText("cut: c.com is gone", "", history.search("c.com", "", ""));
        Check.check("cut: back goes to a.com", history.back());
        Check.checkText("cut: current after back", "a.com", history.getCurrentUrl());
    }

    static void testCountVisits() {
        BrowserHistory history = new BrowserHistory();
        history.visit("a.com");
        history.visit("b.com");
        history.visit("a.com");

        Check.checkInt("countVisits: repeated page", 2, history.countVisits("a.com"));
        Check.checkInt("countVisits: single page", 1, history.countVisits("b.com"));
        Check.checkInt("countVisits: missing page", 0, history.countVisits("z.com"));
        Check.checkInt("countVisits: ignores case", 2, history.countVisits("A.COM"));
        Check.checkInt("countVisits: partial text is not a match", 0, history.countVisits("a.co"));
    }

    static void testSearch() {
        BrowserHistory history = new BrowserHistory();
        history.visit("google.com");
        history.visit("youtube.com");
        history.visit("GOOGLE.com/maps");

        Check.checkText("search: one match", "Found at 2: youtube.com (x1)", history.search("tube", "", ""));
        Check.checkText("search: ignores case and finds two",
                "Found at 1: google.com (x1)\nFound at 3: GOOGLE.com/maps (x1)",
                history.search("Google", "", ""));
        Check.checkText("search: no match", "", history.search("zzz", "", ""));

        history.visit("google.com");
        Check.checkText("search: shows visit count", "Found at 1: google.com (x2)\nFound at 3: GOOGLE.com/maps (x1)\nFound at 4: google.com (x2)",
                history.search("google", "", ""));
    }

    static void testShowHistory() {
        BrowserHistory history = threePages();

        Check.checkText("showHistory: current is marked",
                "[ a.com x1 ] <-> [ b.com x1 ] <-> [*c.com x1*]", history.showHistory(100, "", ""));

        history.back();
        Check.checkText("showHistory: mark moves after back",
                "[ a.com x1 ] <-> [*b.com x1*] <-> [ c.com x1 ]", history.showHistory(100, "", ""));

        Check.checkText("showHistory: markers wrap only the current page",
                "[ a.com x1 ] <-> {[*b.com x1*]} <-> [ c.com x1 ]", history.showHistory(100, "{", "}"));

        Check.checkText("showHistory: wraps long line",
                "[ a.com x1 ]\n <-> [*b.com x1*]\n <-> [ c.com x1 ]", history.showHistory(20, "", ""));
    }

    static void testClear() {
        BrowserHistory history = threePages();

        history.clear();
        Check.checkInt("clear: countPages", 0, history.countPages());
        Check.checkText("clear: current", "", history.getCurrentUrl());
        Check.check("clear: back returns false", !history.back());
        Check.checkInt("clear: countVisits", 0, history.countVisits("a.com"));

        history.visit("new.com");
        Check.checkInt("clear then visit: countPages", 1, history.countPages());
        Check.checkText("clear then visit: current", "new.com", history.getCurrentUrl());
        Check.check("clear then visit: no back", !history.canGoBack());
    }

    static void testPositionAndNeighbors() {
        BrowserHistory history = threePages();

        Check.checkInt("position: at the end", 3, history.getPosition());
        Check.checkText("neighbors: previous at the end", "b.com", history.getPreviousUrl());
        Check.checkText("neighbors: no next at the end", "", history.getNextUrl());

        history.back();
        Check.checkInt("position: in the middle", 2, history.getPosition());
        Check.checkText("neighbors: previous in the middle", "a.com", history.getPreviousUrl());
        Check.checkText("neighbors: next in the middle", "c.com", history.getNextUrl());

        history.back();
        Check.checkInt("position: at the start", 1, history.getPosition());
        Check.checkText("neighbors: no previous at the start", "", history.getPreviousUrl());

        BrowserHistory single = new BrowserHistory();
        single.visit("only.com");
        Check.checkInt("position: single page", 1, single.getPosition());
        Check.checkText("neighbors: single page has no previous", "", single.getPreviousUrl());
        Check.checkText("neighbors: single page has no next", "", single.getNextUrl());
    }

    static void testHighlightMarkers() {
        BrowserHistory history = new BrowserHistory();
        history.visit("YouTube.com");

        Check.checkText("highlight: keeps original case",
                "Found at 1: You{Tube}.com (x1)", history.search("tube", "{", "}"));
        Check.checkText("highlight: match at the start",
                "Found at 1: {You}Tube.com (x1)", history.search("you", "{", "}"));
        Check.checkText("highlight: match at the end",
                "Found at 1: YouTube.{com} (x1)", history.search("COM", "{", "}"));
        Check.checkText("highlight: no match gives nothing", "", history.search("zzz", "{", "}"));

        BrowserHistory longUrl = new BrowserHistory();
        longUrl.visit("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa.com");
        Check.checkText("highlight: match inside shortened url",
                "Found at 1: {aaa}aaaaaaaaaaaaaaaaaaaaaaaa... (x1)", longUrl.search("aaa", "{", "}"));
        Check.checkText("highlight: match hidden by shortening is not marked",
                "Found at 1: aaaaaaaaaaaaaaaaaaaaaaaaaaa... (x1)", longUrl.search(".com", "{", "}"));
    }
}
