
package test;

import main.CreditScore;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class CreditScoreTest {

    @Test
    void balanceBelow1000Returns372() {
        assertEquals(372, CreditScore.calculateCreditScore(-100));
        assertEquals(372, CreditScore.calculateCreditScore(0));
        assertEquals(372, CreditScore.calculateCreditScore(999.99));
    }

    @Test
    void balanceBetween1000And5000Returns567() {
        assertEquals(567, CreditScore.calculateCreditScore(1000));
        assertEquals(567, CreditScore.calculateCreditScore(2500));
        assertEquals(567, CreditScore.calculateCreditScore(4999.99));
    }

    @Test
    void balanceBetween5000And10000Returns792() {
        assertEquals(792, CreditScore.calculateCreditScore(5000));
        assertEquals(792, CreditScore.calculateCreditScore(7500));
        assertEquals(792, CreditScore.calculateCreditScore(9999.99));
    }

    @Test
    void balanceAtLeast10000Returns850() {
        assertEquals(850, CreditScore.calculateCreditScore(10000));
        assertEquals(850, CreditScore.calculateCreditScore(20000));
    }

    @Test
    void poorScoreReturnsCorrectExplanation() {
        String explanation = CreditScore.explainCreditScore(500);

        assertTrue(explanation.contains("below average"));
        assertTrue(explanation.contains("improving your financial habits"));
    }

    @Test
    void averageScoreReturnsCorrectExplanation() {
        String explanation = CreditScore.explainCreditScore(2500);

        assertTrue(explanation.contains("average"));
        assertTrue(explanation.contains("healthy financial habits"));
    }

    @Test
    void excellentScoreReturnsCorrectExplanation() {
        String explanation = CreditScore.explainCreditScore(10000);

        assertTrue(explanation.contains("excellent"));
        assertTrue(explanation.contains("financial responsibility"));
    }
}
