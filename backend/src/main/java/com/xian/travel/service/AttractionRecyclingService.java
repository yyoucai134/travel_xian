package com.xian.travel.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xian.travel.domain.AllAttraction;
import com.xian.travel.mapper.AllAttractionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 景区回收服务
 * 功能：自动检测并删除超过30天无人流量数据的景区
 */
@Service
public class AttractionRecyclingService {

    private static final Logger log = LoggerFactory.getLogger(AttractionRecyclingService.class);

    private final AllAttractionMapper allAttractionMapper;

    // 配置：超过多少天无人流量数据则删除景区（默认30天）
    @Value("${app.recycling.days-threshold:30}")
    private int daysThreshold;

    public AttractionRecyclingService(AllAttractionMapper allAttractionMapper) {
        this.allAttractionMapper = allAttractionMapper;
    }

    /**
     * 定时任务：每天凌晨3点检测并删除废弃景区
     * cron表达式: 秒 分 时 日 月 周
     * 0 0 3 * * ? 表示每天凌晨3点执行
     */
    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional
    public void detectAndDeleteAbandonedAttractions() {
        log.info("========== 开始执行景区回收检测任务 ==========");
        log.info("检测阈值: {} 天无人流量数据", daysThreshold);

        try {
            // 1. 查询所有景区
            List<AllAttraction> allAttractions = allAttractionMapper.selectList(
                    Wrappers.<AllAttraction>lambdaQuery()
                            .isNotNull(AllAttraction::getLastTrafficTime)
            );

            log.info("共有 {} 个景区需要检测", allAttractions.size());

            LocalDateTime now = LocalDateTime.now();
            int deletedCount = 0;

            // 2. 检测每个景区的最后人流量时间
            for (AllAttraction attraction : allAttractions) {
                LocalDateTime lastTrafficTime = attraction.getLastTrafficTime();
                
                if (lastTrafficTime == null) {
                    // 如果没有记录人流量时间，设置为当前时间（首次检测）
                    attraction.setLastTrafficTime(now);
                    allAttractionMapper.updateById(attraction);
                    continue;
                }

                // 计算距离上次人流量的天数
                long daysSinceLastTraffic = ChronoUnit.DAYS.between(lastTrafficTime, now);

                // 3. 如果超过阈值天数，删除景区
                if (daysSinceLastTraffic > daysThreshold) {
                    log.info("景区 [{}] (ID: {}) 已 {} 天无人流量数据，执行删除",
                            attraction.getName(), attraction.getId(), daysSinceLastTraffic);
                    
                    allAttractionMapper.deleteById(attraction.getId());
                    deletedCount++;
                }
            }

            log.info("========== 景区回收检测任务完成 ==========");
            log.info("共删除 {} 个废弃景区", deletedCount);

        } catch (Exception e) {
            log.error("景区回收检测任务执行失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 手动触发检测（用于测试）
     * 可以通过接口调用此方法进行手动检测
     */
    @Transactional
    public int manualDetectAndDelete() {
        log.info("手动触发景区回收检测");
        detectAndDeleteAbandonedAttractions();
        
        // 返回删除数量（可以从日志中获取，这里简化处理）
        return 0;
    }

    /**
     * 更新景区的最后人流量时间
     * 每次成功获取人流量数据时调用此方法
     */
    public void updateLastTrafficTime(Long attractionId) {
        AllAttraction attraction = allAttractionMapper.selectById(attractionId);
        if (attraction != null) {
            attraction.setLastTrafficTime(LocalDateTime.now());
            allAttractionMapper.updateById(attraction);
            log.debug("更新景区 [{}] 的最后人流量时间", attraction.getName());
        }
    }

    /**
     * 批量更新景区的最后人流量时间
     */
    public void batchUpdateLastTrafficTime(List<Long> attractionIds) {
        LocalDateTime now = LocalDateTime.now();
        for (Long id : attractionIds) {
            AllAttraction attraction = allAttractionMapper.selectById(id);
            if (attraction != null) {
                attraction.setLastTrafficTime(now);
                allAttractionMapper.updateById(attraction);
            }
        }
        log.debug("批量更新 {} 个景区的最后人流量时间", attractionIds.size());
    }
}