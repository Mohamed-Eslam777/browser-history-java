# Browser History (Java)

A small console program that simulates browser history. The history is stored in my own doubly linked list (`Node` and `BrowserHistory`). No `java.util` collections are used, and `Scanner` is used only for input.

## Compile and run

```
javac *.java
java Main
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
