// Done by: Shahd Ibrahim Jan Mohamed Al Balushi (23F24572)
// Advanced Programming (COMP 20014.1) - Task 3 - supporting class

package omanstaff.model;

/**
 * The four values the server works out and sends back to the client.
 *
 * Grouping them in one object keeps the calculation separate from the code
 * that writes to the socket. AppraisalCalculator fills this in, ServerThread
 * only reads from it.
 */
public class AppraisalResult {

    private double overallScore;
    private String feedbackCategory;
    private double bonusAmount;
    private String promotionRecommendation;

    public AppraisalResult() {
    }

    public AppraisalResult(double overallScore, String feedbackCategory,
                           double bonusAmount, String promotionRecommendation) {
        this.overallScore            = overallScore;
        this.feedbackCategory        = feedbackCategory;
        this.bonusAmount             = bonusAmount;
        this.promotionRecommendation = promotionRecommendation;
    }

    public double getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(double overallScore) {
        this.overallScore = overallScore;
    }

    public String getFeedbackCategory() {
        return feedbackCategory;
    }

    public void setFeedbackCategory(String feedbackCategory) {
        this.feedbackCategory = feedbackCategory;
    }

    public double getBonusAmount() {
        return bonusAmount;
    }

    public void setBonusAmount(double bonusAmount) {
        this.bonusAmount = bonusAmount;
    }

    public String getPromotionRecommendation() {
        return promotionRecommendation;
    }

    public void setPromotionRecommendation(String promotionRecommendation) {
        this.promotionRecommendation = promotionRecommendation;
    }

    @Override
    public String toString() {
        return String.format("Overall: %.2f | %s | Bonus: %.3f OMR | %s",
                             overallScore, feedbackCategory, bonusAmount, promotionRecommendation);
    }
}
