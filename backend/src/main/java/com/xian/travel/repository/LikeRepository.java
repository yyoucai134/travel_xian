package com.xian.travel.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xian.travel.domain.Like;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LikeRepository extends BaseMapper<Like> {

    @Select("SELECT * FROM likes WHERE post_id = #{postId} AND username = #{username}")
    Like findByPostIdAndUsername(Long postId, String username);
    
    @Delete("DELETE FROM likes WHERE post_id = #{postId}")
    void deleteByPostId(Long postId);
}