package com.xian.travel.service.cache;

public final class RedisKeys {

    private RedisKeys() {
    }

    /** 热门景点列表缓存（示例，可按需调整 TTL 与 key 规则） */
    public static final String ATTRACTION_RANK = "travel:xian:attraction:rank";
}
