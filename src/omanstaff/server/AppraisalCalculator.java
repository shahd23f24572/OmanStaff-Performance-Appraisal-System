// Done by: Shahd Ibrahim Jan Mohamed Al Balushi (23F24572)
// Advanced Programming (COMP 20014.1) - Task 3 - appraisal rules

package omanstaff.server;

import omanstaff.model.AppraisalResult;
import omanstaff.model.Employee;
import omanstaff.model.PerformanceScore;

/**
 * Turns the four raw appraisal marks into the overall score, the feedback
 * category, the bonus and the promotion recommendation.
 *
 * None of this touches the database or the network. Keeping the arithmetic in
 * its own class means it can be checked on paper against the tables in the
 * assignment without starting the server at all.
 *
 * Every weight and boundary below is written as a named constant so that the
 * numbers can be compared against the scenario tables at a glance.
 */
public class AppraisalCalculator {

    // Weights for the four parameters. They add up to 1.00, which is the 100%
    // total given in the weightage table.
    private static final double WEIGHT_WORK_QUALITY = 0.35;
    private static final double WEIGHT_ATTENDANCE   = 0.25;
    private static final double WEIGHT_TEAMWORK     = 0.25;
    private static final double WEIGHT_FLEXIBILITY  = 0.15;

    // Score boundaries used by both the feedback table and the promotion table.
    private static final double SCORE_EXCELLENT   = 85.0;
    private static final double SCORE_GOOD        = 70.0;
    private static final double SCORE_SATISFACTORY = 50.0;
    private static final double SCORE_REVIEW      = 75.0;
    private static final double SCORE_CURRENT_ROLE = 60.0;

    // Bonus percentages that go with each feedback band.
    private static final double BONUS_EXCELLENT     = 15.0;
    private static final double BONUS_GOOD          = 10.0;
    private static final double BONUS_SATISFACTORY  = 5.0;
    private static final double BONUS_NONE          = 0.0;

    // Service thresholds for the two promotion outcomes that depend on them.
    private static final int YEARS_STRONG_PROMOTION = 5;
    private static final int YEARS_PROMOTION_REVIEW = 3;

    /**
     * Applies the weights from the scenario and returns the overall score.
     *
     * Each mark is multiplied by its own weight and the four products are
     * added, so an employee who scores 100 everywhere ends up on 100.
     */
    public static double calculateOverallScore(PerformanceScore scores) {
        return (scores.getWorkQualityScore() * WEIGHT_WORK_QUALITY)
             + (scores.getAttendanceScore()  * WEIGHT_ATTENDANCE)
             + (scores.getTeamworkScore()    * WEIGHT_TEAMWORK)
             + (scores.getFlexibilityScore() * WEIGHT_FLEXIBILITY);
    }

    /**
     * Picks the feedback wording for a score.
     *
     * The bands in the assignment are written as 50 to 69 and 70 to 84, but a
     * weighted score is rarely a whole number. A value such as 69.4 has to
     * land somewhere, so the bands are treated as continuous: anything below
     * 70 that is at least 50 counts as Satisfactory, and anything below 85
     * that is at least 70 counts as Good Performance.
     */
    public static String determineFeedback(double overallScore) {
        if (overallScore < SCORE_SATISFACTORY) {
            return "Needs Improvement";
        } else if (overallScore < SCORE_GOOD) {
            return "Satisfactory";
        } else if (overallScore < SCORE_EXCELLENT) {
            return "Good Performance";
        } else {
            return "Excellent Performance";
        }
    }

    /**
     * Returns the bonus percentage that belongs to a score. The bands are the
     * same ones used by determineFeedback, so the two always agree.
     */
    public static double determineBonusPercentage(double overallScore) {
        if (overallScore < SCORE_SATISFACTORY) {
            return BONUS_NONE;
        } else if (overallScore < SCORE_GOOD) {
            return BONUS_SATISFACTORY;
        } else if (overallScore < SCORE_EXCELLENT) {
            return BONUS_GOOD;
        } else {
            return BONUS_EXCELLENT;
        }
    }

    /**
     * Works out the money value of the bonus from the salary and the score.
     */
    public static double calculateBonusAmount(double salary, double overallScore) {
        double percentage = determineBonusPercentage(overallScore);
        return salary * percentage / 100.0;
    }

    /**
     * Decides the promotion wording from the score and the years of service.
     *
     * The order of these conditions matters. An employee can have an excellent
     * score and still fail the first rule because of short service, and the
     * chain then carries them down to the next line that fits. Employee 102 in
     * the test data is exactly that case: a score above 85 but only two years
     * in the job, so the answer is Continue in Current Role rather than a
     * promotion. Reordering the conditions would give the wrong answer.
     */
    public static String determinePromotion(double overallScore, int yearsOfService) {
        if (overallScore >= SCORE_EXCELLENT && yearsOfService >= YEARS_STRONG_PROMOTION) {
            return "Strongly Recommended for Promotion";
        } else if (overallScore >= SCORE_REVIEW && yearsOfService >= YEARS_PROMOTION_REVIEW) {
            return "Recommended for Promotion Review";
        } else if (overallScore >= SCORE_CURRENT_ROLE) {
            return "Continue in Current Role";
        } else {
            return "Training and Performance Improvement Required";
        }
    }

    /**
     * Runs the whole appraisal in one call and hands back everything the
     * client needs to display.
     */
    public static AppraisalResult evaluate(Employee employee, PerformanceScore scores) {
        double overall   = calculateOverallScore(scores);
        String feedback  = determineFeedback(overall);
        double bonus     = calculateBonusAmount(employee.getSalary(), overall);
        String promotion = determinePromotion(overall, employee.getYearsOfService());

        return new AppraisalResult(overall, feedback, bonus, promotion);
    }
}
