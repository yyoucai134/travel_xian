package com.xian.travel.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("all_attractions")
public class AllAttraction {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String gaodeId;

    private String name;

    private String type;

    private String address;

    private String pname;

    private String cityname;

    private String adname;

    private Double longitude;

    private Double latitude;

    private String tel;

    private String ticketPrice;

    private String openTime;

    private String description;

    // ========== 新增：图片URL字段 ==========
    private String imageUrl;
    // ====================================

    // ========== 新增：最后人流量时间字段（用于景区回收功能） ==========
    private LocalDateTime lastTrafficTime;
    // ==============================================================

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getGaodeId() { return gaodeId; }
    public void setGaodeId(String gaodeId) { this.gaodeId = gaodeId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPname() { return pname; }
    public void setPname(String pname) { this.pname = pname; }

    public String getCityname() { return cityname; }
    public void setCityname(String cityname) { this.cityname = cityname; }

    public String getAdname() { return adname; }
    public void setAdname(String adname) { this.adname = adname; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public String getTel() { return tel; }
    public void setTel(String tel) { this.tel = tel; }

    public String getTicketPrice() { return ticketPrice; }
    public void setTicketPrice(String ticketPrice) { this.ticketPrice = ticketPrice; }

    public String getOpenTime() { return openTime; }
    public void setOpenTime(String openTime) { this.openTime = openTime; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    // ========== 新增：imageUrl 的 getter/setter ==========
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    // ===================================================

    // ========== 新增：lastTrafficTime 的 getter/setter ==========
    public LocalDateTime getLastTrafficTime() { return lastTrafficTime; }
    public void setLastTrafficTime(LocalDateTime lastTrafficTime) { this.lastTrafficTime = lastTrafficTime; }
    // ============================================================

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}