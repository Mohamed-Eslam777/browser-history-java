public class BrowserHistory {
    private static final String SEPARATOR = " <-> ";
    private static final String EMPTY_MESSAGE = "History is empty.";

    private Node head;
    private Node current;

    public BrowserHistory() {
        head = null;
        current = null;
    }

    public void visit(String url) {
        Node newNode = new Node(url);

        if (isEmpty()) {
            head = newNode;
        } else {
            newNode.prev = current;
            current.next = newNode;
        }

        current = newNode;
        Main.success("Visited: " + url);
    }

    public void back() {
        if (isEmpty()) {
            Main.error(EMPTY_MESSAGE);
        } else if (!canGoBack()) {
            Main.error("No previous page.");
        } else {
            current = current.prev;
            Main.success("Went back to: " + current.url);
        }
    }

    public void forward() {
        if (isEmpty()) {
            Main.error(EMPTY_MESSAGE);
        } else if (!canGoForward()) {
            Main.error("No next page.");
        } else {
            current = current.next;
            Main.success("Went forward to: " + current.url);
        }
    }

    public void clear() {
        if (isEmpty()) {
            Main.error(EMPTY_MESSAGE);
            return;
        }

        head = null;
        current = null;
        Main.success("History cleared.");
    }

    public String getCurrentUrl() {
        if (current == null) {
            return "";
        }
        return current.url;
    }

    public boolean canGoBack() {
        return current != null && current.prev != null;
    }

    public boolean canGoForward() {
        return current != null && current.next != null;
    }

    public int countPages() {
        int count = 0;
        Node temp = head;

        while (temp != null) {
            count++;
            temp = temp.next;
        }
        return count;
    }

    public int countVisits(String url) {
        int count = 0;
        Node temp = head;

        while (temp != null) {
            if (temp.url.equals(url)) {
                count++;
            }
            temp = temp.next;
        }
        return count;
    }

    public void showHistory() {
        if (isEmpty()) {
            Main.error(EMPTY_MESSAGE);
            return;
        }

        Node temp = head;
        int length = 0;

        while (temp != null) {
            String box = makeBox(temp);

            if (temp != head) {
                if (length + SEPARATOR.length() + box.length() > Main.LINE_WIDTH) {
                    System.out.println();
                    length = 0;
                }
                System.out.print(SEPARATOR);
                length = length + SEPARATOR.length();
            }

            System.out.print(colorOf(temp) + box + Main.RESET);
            length = length + box.length();
            temp = temp.next;
        }

        System.out.println();
    }

    public void search(String name) {
        if (isEmpty()) {
            Main.error(EMPTY_MESSAGE);
            return;
        }

        String lowerName = name.toLowerCase();
        Node temp = head;
        int number = 1;
        boolean found = false;

        while (temp != null) {
            if (temp.url.toLowerCase().contains(lowerName)) {
                System.out.println(Main.okText(makeSearchLine(temp, number)));
                found = true;
            }

            temp = temp.next;
            number++;
        }

        if (!found) {
            System.out.println(Main.errorText("Site not found."));
        }
    }

    private boolean isEmpty() {
        return head == null;
    }

    private String makeBox(Node node) {
        String label = Main.shorten(node.url, 40) + " x" + countVisits(node.url);

        if (node == current) {
            return "[*" + label + "*]";
        }
        return "[ " + label + " ]";
    }

    private String colorOf(Node node) {
        if (node == current) {
            return Main.CYAN;
        }
        return "";
    }

    private String makeSearchLine(Node node, int number) {
        String url = Main.shorten(node.url, 30);
        return "Found at " + number + ": " + url + " (x" + countVisits(node.url) + ")";
    }
}
