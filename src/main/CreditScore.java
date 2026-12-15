
package main;

public final class CreditScore {

    private CreditScore() {}

    public static int calculateCreditScore(double balance) {
        if (balance < 1000) {
            return 372;
        }
        if (balance < 5000 && balance >= 1000) {
            return 567;
        }
        if (balance < 10000 && balance >= 5000) {
            return 792;
        }
        return 850;
    }

    public static String explainCreditScore(double balance) {
        int score = calculateCreditScore(balance);
        if (score < 500) {
            return "Your credit score is below average. "
                + "Consider improving your financial habits.";
        }
        if (score < 750 && score >= 500) {
            return "Your credit score is average. "
                + "Keep up the good work and maintain healthy financial habits.";
        }
        return "Your credit score is excellent! "
            + "You have demonstrated strong financial responsibility.";
    }
}
