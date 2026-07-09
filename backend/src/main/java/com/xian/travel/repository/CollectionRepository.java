package com.xian.travel.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xian.travel.domain.Collection;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CollectionRepository extends BaseMapper<Collection> {

    @Select("SELECT * FROM collections WHERE post_id = #{postId} AND username = #{username}")
    Collection findByPostIdAndUsername(Long postId, String username);

    @Select("SELECT * FROM collections WHERE username = #{username}")
    List<Collection> findByUsername(String username);
    
    @Delete("DELETE FROM collections WHERE post_id = #{postId}")
    void deleteByPostId(Long postId);
}