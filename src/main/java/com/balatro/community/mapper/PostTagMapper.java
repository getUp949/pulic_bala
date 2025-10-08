package com.balatro.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.balatro.community.entity.PostTag;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 帖子标签数据访问层
 */
@Mapper
public interface PostTagMapper extends BaseMapper<PostTag> {
    
    /**
     * 根据帖子ID查找标签
     */
    @Select("SELECT * FROM post_tags WHERE post_id = #{postId} ORDER BY created_at ASC")
    List<PostTag> findByPostId(@Param("postId") Long postId);
    
    /**
     * 根据帖子ID和标签名查找标签
     */
    @Select("SELECT * FROM post_tags WHERE post_id = #{postId} AND tag_name = #{tagName}")
    PostTag findByPostIdAndTagName(@Param("postId") Long postId, @Param("tagName") String tagName);
    
    /**
     * 根据标签名查找帖子ID列表
     */
    @Select("SELECT post_id FROM post_tags WHERE tag_name = #{tagName} ORDER BY created_at DESC")
    List<Long> findPostIdsByTagName(@Param("tagName") String tagName);
    
    /**
     * 获取热门标签（按使用次数排序）
     */
    @Select("SELECT tag_name as tagName, COUNT(*) as count FROM post_tags GROUP BY tag_name ORDER BY count DESC LIMIT #{limit}")
    List<Map<String, Object>> findPopularTags(@Param("limit") int limit);
    
    /**
     * 获取所有标签名称
     */
    @Select("SELECT DISTINCT tag_name FROM post_tags ORDER BY tag_name ASC")
    List<String> findAllTagNames();
    
    /**
     * 根据帖子ID删除标签
     */
    @Delete("DELETE FROM post_tags WHERE post_id = #{postId}")
    void deleteByPostId(@Param("postId") Long postId);
    
    /**
     * 根据帖子ID和标签名删除标签
     */
    @Delete("DELETE FROM post_tags WHERE post_id = #{postId} AND tag_name = #{tagName}")
    void deleteByPostIdAndTagName(@Param("postId") Long postId, @Param("tagName") String tagName);
    
    /**
     * 统计标签使用次数
     */
    @Select("SELECT COUNT(*) FROM post_tags WHERE tag_name = #{tagName}")
    long countPostsByTagName(@Param("tagName") String tagName);
    
    /**
     * 搜索标签名称
     */
    @Select("SELECT DISTINCT tag_name FROM post_tags WHERE tag_name LIKE CONCAT('%', #{keyword}, '%') ORDER BY tag_name ASC")
    List<String> searchTagNames(@Param("keyword") String keyword);
    
    /**
     * 根据多个标签名查找帖子ID（交集）
     */
    @Select("<script>" +
            "SELECT post_id FROM post_tags WHERE tag_name IN " +
            "<foreach collection='tagNames' item='tagName' open='(' separator=',' close=')'>" +
            "#{tagName}" +
            "</foreach>" +
            " GROUP BY post_id HAVING COUNT(DISTINCT tag_name) = #{tagCount}" +
            "</script>")
    List<Long> findPostIdsByTagNames(@Param("tagNames") List<String> tagNames, @Param("tagCount") int tagCount);
    
    /**
     * 根据多个标签名查找帖子ID（并集）
     */
    @Select("<script>" +
            "SELECT DISTINCT post_id FROM post_tags WHERE tag_name IN " +
            "<foreach collection='tagNames' item='tagName' open='(' separator=',' close=')'>" +
            "#{tagName}" +
            "</foreach>" +
            " ORDER BY post_id DESC" +
            "</script>")
    List<Long> findPostIdsByAnyTagNames(@Param("tagNames") List<String> tagNames);
}
