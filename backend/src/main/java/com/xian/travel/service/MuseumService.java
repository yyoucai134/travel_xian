package com.xian.travel.service;

import com.xian.travel.domain.Museum;
import com.xian.travel.domain.MuseumSchedule;
import com.xian.travel.mapper.MuseumMapper;
import com.xian.travel.mapper.MuseumScheduleMapper;
import com.xian.travel.service.AmapApiService;
import com.xian.travel.service.MuseumDataSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class MuseumService {
    
    @Autowired
    private MuseumMapper museumMapper;
    
    @Autowired
    private MuseumScheduleMapper museumScheduleMapper;
    
    @Autowired
    private AmapApiService amapApiService;
    
    @Autowired
    private MuseumDataSyncService museumDataSyncService;
    
    public List<Museum> getAllMuseums() {
        return museumMapper.findAllActiveMuseums();
    }
    
    public Museum getMuseumById(Long id) {
        return museumMapper.findById(id);
    }
    
    public List<MuseumSchedule> getSchedulesByMuseumId(Long museumId) {
        LocalDate today = LocalDate.now();
        return museumScheduleMapper.findSchedulesByMuseumId(museumId, today);
    }
    
    public MuseumSchedule getScheduleById(Long id) {
        return museumScheduleMapper.findById(id);
    }
    
    /**
     * 搜索博物馆
     * @param keyword 关键词
     * @return 博物馆列表
     */
    public List<Museum> searchMuseums(String keyword) {
        System.out.println("=== 开始搜索博物馆，关键词: " + keyword + " ===");

        // 首先从本地数据库搜索
        List<Museum> localMuseums = museumMapper.searchByName(keyword);
        System.out.println("本地数据库搜索结果数量: " + localMuseums.size());

        // 如果本地有结果，直接返回
        if (!localMuseums.isEmpty()) {
            System.out.println("本地数据库找到结果，直接返回");
            return localMuseums;
        }

        // 本地没有结果，从高德API搜索（不限制类型，只用关键词搜索）
        System.out.println("本地没有结果，从高德API搜索...");
        List<Map<String, Object>> apiResults = amapApiService.searchMuseums("610100", keyword, null, 1, 20);
        System.out.println("高德API返回结果数量: " + apiResults.size());

        for (Map<String, Object> result : apiResults) {
            try {
                Museum museum = museumDataSyncService.convertToMuseum(result);
                if (museum != null) {
                    System.out.println("处理高德API结果: " + museum.getName() + ", 地址: " + museum.getAddress());
                    // 保存到数据库
                    museumDataSyncService.saveOrUpdateMuseum(museum);
                }
            } catch (Exception e) {
                System.err.println("处理搜索结果时发生错误: " + e.getMessage());
                e.printStackTrace();
            }
        }

        // 再次从本地数据库搜索（包含新添加的结果）
        List<Museum> finalResults = museumMapper.searchByName(keyword);
        System.out.println("最终搜索结果数量: " + finalResults.size());
        System.out.println("=== 搜索完成 ===");
        return finalResults;
    }
}
