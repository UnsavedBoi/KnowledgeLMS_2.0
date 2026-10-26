package knowledgelms.util;

import java.util.Scanner;

/**
 * Shared console I/O utility.
 */
public class ConsoleUtil {

    private static final Scanner scanner = new Scanner(System.in);

    // ── ANSI colour codes ───────────────────────────────────────────────────
    public static final String RESET   = "\u001B[0m";
    public static final String BOLD    = "\u001B[1m";
    public static final String CYAN    = "\u001B[36m";
    public static final String GREEN   = "\u001B[32m";
    public static final String YELLOW  = "\u001B[33m";
    public static final String RED     = "\u001B[31m";
    public static final String BLUE    = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";

    // ── Print helpers ────────────────────────────────────────────────────────
    public static void printHeader(String title) {
        String line = "═".repeat(60);
        System.out.println(CYAN + BOLD);
        System.out.println("  " + line);
        System.out.printf("  %-58s%n", "  " + title);
        System.out.println("  " + line + RESET);
    }

    public static void printSuccess(String msg) { System.out.println(GREEN  + "  ✔  " + msg + RESET); }
    public static void printError  (String msg) { System.out.println(RED    + "  ✘  " + msg + RESET); }
    public static void printInfo   (String msg) { System.out.println(YELLOW + "  ➤  " + msg + RESET); }

    public static void printTableRow(String... cols) {
        StringBuilder sb = new StringBuilder("  │");
        for (String c : cols) sb.append(String.format(" %-22s│", c));
        System.out.println(sb);
    }

    public static void printDivider() {
        System.out.println(BLUE + "  " + "─".repeat(60) + RESET);
    }

    // ── Input helpers ────────────────────────────────────────────────────────
    public static String readString(String prompt) {
        System.out.print(BOLD + "  " + prompt + ": " + RESET);
        return scanner.nextLine().trim();
    }

    /**
     * Reads a password. In a real terminal (CMD / PowerShell) the typed
     * characters are hidden. Inside IntelliJ's Run window there is no real
     * console, so it falls back to normal (visible) input.
     */
    public static String readPassword(String prompt) {
        java.io.Console console = System.console();
        if (console != null) {
            char[] chars = console.readPassword("  %s: ", prompt);
            return (chars == null) ? "" : new String(chars);
        }
        return readString(prompt);
    }

    public static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(BOLD + "  " + prompt + ": " + RESET);
                int val = Integer.parseInt(scanner.nextLine().trim());
                return val;
            } catch (NumberFormatException e) {
                printError("Please enter a valid number.");
            }
        }
    }

    public static void pressEnterToContinue() {
        System.out.print(YELLOW + "\n  Press ENTER to continue..." + RESET);
        scanner.nextLine();
    }

    public static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}
