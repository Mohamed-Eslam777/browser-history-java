# Architecture notes

The project has three layers plus an entry point.

| Package | Classes | Job |
|---------|---------|-----|
| `browserhistory.util` | `Text` | Text helpers: `shorten` and `urlProblem`. Depends on nothing. |
| `browserhistory.core` | `BrowserHistory`, `Node` | The doubly linked list and its rules. No printing, no keyboard, no colors. |
| `browserhistory.ui` | `Screen`, `Input`, `Ansi`, `Choice` | Everything the user sees or types. |
| `browserhistory` | `Main` | Starts the program, runs the loop, and maps each menu choice to an action. |

## Dependency rules

1. `util` depends on nothing.
2. `core` may use `util` only.
3. `ui` may use `core` and `util`, never the other way around.
4. `Main` may use all of them. Nothing uses `Main`.

## Design decisions

- `Node` is package-private. Only `BrowserHistory` can touch nodes, so no other code can break the links.
- `BrowserHistory` returns values (`boolean`, `String`, `int`) and never prints. `Screen` decides how things look.
- Colors are passed into `showHistory` and `search` as plain `String` values, so `core` never needs to know about ANSI codes.
- `Choice` holds the menu numbers in one place, so `Screen` (which draws the menu) and `Main` (which runs it) always agree.
- `Input.readLine` exits the program when the input is closed (Ctrl+C or Ctrl+Z), and the shutdown hook restores the terminal.
- The doubly linked list is the only data structure. No `java.util` collections are used.

## Tests

`src/test/java/browserhistory` holds `BrowserHistoryTest` (the list), `TextTest` (the helpers) and `Check` (the small PASS/FAIL helper). No test library is used.
