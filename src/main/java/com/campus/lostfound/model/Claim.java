package com.campus.lostfound.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a student's ownership claim on a FOUND item.
 */
public class Claim {
    public static final String STATUS_APPROVED_PENDING_HANDOVER = "APPROVED_PENDING_HANDOVER";
    public static final String STATUS_DISPUTED = "DISPUTED";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_COMPLETED = "COMPLETED";

    private int id;
    private int foundItemId;
    private Integer lostItemId;
    private int claimantId;
    private String claimantName;
    private String claimantRollNo;
    private String claimantEmail;
    private String claimantPhone;
    private String foundItemTitle;
    private String foundItemCategory;
    private String foundItemLocation;
    private String foundItemKeptAt;
    private String foundItemStatus;
    private int attemptNumber;
    private String status;
    private double verificationScore;
    private int correctCount;
    private int totalQuestions;
    private String adminRemark;
    private Integer reviewedBy;
    private String reviewerName;
    private Timestamp reviewedAt;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private List<ClaimAnswer> answers = new ArrayList<>();

    public Claim() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFoundItemId() { return foundItemId; }
    public void setFoundItemId(int foundItemId) { this.foundItemId = foundItemId; }

    public Integer getLostItemId() { return lostItemId; }
    public void setLostItemId(Integer lostItemId) { this.lostItemId = lostItemId; }

    public int getClaimantId() { return claimantId; }
    public void setClaimantId(int claimantId) { this.claimantId = claimantId; }

    public String getClaimantName() { return claimantName; }
    public void setClaimantName(String claimantName) { this.claimantName = claimantName; }

    public String getClaimantRollNo() { return claimantRollNo; }
    public void setClaimantRollNo(String claimantRollNo) { this.claimantRollNo = claimantRollNo; }

    public String getClaimantEmail() { return claimantEmail; }
    public void setClaimantEmail(String claimantEmail) { this.claimantEmail = claimantEmail; }

    public String getClaimantPhone() { return claimantPhone; }
    public void setClaimantPhone(String claimantPhone) { this.claimantPhone = claimantPhone; }

    public String getFoundItemTitle() { return foundItemTitle; }
    public void setFoundItemTitle(String foundItemTitle) { this.foundItemTitle = foundItemTitle; }

    public String getFoundItemCategory() { return foundItemCategory; }
    public void setFoundItemCategory(String foundItemCategory) { this.foundItemCategory = foundItemCategory; }

    public String getFoundItemLocation() { return foundItemLocation; }
    public void setFoundItemLocation(String foundItemLocation) { this.foundItemLocation = foundItemLocation; }

    public String getFoundItemKeptAt() { return foundItemKeptAt; }
    public void setFoundItemKeptAt(String foundItemKeptAt) { this.foundItemKeptAt = foundItemKeptAt; }

    public String getFoundItemStatus() { return foundItemStatus; }
    public void setFoundItemStatus(String foundItemStatus) { this.foundItemStatus = foundItemStatus; }

    public int getAttemptNumber() { return attemptNumber; }
    public void setAttemptNumber(int attemptNumber) { this.attemptNumber = attemptNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getVerificationScore() { return verificationScore; }
    public void setVerificationScore(double verificationScore) { this.verificationScore = verificationScore; }

    public int getCorrectCount() { return correctCount; }
    public void setCorrectCount(int correctCount) { this.correctCount = correctCount; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public String getAdminRemark() { return adminRemark; }
    public void setAdminRemark(String adminRemark) { this.adminRemark = adminRemark; }

    public Integer getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(Integer reviewedBy) { this.reviewedBy = reviewedBy; }

    public String getReviewerName() { return reviewerName; }
    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }

    public Timestamp getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(Timestamp reviewedAt) { this.reviewedAt = reviewedAt; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public List<ClaimAnswer> getAnswers() { return answers; }
    public void setAnswers(List<ClaimAnswer> answers) { this.answers = answers; }
}
