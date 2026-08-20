// Done by: Shahd Ibrahim Jan Mohamed Al Balushi (23F24572)
// Advanced Programming (COMP 20014.1) - Task 3 - supporting class

package omanstaff.model;

/**
 * The four raw appraisal marks recorded for one employee, taken straight from
 * the PERFORMANCESCORE table.
 *
 * Nothing is weighted at this point. These are the numbers exactly as the
 * appraiser entered them, and AppraisalCalculator turns them into the overall
 * score later.
 */
public class PerformanceScore {

    private int    employeeId;
    private double workQualityScore;
    private double attendanceScore;
    private double teamworkScore;
    private double flexibilityScore;

    public PerformanceScore() {
    }

    public PerformanceScore(int employeeId, double workQualityScore, double attendanceScore,
                            double teamworkScore, double flexibilityScore) {
        this.employeeId       = employeeId;
        this.workQualityScore = workQualityScore;
        this.attendanceScore  = attendanceScore;
        this.teamworkScore    = teamworkScore;
        this.flexibilityScore = flexibilityScore;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public double getWorkQualityScore() {
        return workQualityScore;
    }

    public void setWorkQualityScore(double workQualityScore) {
        this.workQualityScore = workQualityScore;
    }

    public double getAttendanceScore() {
        return attendanceScore;
    }

    public void setAttendanceScore(double attendanceScore) {
        this.attendanceScore = attendanceScore;
    }

    public double getTeamworkScore() {
        return teamworkScore;
    }

    public void setTeamworkScore(double teamworkScore) {
        this.teamworkScore = teamworkScore;
    }

    public double getFlexibilityScore() {
        return flexibilityScore;
    }

    public void setFlexibilityScore(double flexibilityScore) {
        this.flexibilityScore = flexibilityScore;
    }

    @Override
    public String toString() {
        return String.format("Work Quality: %.1f | Attendance: %.1f | Teamwork: %.1f | Flexibility: %.1f",
                             workQualityScore, attendanceScore, teamworkScore, flexibilityScore);
    }
}
