package com.xian.travel.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xian.travel.domain.Comment;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentRepository extends BaseMapper<Comment> {

    @Select("SELECT * FROM comments WHERE post_id = #{postId} ORDER BY created_at DESC")
    List<Comment> findByPostId(Long postId);
    
    @Delete("DELETE FROM comments WHERE post_id = #{postId}")
    void deleteByPostId(Long postId);
}