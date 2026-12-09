package com.campus.lostfound.model;

/**
 * Represents a claimant's submitted answer for a single verification question.
 */
public class ClaimAnswer {
    public static final String MATCH_EXACT = "EXACT";
    public static final String MATCH_FUZZY = "FUZZY";
    public static final String MATCH_MISMATCH = "MISMATCH";

    private int id;
    private int claimId;
    private int questionId;
    private String questionText;
    private String expectedNormalizedAnswer;
    private String submittedAnswer;
    private String normalizedSubmittedAnswer;
    private String matchType;
    private boolean correct;
    private int editDistance;

    public ClaimAnswer() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }

    public int getQuestionId() { return questionId; }
    public void setQuestionId(int questionId) { this.questionId = questionId; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public String getExpectedNormalizedAnswer() { return expectedNormalizedAnswer; }
    public void setExpectedNormalizedAnswer(String expectedNormalizedAnswer) { this.expectedNormalizedAnswer = expectedNormalizedAnswer; }

    public String getSubmittedAnswer() { return submittedAnswer; }
    public void setSubmittedAnswer(String submittedAnswer) { this.submittedAnswer = submittedAnswer; }

    public String getNormalizedSubmittedAnswer() { return normalizedSubmittedAnswer; }
    public void setNormalizedSubmittedAnswer(String normalizedSubmittedAnswer) { this.normalizedSubmittedAnswer = normalizedSubmittedAnswer; }

    public String getMatchType() { return matchType; }
    public void setMatchType(String matchType) { this.matchType = matchType; }

    public boolean isCorrect() { return correct; }
    public void setCorrect(boolean correct) { this.correct = correct; }

    public int getEditDistance() { return editDistance; }
    public void setEditDistance(int editDistance) { this.editDistance = editDistance; }
}
