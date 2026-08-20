// Done by: Shahd Ibrahim Jan Mohamed Al Balushi (23F24572)
// Advanced Programming (COMP 20014.1) - Shared display helper

package omanstaff.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Drawing helpers for the console screens.
 *
 * All three programs print headers, boxes and separators, so the drawing code
 * lives here rather than being repeated in each of them. Changing the width or
 * the border style in this one file changes every screen at once.
 *
 * Everything is plain ASCII on purpose. Coloured output through ANSI escape
 * codes looks good in a terminal but the NetBeans Output window does not
 * interpret them, so the screenshots would fill up with characters like [32m
 * instead of colour. Box drawing characters have the same problem when the
 * console code page is not UTF-8.
 */
public class ConsoleUI {

    /** Every box and rule is this wide, so the screens line up with each other. */
    public static final int WIDTH = 64;

    public static final String STUDENT_NAME = "Shahd Ibrahim Jan Mohamed Al Balushi";
    public static final String STUDENT_ID   = "23F24572";
    public static final String MODULE       = "Advanced Programming (COMP 20014.1)";

    private static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** A line of repeated characters, used for the top and bottom of a box. */
    public static String rule(char character) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < WIDTH; i++) {
            line.append(character);
        }
        return line.toString();
    }

    /**
     * Centres a piece of text inside the box width.
     *
     * Integer division drops the remainder, so an odd amount of spare space
     * leaves the text one character left of true centre. That is close enough
     * to look right and avoids the line ever running over the width.
     */
    public static String centre(String text) {
        if (text.length() >= WIDTH) {
            return text;
        }
        int padding = (WIDTH - text.length()) / 2;
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < padding; i++) {
            line.append(' ');
        }
        return line.append(text).toString();
    }

    /**
     * The banner every program opens with.
     *
     * Kept to four lines inside the rules. It names the program, then the
     * student, then whichever detail matters for that program, so a screenshot
     * of anything running identifies whose work it is without filling half the
     * window before the first result appears.
     *
     * @param programTitle which of the three programs this is
     * @param detail       one line that matters here, such as the database
     *                     the server is using or the collection the menu holds
     */
    public static void banner(String programTitle, String detail) {
        System.out.println();
        System.out.println(rule('='));
        System.out.println("  OmanStaff Appraisal System  -  " + programTitle);
        System.out.println("  " + STUDENT_NAME + "  (" + STUDENT_ID + ")");
        System.out.println("  " + detail);
        System.out.println(rule('='));
        System.out.println();
    }

    /** A section heading inside a screen. */
    public static void section(String title) {
        System.out.println(rule('-'));
        System.out.println("  " + title.toUpperCase());
        System.out.println(rule('-'));
    }

    /** One labelled value, with the labels of a screen kept in one column. */
    public static void field(String label, String value) {
        System.out.printf("  %-20s : %s%n", label, value);
    }

    /**
     * One appraisal parameter, shown with its weight, the mark that was
     * recorded, and how many points that mark actually adds to the overall
     * score once the weight is applied.
     *
     * The last column is what makes the weighting visible. A mark of 92 under
     * a 35% weight contributes 32.20, and the four contributions add up to the
     * overall score at the bottom of the table.
     */
    public static void parameterLine(String label, double score, int weightPercent) {
        double contribution = score * weightPercent / 100.0;
        System.out.printf("  %-16s %4d%%   %5.1f   %11.2f%n",
                          label, weightPercent, score, contribution);
    }

    /** Current time, printed in front of each server log line. */
    public static String timestamp() {
        return LocalDateTime.now().format(STAMP);
    }

    /** A server log line, stamped so the order of events is visible. */
    public static void log(String message) {
        System.out.println("[" + timestamp() + "] " + message);
    }

    public static void blank() {
        System.out.println();
    }
}
