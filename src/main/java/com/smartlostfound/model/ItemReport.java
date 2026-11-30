
package com.smartlostfound.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.smartlostfound.model.enums.ItemStatus;
import com.smartlostfound.model.enums.ReportType;

public abstract class ItemReport {

    private int id;
    private User reporter;
    private String title;
    private String description;
    private Category category;
    private String color;
    private String brand;
    private LocalDate itemDate;
    private String location;
    private Double latitude;
    private Double longitude;
    private String distinguishingFeatures;
    private String imagePath;
    private ItemStatus status;
    private LocalDateTime createdAt;
    private String referenceCode;

    // Empty constructor
    public ItemReport() {
    }

    // Constructor
    public ItemReport(
            int id,
            User reporter,
            String title,
            String description,
            Category category,
            String color,
            String brand,
            LocalDate itemDate,
            String location,
            String distinguishingFeatures,
            String imagePath,
            ItemStatus status,
            LocalDateTime createdAt) {

        this.id = id;
        this.reporter = reporter;
        this.title = title;
        this.description = description;
        this.category = category;
        this.color = color;
        this.brand = brand;
        this.itemDate = itemDate;
        this.location = location;
        this.distinguishingFeatures = distinguishingFeatures;
        this.imagePath = imagePath;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Every subclass must identify its report type
    public abstract ReportType getReportType();

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public User getReporter() {
        return reporter;
    }

    public void setReporter(User reporter) {
        this.reporter = reporter;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public LocalDate getItemDate() {
        return itemDate;
    }

    public void setItemDate(LocalDate itemDate) {
        this.itemDate = itemDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getDistinguishingFeatures() {
        return distinguishingFeatures;
    }

    public void setDistinguishingFeatures(String distinguishingFeatures) {
        this.distinguishingFeatures = distinguishingFeatures;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getReferenceCode() {
        return referenceCode;
    }

    public void setReferenceCode(String referenceCode) {
        this.referenceCode = referenceCode;
    }
}
