package com.campus.lostfound.service;

import com.campus.lostfound.dao.ClaimDAO;
import com.campus.lostfound.dao.HistoryDAO;
import com.campus.lostfound.dao.ItemDAO;
import com.campus.lostfound.dao.QuestionDAO;
import com.campus.lostfound.model.Claim;
import com.campus.lostfound.model.ClaimAnswer;
import com.campus.lostfound.model.Item;
import com.campus.lostfound.model.VerificationQuestion;
import com.campus.lostfound.util.TextUtil;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Verifies claimant answers against hidden finder questions using normalization
 * and small-edit-distance tolerance, enforces max 2 attempts, and escalates conflicts.
 */
public class VerificationService {

    public static final int MAX_ATTEMPTS_PER_ITEM = 2;

    private final ItemDAO itemDAO;
    private final QuestionDAO questionDAO;
    private final ClaimDAO claimDAO;
    private final HistoryDAO historyDAO;

    public VerificationService() {
        this.itemDAO = new ItemDAO();
        this.questionDAO = new QuestionDAO();
        this.claimDAO = new ClaimDAO();
        this.historyDAO = new HistoryDAO();
    }

    public VerificationService(ItemDAO itemDAO, QuestionDAO questionDAO,
                               ClaimDAO claimDAO, HistoryDAO historyDAO) {
        this.itemDAO = itemDAO;
        this.questionDAO = questionDAO;
        this.claimDAO = claimDAO;
        this.historyDAO = historyDAO;
    }

    /**
     * Pure evaluation logic (testable without a database).
     * Evaluates submitted answers against expected normalized answers.
     */
    public Claim evaluateAnswers(List<VerificationQuestion> questions,
                                 Map<Integer, String> submittedAnswersByQuestionId) {
        if (questions == null || questions.isEmpty()) {
            throw new IllegalArgumentException("No verification questions configured for this item.");
        }

        List<ClaimAnswer> evaluatedAnswers = new ArrayList<>();
        int correctCount = 0;

        for (VerificationQuestion q : questions) {
            String rawSubmitted = submittedAnswersByQuestionId.getOrDefault(q.getId(), "");
            String normSubmitted = TextUtil.normalizeAnswer(rawSubmitted);
            String normExpected = TextUtil.normalizeAnswer(q.getNormalizedAnswer());

            int distance = TextUtil.levenshteinDistance(normSubmitted, normExpected);
            String matchType;
            boolean isCorrect;

            if (!normSubmitted.isEmpty() && normSubmitted.equals(normExpected)) {
                matchType = ClaimAnswer.MATCH_EXACT;
                isCorrect = true;
            } else if (isTolerantMatch(normSubmitted, normExpected, distance)) {
                matchType = ClaimAnswer.MATCH_FUZZY;
                isCorrect = true;
            } else {
                matchType = ClaimAnswer.MATCH_MISMATCH;
                isCorrect = false;
            }

            if (isCorrect) {
                correctCount++;
            }

            ClaimAnswer ca = new ClaimAnswer();
            ca.setQuestionId(q.getId());
            ca.setQuestionText(q.getQuestionText());
            ca.setExpectedNormalizedAnswer(normExpected);
            ca.setSubmittedAnswer(rawSubmitted == null ? "" : rawSubmitted.trim());
            ca.setNormalizedSubmittedAnswer(normSubmitted);
            ca.setMatchType(matchType);
            ca.setCorrect(isCorrect);
            ca.setEditDistance(distance);
            evaluatedAnswers.add(ca);
        }

        int total = questions.size();
        double score = Math.round((correctCount * 10000.0) / total) / 100.0;
        String status = (correctCount == total)
                ? Claim.STATUS_APPROVED_PENDING_HANDOVER
                : Claim.STATUS_DISPUTED;

        Claim claim = new Claim();
        claim.setTotalQuestions(total);
        claim.setCorrectCount(correctCount);
        claim.setVerificationScore(score);
        claim.setStatus(status);
        claim.setAnswers(evaluatedAnswers);
        return claim;
    }

    /**
     * Submits a claim in the database, enforcing attempt limits and updating item status.
     */
    public Claim submitClaim(int foundItemId, Integer lostItemId, int claimantId,
                             Map<Integer, String> submittedAnswers) throws SQLException {
        Item foundItem = itemDAO.findById(foundItemId);
        if (foundItem == null || !foundItem.isFound()) {
            throw new IllegalArgumentException("Found item not found.");
        }
        if (Item.STATUS_RETURNED.equals(foundItem.getStatus())
                || Item.STATUS_UNCLAIMED.equals(foundItem.getStatus())) {
            throw new IllegalStateException("This item is no longer open for claims.");
        }
        if (foundItem.getUserId() == claimantId) {
            throw new IllegalStateException("You cannot claim an item you reported as found.");
        }

        int priorAttempts = claimDAO.countAttemptsByUserAndItem(foundItemId, claimantId);
        if (priorAttempts >= MAX_ATTEMPTS_PER_ITEM) {
            throw new IllegalStateException("Maximum " + MAX_ATTEMPTS_PER_ITEM
                    + " claim attempts reached for this item.");
        }

        List<VerificationQuestion> questions = questionDAO.findByItemIdWithAnswers(foundItemId);
        Claim evaluated = evaluateAnswers(questions, submittedAnswers);
        evaluated.setFoundItemId(foundItemId);
        evaluated.setLostItemId(lostItemId);
        evaluated.setClaimantId(claimantId);
        evaluated.setAttemptNumber(priorAttempts + 1);

        int claimId = claimDAO.createClaimWithAnswers(evaluated, evaluated.getAnswers());

        int distinctClaimants = claimDAO.countDistinctClaimantsForItem(foundItemId);
        if (distinctClaimants > 1 || Claim.STATUS_DISPUTED.equals(evaluated.getStatus())) {
            itemDAO.updateStatus(foundItemId, Item.STATUS_UNDER_REVIEW);
        } else {
            itemDAO.updateStatus(foundItemId, Item.STATUS_CLAIM_PENDING);
        }

        String action = Claim.STATUS_APPROVED_PENDING_HANDOVER.equals(evaluated.getStatus())
                ? "CLAIM_AUTO_APPROVED"
                : "CLAIM_DISPUTED";
        String details = String.format("Claim #%d (attempt %d) scored %d/%d (%s).",
                claimId, evaluated.getAttemptNumber(),
                evaluated.getCorrectCount(), evaluated.getTotalQuestions(),
                evaluated.getStatus());
        historyDAO.logAction(foundItemId, claimId, claimantId, action, details);

        return evaluated;
    }

    private boolean isTolerantMatch(String submitted, String expected, int distance) {
        if (submitted.isEmpty() || expected.isEmpty()) {
            return false;
        }
        if (expected.length() >= 6) {
            return distance <= 2;
        }
        if (expected.length() >= 4) {
            return distance <= 1;
        }
        return false;
    }
}
