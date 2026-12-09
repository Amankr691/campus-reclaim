package com.campus.lostfound.model;

import java.sql.Timestamp;

/**
 * Hidden verification question set by a finder for a FOUND item.
 * Note: normalizedAnswer must only be populated for VerificationService and Admin review.
 */
public class VerificationQuestion {
    private int id;
    private int itemId;
    private int questionOrder;
    private String questionText;
    private String normalizedAnswer;
    private Timestamp createdAt;

    public VerificationQuestion() {}

    public VerificationQuestion(int id, int itemId, int questionOrder, String questionText, String normalizedAnswer) {
        this.id = id;
        this.itemId = itemId;
        this.questionOrder = questionOrder;
        this.questionText = questionText;
        this.normalizedAnswer = normalizedAnswer;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getItemId() { return itemId; }
    public void setItemId(int itemId) { this.itemId = itemId; }

    public int getQuestionOrder() { return questionOrder; }
    public void setQuestionOrder(int questionOrder) { this.questionOrder = questionOrder; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public String getNormalizedAnswer() { return normalizedAnswer; }
    public void setNormalizedAnswer(String normalizedAnswer) { this.normalizedAnswer = normalizedAnswer; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
