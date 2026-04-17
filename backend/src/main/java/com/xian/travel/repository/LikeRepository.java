package com.xian.travel.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xian.travel.domain.Like;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LikeRepository extends BaseMapper<Like> {

    @Select("SELECT * FROM likes WHERE post_id = #{postId} AND username = #{username}")
    Like findByPostIdAndUsername(Long postId, String username);

    @Select("SELECT * FROM likes WHERE username = #{username}")
    List<Like> findByUsername(String username);
}