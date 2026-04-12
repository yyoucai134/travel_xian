package com.xian.travel.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xian.travel.domain.Attraction;
import com.xian.travel.dto.AttractionResponse;
import com.xian.travel.exception.BusinessException;
import com.xian.travel.mapper.AttractionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AttractionService {

    private final AttractionMapper attractionMapper;

    public AttractionService(AttractionMapper attractionMapper) {
        this.attractionMapper = attractionMapper;
    }

    @Transactional(readOnly = true)
    public List<AttractionResponse> listRanked() {
        return attractionMapper.selectList(
                        Wrappers.<Attraction>lambdaQuery()
                                .orderByDesc(Attraction::getSortWeight)
                                .orderByAsc(Attraction::getId))
                .stream()
                .map(AttractionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public AttractionResponse getById(Long id) {
        Attraction a = attractionMapper.selectById(id);
        if (a == null) {
            throw new BusinessException(404, "景点不存在");
        }
        return AttractionResponse.from(a);
    }
}
