package com.xian.travel.service.cache;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xian.travel.dto.AttractionResponse;
import com.xian.travel.service.AttractionService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

/**
 * Redis 缓存骨架：连接与密码在 {@code spring.data.redis.*} 中配置（见 README）。
 */
@Service
public class AttractionCacheService {

    private final ObjectProvider<StringRedisTemplate> redisTemplate;
    private final ObjectMapper objectMapper;
    private final AttractionService attractionService;
    private final Duration ttl;

    public AttractionCacheService(
            ObjectProvider<StringRedisTemplate> redisTemplate,
            ObjectMapper objectMapper,
            AttractionService attractionService,
            @Value("${app.cache.attraction-rank-ttl-seconds:300}") long ttlSeconds) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.attractionService = attractionService;
        this.ttl = Duration.ofSeconds(ttlSeconds);
    }

    public List<AttractionResponse> listRankedCached() {
        StringRedisTemplate redis = redisTemplate.getIfAvailable();
        if (redis == null) {
            return attractionService.listRanked();
        }
        try {
            String json = redis.opsForValue().get(RedisKeys.ATTRACTION_RANK);
            if (json != null) {
                return objectMapper.readValue(json, new TypeReference<List<AttractionResponse>>() {
                });
            }
            List<AttractionResponse> fresh = attractionService.listRanked();
            redis.opsForValue().set(RedisKeys.ATTRACTION_RANK, objectMapper.writeValueAsString(fresh), ttl);
            return fresh;
        } catch (Exception e) {
            return attractionService.listRanked();
        }
    }
}
