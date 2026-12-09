package com.campus.lostfound.model;

import java.sql.Timestamp;

/**
 * Explainable match score breakdown between a LOST item and a FOUND item.
 */
public class MatchResult {
    private int lostItemId;
    private int foundItemId;
    private Item lostItem;
    private Item foundItem;
    private int totalScore;
    private int categoryScore;
    private int locationScore;
    private int textScore;
    private int dateScore;
    private String explanation;
    private Timestamp computedAt;

    public MatchResult() {}

    public int getLostItemId() { return lostItemId; }
    public void setLostItemId(int lostItemId) { this.lostItemId = lostItemId; }

    public int getFoundItemId() { return foundItemId; }
    public void setFoundItemId(int foundItemId) { this.foundItemId = foundItemId; }

    public Item getLostItem() { return lostItem; }
    public void setLostItem(Item lostItem) { this.lostItem = lostItem; }

    public Item getFoundItem() { return foundItem; }
    public void setFoundItem(Item foundItem) { this.foundItem = foundItem; }

    public int getTotalScore() { return totalScore; }
    public void setTotalScore(int totalScore) { this.totalScore = totalScore; }

    public int getCategoryScore() { return categoryScore; }
    public void setCategoryScore(int categoryScore) { this.categoryScore = categoryScore; }

    public int getLocationScore() { return locationScore; }
    public void setLocationScore(int locationScore) { this.locationScore = locationScore; }

    public int getTextScore() { return textScore; }
    public void setTextScore(int textScore) { this.textScore = textScore; }

    public int getDateScore() { return dateScore; }
    public void setDateScore(int dateScore) { this.dateScore = dateScore; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public Timestamp getComputedAt() { return computedAt; }
    public void setComputedAt(Timestamp computedAt) { this.computedAt = computedAt; }
}
