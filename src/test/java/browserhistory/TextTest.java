package browserhistory;

import browserhistory.util.Text;

public class TextTest {
    public static void main(String[] args) {
        testUrlProblem();
        testShorten();

        Check.finish();
    }

    static void testUrlProblem() {
        Check.checkText("url: valid", "", Text.urlProblem("google.com"));
        Check.checkText("url: empty", "Input cannot be empty.", Text.urlProblem(""));
        Check.checkText("url: has a space", "URL cannot contain spaces.", Text.urlProblem("my site.com"));
        Check.checkText("url: has a tab", "URL cannot contain spaces.", Text.urlProblem("my\tsite.com"));
        Check.checkText("url: exactly 100 characters", "", Text.urlProblem("a".repeat(100)));
        Check.checkText("url: 101 characters", "URL is too long (max 100 characters).", Text.urlProblem("a".repeat(101)));
        Check.checkText("url: too long wins over spaces", "URL is too long (max 100 characters).",
                Text.urlProblem("a ".repeat(60)));
    }

    static void testShorten() {
        Check.checkText("shorten: short text unchanged", "abc", Text.shorten("abc", 10));
        Check.checkText("shorten: exact length unchanged", "abcde", Text.shorten("abcde", 5));
        Check.checkText("shorten: long text is cut", "ab...", Text.shorten("abcdef", 5));
    }
}
