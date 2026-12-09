package com.campus.lostfound.service;

import com.campus.lostfound.model.Claim;
import com.campus.lostfound.model.ClaimAnswer;
import com.campus.lostfound.model.VerificationQuestion;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VerificationServiceTest {

    private final VerificationService verificationService = new VerificationService(null, null, null, null);

    private List<VerificationQuestion> idCardQuestions() {
        return List.of(
                new VerificationQuestion(7, 11, 1, "What is the full name printed on the ID card?", "aarav mehta"),
                new VerificationQuestion(8, 11, 2, "What is the roll number printed on the ID card?", "cs2023001"),
                new VerificationQuestion(9, 11, 3, "What department is listed on the card?", "computer science")
        );
    }

    @Test
    void evaluateAnswers_exactMatchApprovesClaim() {
        Claim result = verificationService.evaluateAnswers(
                idCardQuestions(),
                Map.of(7, "Aarav Mehta", 8, "CS2023001", 9, "Computer Science")
        );

        assertEquals(Claim.STATUS_APPROVED_PENDING_HANDOVER, result.getStatus());
        assertEquals(3, result.getCorrectCount());
        assertEquals(100.0, result.getVerificationScore());
        assertTrue(result.getAnswers().stream().allMatch(a -> ClaimAnswer.MATCH_EXACT.equals(a.getMatchType())));
    }

    @Test
    void evaluateAnswers_normalizationAndSmallTypoAcceptedAsFuzzy() {
        // Punctuation/casing differences on q8 -> EXACT; 1-char typos on q7 and q9 -> FUZZY
        Claim result = verificationService.evaluateAnswers(
                idCardQuestions(),
                Map.of(7, "  Aarv Mehta! ", 8, "  CS2023001! ", 9, "Computr Science")
        );

        assertEquals(Claim.STATUS_APPROVED_PENDING_HANDOVER, result.getStatus());
        assertEquals(3, result.getCorrectCount());
        assertEquals(ClaimAnswer.MATCH_FUZZY, result.getAnswers().get(0).getMatchType());
        assertEquals(ClaimAnswer.MATCH_EXACT, result.getAnswers().get(1).getMatchType());
        assertEquals(ClaimAnswer.MATCH_FUZZY, result.getAnswers().get(2).getMatchType());
    }

    @Test
    void evaluateAnswers_partialCorrectTriggersDisputedStatus() {
        Claim result = verificationService.evaluateAnswers(
                idCardQuestions(),
                Map.of(7, "Aarav Mehta", 8, "CS2023001", 9, "Mechanical")
        );

        assertEquals(Claim.STATUS_DISPUTED, result.getStatus());
        assertEquals(2, result.getCorrectCount());
        assertEquals(3, result.getTotalQuestions());
        assertFalse(result.getAnswers().get(2).isCorrect());
    }

    @Test
    void evaluateAnswers_competingClaimantAllWrongTriggersDisputed() {
        Claim result = verificationService.evaluateAnswers(
                idCardQuestions(),
                Map.of(7, "Rohan Verma", 8, "ME2023027", 9, "Mechanical")
        );

        assertEquals(Claim.STATUS_DISPUTED, result.getStatus());
        assertEquals(0, result.getCorrectCount());
        assertEquals(0.0, result.getVerificationScore());
        assertTrue(result.getAnswers().stream().allMatch(a -> ClaimAnswer.MATCH_MISMATCH.equals(a.getMatchType())));
    }

    @Test
    void evaluateAnswers_shortAnswersRequireExactMatch() {
        List<VerificationQuestion> calcQuestions = List.of(
                new VerificationQuestion(3, 9, 1, "What initials are written inside the cover?", "pn"),
                new VerificationQuestion(4, 9, 2, "What color ink was used?", "black")
        );

        Claim result = verificationService.evaluateAnswers(
                calcQuestions,
                Map.of(3, "pm", 4, "black")
        );

        assertEquals(Claim.STATUS_DISPUTED, result.getStatus());
        assertEquals(1, result.getCorrectCount());
        assertFalse(result.getAnswers().get(0).isCorrect(), "2-char answer 'pn' must not fuzzy-match 'pm'");
    }
}
