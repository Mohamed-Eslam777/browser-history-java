package browserhistory.core;

import browserhistory.util.Text;

public class BrowserHistory {
    private static final String SEPARATOR = " <-> ";
    private static final int BOX_URL_WIDTH = 40;
    private static final int SEARCH_URL_WIDTH = 30;

    private Node head;
    private Node current;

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

    public String getPreviousUrl() {
        if (!canGoBack()) {
            return "";
        }
        return current.prev.url;
    }

    public String getNextUrl() {
        if (!canGoForward()) {
            return "";
        }
        return current.next.url;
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

    public int getPosition() {
        int position = 0;
        Node temp = head;

        while (temp != null) {
            position++;
            if (temp == current) {
                return position;
            }
            temp = temp.next;
        }
        return 0;
    }

    public int countVisits(String url) {
        int count = 0;
        Node temp = head;

        while (temp != null) {
            if (temp.url.equalsIgnoreCase(url)) {
                count++;
            }
            temp = temp.next;
        }
        return count;
    }

    public String showHistory(int lineWidth, String open, String close) {
        String result = "";
        int length = 0;
        Node temp = head;

        while (temp != null) {
            String box = makeBox(temp);
            int boxLength = box.length();

            if (temp == current) {
                box = open + box + close;
            }

            if (temp != head) {
                if (length + SEPARATOR.length() + boxLength > lineWidth) {
                    result = result + "\n";
                    length = 0;
                }
                result = result + SEPARATOR;
                length = length + SEPARATOR.length();
            }

            result = result + box;
            length = length + boxLength;
            temp = temp.next;
        }

        return result;
    }

    public String search(String name, String open, String close) {
        String result = "";
        Node temp = head;
        int number = 1;

        while (temp != null) {
            if (containsIgnoreCase(temp.url, name)) {
                if (!result.isEmpty()) {
                    result = result + "\n";
                }
                result = result + makeSearchLine(temp, number, name, open, close);
            }

            temp = temp.next;
            number++;
        }

        return result;
    }

    private boolean isEmpty() {
        return head == null;
    }

    private boolean containsIgnoreCase(String text, String part) {
        return text.toLowerCase().contains(part.toLowerCase());
    }

    private String makeBox(Node node) {
        String label = Text.shorten(node.url, BOX_URL_WIDTH) + " x" + countVisits(node.url);

        if (node == current) {
            return "[*" + label + "*]";
        }
        return "[ " + label + " ]";
    }

    private String makeSearchLine(Node node, int number, String name, String open, String close) {
        String url = highlight(node.url, name, open, close);
        return "Found at " + number + ": " + url + " (x" + countVisits(node.url) + ")";
    }

    private String highlight(String url, String name, String open, String close) {
        String shown = Text.shorten(url, SEARCH_URL_WIDTH);
        int start = url.toLowerCase().indexOf(name.toLowerCase());
        int end = start + name.length();
        int visibleLength = url.length();

        if (url.length() > SEARCH_URL_WIDTH) {
            visibleLength = SEARCH_URL_WIDTH - Text.DOTS.length();
        }

        if (end > visibleLength) {
            return shown;
        }
        return shown.substring(0, start) + open + shown.substring(start, end) + close + shown.substring(end);
    }
}
