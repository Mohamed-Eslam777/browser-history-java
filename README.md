# Browser History (Java)

A small console program that simulates browser history. The history is stored in my own doubly linked list (`Node` and `BrowserHistory`). No `java.util` collections are used, and `Scanner` is used only for input.

## Files

| File | Job |
|------|-----|
| `Node.java` | One page: `url`, `prev`, `next` |
| `BrowserHistory.java` | The list logic only. It prints nothing and does not know `Main` |
| `Main.java` | Screen, menu, input, and the `[OK]` / `[ERR]` messages |
| `Text.java` | `shorten` helper for long text |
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
| 4 | Show the history (current page is marked with `*`, each page shows its visit count, e.g. `x2`) |
| 5 | Search pages by name (ignores capital letters, shows visit count) |
| 6 | Clear the whole history |
| 0 | Exit |

## How the list looks

```
 head                          current
  |                              |
  v                              v
null <- [a.com] <-> [b.com] <-> [c.com] -> null
         prev/next   prev/next
```

Each node has `prev` and `next`. `head` is the first page and `current` is the page we are on. Going back or forward only moves `current`. Visiting a new page puts it after `current`, which cuts off every page that was after `current`.

## Big-O (n = number of pages)

| Operation | Time | Why |
|-----------|------|-----|
| `visit` | O(1) | Links one node after `current` |
| `back` | O(1) | Moves `current` one step |
| `forward` | O(1) | Moves `current` one step |
| `clear` | O(1) | Sets `head` and `current` to null |
| `canGoBack` / `canGoForward` / `getCurrentUrl` | O(1) | Look at `current` only |
| `countPages` | O(n) | Walks the whole list |
| `countVisits` | O(n) | Walks the whole list |
| `showHistory` | O(n²) | Walks the list and calls `countVisits` for each page |
| `search` | O(n²) worst case | Walks the list and calls `countVisits` for each match |
