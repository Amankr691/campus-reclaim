package com.campus.lostfound.model;

import java.sql.Date;
import java.sql.Timestamp;

/**
 * Represents a LOST or FOUND item report on campus.
 */
public class Item {
    public static final String TYPE_LOST = "LOST";
    public static final String TYPE_FOUND = "FOUND";

    // LOST statuses
    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_MATCHED = "MATCHED";
    public static final String STATUS_CLOSED = "CLOSED";

    // FOUND statuses
    public static final String STATUS_AVAILABLE = "AVAILABLE";
    public static final String STATUS_CLAIM_PENDING = "CLAIM_PENDING";
    public static final String STATUS_UNDER_REVIEW = "UNDER_REVIEW";
    public static final String STATUS_RETURNED = "RETURNED";
    public static final String STATUS_UNCLAIMED = "UNCLAIMED";

    private int id;
    private int userId;
    private String reporterName;
    private String reporterRollNo;
    private String reporterEmail;
    private String type;
    private String title;
    private String category;
    private String description;
    private String location;
    private Date itemDate;
    private String keptAt;
    private String imagePath;
    private String status;
    private String handedOverTo;
    private Timestamp returnedAt;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Item() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }

    public String getReporterRollNo() { return reporterRollNo; }
    public void setReporterRollNo(String reporterRollNo) { this.reporterRollNo = reporterRollNo; }

    public String getReporterEmail() { return reporterEmail; }
    public void setReporterEmail(String reporterEmail) { this.reporterEmail = reporterEmail; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Date getItemDate() { return itemDate; }
    public void setItemDate(Date itemDate) { this.itemDate = itemDate; }

    public String getKeptAt() { return keptAt; }
    public void setKeptAt(String keptAt) { this.keptAt = keptAt; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getHandedOverTo() { return handedOverTo; }
    public void setHandedOverTo(String handedOverTo) { this.handedOverTo = handedOverTo; }

    public Timestamp getReturnedAt() { return returnedAt; }
    public void setReturnedAt(Timestamp returnedAt) { this.returnedAt = returnedAt; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public boolean isLost() { return TYPE_LOST.equals(type); }
    public boolean isFound() { return TYPE_FOUND.equals(type); }
}
