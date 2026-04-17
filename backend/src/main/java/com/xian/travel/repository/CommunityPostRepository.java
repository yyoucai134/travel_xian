package com.xian.travel.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xian.travel.domain.CommunityPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommunityPostRepository extends BaseMapper<CommunityPost> {

    @Select("SELECT * FROM community_posts ORDER BY created_at DESC")
    List<CommunityPost> findAllOrderByCreatedAtDesc();

    @Select("SELECT * FROM community_posts WHERE id = #{id}")
    CommunityPost findById(Long id);
}