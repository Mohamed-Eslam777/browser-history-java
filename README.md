# Browser History (Java)

A small console program that simulates browser history. The history is stored in my own doubly linked list. No `java.util` collections are used, and `Scanner` is used only for input.

## Features

- Visit, back and forward, like a real browser. Visiting after going back cuts the forward pages.
- Title bar shows the position, for example `page 2/5`.
- Status block shows the neighbor pages: `back -> google.com`, `forward -> github.com`, or `-` when there is none.
- Visit count per page (ignores capital letters), shown in the history view and in search results.
- Search ignores capital letters and highlights the matched part of each URL.
- Clear history asks for confirmation (`Clear N pages? (y/n)`).
- Rejects empty input, URLs with spaces, and URLs longer than 100 characters.
- Hint on an empty history. ASCII only, width 60.

## Build, run and test

Needs a JDK. Run these from the project folder (Windows PowerShell 5.1 or cmd). In PowerShell write `.\` before the name.

```
.\build.bat
.\run.bat
.\test.bat
```

- `build.bat` compiles everything into `out/`.
- `run.bat` starts the program (builds first if needed).
- `test.bat` builds, runs both test classes, and exits with code 1 if any check fails.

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

## Project layout

```
src/main/java/browserhistory/
    Main.java                entry point, main loop, menu actions
    core/Node.java           one page (package-private)
    core/BrowserHistory.java the doubly linked list
    ui/Ansi.java             color and screen codes
    ui/Screen.java           drawing and messages
    ui/Input.java            keyboard input
    ui/Choice.java           menu numbers
    util/Text.java           text helpers
src/test/java/browserhistory/
    BrowserHistoryTest.java, TextTest.java, Check.java
docs/architecture.md
```

## Architecture

### Layers

```mermaid
flowchart TD
    Main["Main (entry point)"] --> ui
    Main --> core
    Main --> util
    ui --> core
    ui --> util
    core --> util
```

### Classes

```mermaid
classDiagram
    class Main
    class Screen
    class Input
    class Ansi
    class Choice
    class BrowserHistory
    class Node
    class Text
    Main ..> Screen
    Main ..> Input
    Main ..> Ansi
    Main ..> Choice
    Main ..> BrowserHistory
    Main ..> Text
    Screen ..> BrowserHistory
    Screen ..> Ansi
    Screen ..> Choice
    Screen ..> Input
    Screen ..> Text
    Input ..> Choice
    BrowserHistory *-- Node
    BrowserHistory ..> Text
```

### Dependency rules

1. `util` depends on nothing.
2. `core` (the list) may use `util` only. It has no `System.out`, no `Scanner` and no ANSI codes.
3. `ui` (screen and keyboard) may use `core` and `util`, never the other way around.
4. `Main` wires everything together. Nothing uses `Main`.

More notes are in [docs/architecture.md](docs/architecture.md).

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
