package com.xian.travel.domain;

import com.baomidou.mybatisplus.annotation.IEnum;

/**
 * 与表字段 {@code crowd_level}（字符串）对应，通过 MyBatis-Plus {@link IEnum} 读写数据库。
 */
public enum CrowdLevel implements IEnum<String> {
    LOW("LOW"),
    MEDIUM("MEDIUM"),
    HIGH("HIGH"),
    UNKNOWN("UNKNOWN");

    private final String value;

    CrowdLevel(String value) {
        this.value = value;
    }

    @Override
    public String getValue() {
        return value;
    }
}
