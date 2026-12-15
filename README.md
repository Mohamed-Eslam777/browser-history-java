# Browser History (Java)

A small console program that simulates browser history. The history is stored in my own doubly linked list (`Node` and `BrowserHistory`). No `java.util` collections are used, and `Scanner` is used only for input.

## Features

- Visit, back and forward, like a real browser. Visiting after going back cuts the forward pages.
- Title bar shows the position, for example `page 2/5`.
- Status block shows the neighbor pages: `back -> google.com`, `forward -> github.com`, or `-` when there is none.
- Visit count per page (ignores capital letters), shown in the history view and in search results.
- Search ignores capital letters and highlights the matched part of each URL.
- Clear history asks for confirmation (`Clear N pages? (y/n)`).
- Rejects empty input, URLs with spaces, and URLs longer than 100 characters.
- Hint on an empty history. ASCII only, width 60.

## Files

| File | Job |
|------|-----|
| `Node.java` | One page: `url`, `prev`, `next` |
| `BrowserHistory.java` | The list logic only. It prints nothing and does not know `Main` |
| `Main.java` | Screen, menu, input, and the `[OK]` / `[ERR]` messages |
| `Text.java` | `shorten` for long text and `urlProblem` that checks a URL |
| `BrowserHistoryTest.java` | Plain tests (no libraries), prints PASS or FAIL |

## Compile and run

```
javac *.java
java Main
java BrowserHistoryTest
```

Needs a JDK. Works in Windows PowerShell 5.1.

## Menu

| Key | Action |
|-----|--------|
| 1 | Visit a new page (removes the forward pages) |
| 2 | Go back |
| 3 | Go forward |
| 4 | Show the history (current page is marked with `*` and colored, each page shows its visit count, e.g. `x2`) |
| 5 | Search pages by name (highlights the match, shows visit count) |
| 6 | Clear the whole history (asks y/n first) |
| 0 | Exit |

## How the list looks

```
 head                          current
  |                              |
  v                              v
null <- [a.com] <-> [b.com] <-> [c.com] -> null
         prev/next   prev/next
```

Each node has `prev` and `next`. `head` is the first page and `current` is the page we are on. Going back or forward only moves `current`. Visiting a new page puts it after `current`, which cuts off every page that was after `current`. The neighbors shown in the status block are just `current.prev` and `current.next`.

## Big-O (n = number of pages)

| Operation | Time | Why |
|-----------|------|-----|
| `visit` | O(1) | Links one node after `current` |
| `back` | O(1) | Moves `current` one step |
| `forward` | O(1) | Moves `current` one step |
| `clear` | O(1) | Sets `head` and `current` to null |
| `canGoBack` / `canGoForward` / `getCurrentUrl` | O(1) | Look at `current` only |
| `getPreviousUrl` / `getNextUrl` | O(1) | Read `current.prev` or `current.next` |
| `countPages` | O(n) | Walks the whole list |
| `getPosition` | O(n) | Walks from `head` until it reaches `current` |
| `countVisits` | O(n) | Walks the whole list |
| `showHistory` | O(n^2) | Walks the list and calls `countVisits` for each page |
| `search` | O(n^2) worst case | Walks the list and calls `countVisits` for each match |

## Tests

`java BrowserHistoryTest` prints PASS or FAIL for each check and a summary. It exits with code 1 if any check fails.
