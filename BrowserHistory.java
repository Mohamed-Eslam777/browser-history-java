public class BrowserHistory {
    private static final String SEPARATOR = " <-> ";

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
    }

    public boolean back() {
        if (!canGoBack()) {
            return false;
        }
        current = current.prev;
        return true;
    }

    public boolean forward() {
        if (!canGoForward()) {
            return false;
        }
        current = current.next;
        return true;
    }

    public void clear() {
        head = null;
        current = null;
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

    public String showHistory(int lineWidth) {
        String result = "";
        int length = 0;
        Node temp = head;

        while (temp != null) {
            String box = makeBox(temp);

            if (temp != head) {
                if (length + SEPARATOR.length() + box.length() > lineWidth) {
                    result = result + "\n";
                    length = 0;
                }
                result = result + SEPARATOR;
                length = length + SEPARATOR.length();
            }

            result = result + box;
            length = length + box.length();
            temp = temp.next;
        }

        return result;
    }

    public String search(String name) {
        String lowerName = name.toLowerCase();
        String result = "";
        Node temp = head;
        int number = 1;

        while (temp != null) {
            if (temp.url.toLowerCase().contains(lowerName)) {
                if (!result.isEmpty()) {
                    result = result + "\n";
                }
                result = result + makeSearchLine(temp, number);
            }

            temp = temp.next;
            number++;
        }

        return result;
    }

    private boolean isEmpty() {
        return head == null;
    }

    private String makeBox(Node node) {
        String label = Text.shorten(node.url, 40) + " x" + countVisits(node.url);

        if (node == current) {
            return "[*" + label + "*]";
        }
        return "[ " + label + " ]";
    }

    private String makeSearchLine(Node node, int number) {
        String url = Text.shorten(node.url, 30);
        return "Found at " + number + ": " + url + " (x" + countVisits(node.url) + ")";
    }
}
