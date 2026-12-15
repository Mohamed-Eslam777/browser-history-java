package browserhistory.ui;

import java.util.Scanner;

public class Input {
    private static Scanner scanner = new Scanner(System.in);

    public static String readLine() {
        if (!scanner.hasNextLine()) {
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    public static String ask(String prompt) {
        System.out.print(prompt);
        return readLine();
    }

    public static int readChoice() {
        try {
            return Integer.parseInt(readLine());
        } catch (NumberFormatException e) {
            return Choice.INVALID;
        }
    }
}
