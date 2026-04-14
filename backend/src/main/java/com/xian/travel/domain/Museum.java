package com.xian.travel.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("museums")
public class Museum {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    @TableField("name")
    private String name;
    
    @TableField("address")
    private String address;
    
    @TableField("contact")
    private String contact;
    
    @TableField("opening_hours")
    private String openingHours;
    
    @TableField("ticket_price")
    private String ticketPrice;
    
    @TableField("description")
    private String description;
    
    @TableField("image_url")
    private String imageUrl;
    
    @TableField("max_daily_visitors")
    private Integer maxDailyVisitors;
    
    @TableField("status")
    private String status;
    
    @TableField("created_at")
    private LocalDateTime createdAt;
    
    @TableField("updated_at")
    private LocalDateTime updatedAt;

    public Museum() {
    }

    public Museum(String name, String address, String contact, String openingHours, String ticketPrice, String description, String imageUrl, Integer maxDailyVisitors, String status) {
        this.name = name;
        this.address = address;
        this.contact = contact;
        this.openingHours = openingHours;
        this.ticketPrice = ticketPrice;
        this.description = description;
        this.imageUrl = imageUrl;
        this.maxDailyVisitors = maxDailyVisitors;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(String openingHours) {
        this.openingHours = openingHours;
    }

    public String getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(String ticketPrice) {
        this.ticketPrice = ticketPrice;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Integer getMaxDailyVisitors() {
        return maxDailyVisitors;
    }

    public void setMaxDailyVisitors(Integer maxDailyVisitors) {
        this.maxDailyVisitors = maxDailyVisitors;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
