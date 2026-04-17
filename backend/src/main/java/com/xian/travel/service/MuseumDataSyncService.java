package com.xian.travel.service;

import com.xian.travel.domain.Museum;
import com.xian.travel.domain.MuseumSchedule;
import com.xian.travel.mapper.MuseumMapper;
import com.xian.travel.mapper.MuseumScheduleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class MuseumDataSyncService {
    
    @Autowired
    private AmapApiService amapApiService;
    
    @Autowired
    private MuseumMapper museumMapper;
    
    @Autowired
    private MuseumScheduleMapper museumScheduleMapper;
    
    /**
     * 从高德API同步博物馆数据
     * @return 同步的博物馆数量
     */
    @Transactional
    public int syncMuseumsFromAmap() {
        List<Map<String, Object>> museumsData = amapApiService.searchXiAnMuseums();
        int syncCount = 0;
        
        for (Map<String, Object> data : museumsData) {
            try {
                Museum museum = convertToMuseum(data);
                if (museum != null) {
                    if (saveOrUpdateMuseum(museum)) {
                        syncCount++;
                    }
                }
            } catch (Exception e) {
                System.err.println("处理博物馆数据时发生错误: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        return syncCount;
    }
    
    /**
     * 将高德API返回的数据转换为Museum实体
     * @param data API返回的数据
     * @return Museum实体
     */
    public Museum convertToMuseum(Map<String, Object> data) {
        String name = (String) data.get("name");
        if (name == null || name.isEmpty()) {
            return null;
        }
        
        String address = (String) data.get("address");
        String contact = (String) data.get("tel");
        
        // 从detail_info中获取更多信息
        Map<String, Object> detailInfo = (Map<String, Object>) data.get("detail_info");
        String description = detailInfo != null ? (String) detailInfo.get("business_area") : null;
        
        // 构造Museum实体
        Museum museum = new Museum();
        museum.setName(name);
        museum.setAddress(address != null ? address : "");
        museum.setContact(contact != null ? contact : "");
        
        // 尝试从detail_info中获取开放时间
        String openingHours = detailInfo != null ? (String) detailInfo.get("open_time") : null;
        museum.setOpeningHours(openingHours != null && !openingHours.isEmpty() ? openingHours : "");
        
        // 尝试从detail_info中获取票价信息
        String ticketPrice = detailInfo != null ? (String) detailInfo.get("ticket_price") : null;
        museum.setTicketPrice(ticketPrice != null && !ticketPrice.isEmpty() ? ticketPrice : "");
        
        museum.setDescription(description != null ? description : "");

        // 尝试获取图片URL - 高德API的图片可能在photos或detail_info.photos中
        String imageUrl = null;

        // 首先尝试从detail_info中获取图片
        if (detailInfo != null) {
            List<Map<String, Object>> detailPhotos = (List<Map<String, Object>>) detailInfo.get("photos");
            if (detailPhotos != null && !detailPhotos.isEmpty()) {
                Map<String, Object> photo = detailPhotos.get(0);
                imageUrl = (String) photo.get("url");
            }
        }

        // 如果detail_info中没有图片，尝试从顶层data中获取
        if (imageUrl == null) {
            List<Map<String, Object>> photos = (List<Map<String, Object>>) data.get("photos");
            if (photos != null && !photos.isEmpty()) {
                Map<String, Object> photo = photos.get(0);
                imageUrl = (String) photo.get("url");
            }
        }

        if (imageUrl != null) {
            museum.setImageUrl(imageUrl);
        }
        
        museum.setMaxDailyVisitors(1000);
        museum.setStatus("开放");
        museum.setCreatedAt(LocalDateTime.now());
        museum.setUpdatedAt(LocalDateTime.now());
        
        return museum;
    }
    
    /**
     * 保存或更新博物馆信息
     * @param museum 博物馆实体
     * @return 是否成功
     */
    public boolean saveOrUpdateMuseum(Museum museum) {
        Museum existingMuseum = museumMapper.findByName(museum.getName());
        
        if (existingMuseum == null) {
            museumMapper.insert(museum);
            generateDefaultSchedules(museum.getId());
            return true;
        } else {
            museum.setId(existingMuseum.getId());
            museum.setCreatedAt(existingMuseum.getCreatedAt());
            museum.setUpdatedAt(LocalDateTime.now());
            
            if (museum.getImageUrl() == null || museum.getImageUrl().isEmpty()) {
                museum.setImageUrl(existingMuseum.getImageUrl());
            }
            if (museum.getOpeningHours() == null || museum.getOpeningHours().isEmpty()) {
                museum.setOpeningHours(existingMuseum.getOpeningHours());
            }
            if (museum.getTicketPrice() == null || museum.getTicketPrice().isEmpty()) {
                museum.setTicketPrice(existingMuseum.getTicketPrice());
            }
            
            museumMapper.update(museum);
            return true;
        }
    }
    
    /**
     * 为新博物馆生成默认预约时段（按日期，不分时间段）
     * @param museumId 博物馆ID
     */
    private void generateDefaultSchedules(Long museumId) {
        LocalDate startDate = LocalDate.now();
        
        for (int i = 0; i < 7; i++) {
            LocalDate date = startDate.plusDays(i);
            if (date.getDayOfWeek().getValue() == 1) {
                continue;
            }
            
            MuseumSchedule schedule = new MuseumSchedule();
            schedule.setMuseumId(museumId);
            schedule.setDate(date);
            schedule.setTimeSlot("全天");
            schedule.setCapacity(1000);
            schedule.setRemaining(1000);
            schedule.setCreatedAt(LocalDateTime.now());
            schedule.setUpdatedAt(LocalDateTime.now());
            
            museumScheduleMapper.insert(schedule);
        }
    }
}