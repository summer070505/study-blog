package com.xuyiming.study_blog.mapper;

import com.xuyiming.study_blog.entity.Follow;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface FollowMapper {
    // 插入关注记录
    int insert(Follow follow);
    // 取消关注
    int delete(@Param("followerId") Long followerId, @Param("followeeId") Long followeeId);
    // 查询是否已关注
    int exists(@Param("followerId") Long followerId, @Param("followeeId") Long followeeId);
    // 查询某用户的关注数量
    int countFollowees(@Param("userId") Long userId);
    // 查询某用户的粉丝数量
    int countFollowers(@Param("userId") Long userId);
    // 查询某用户的关注列表（用户ID列表）
    List<Long> findFolloweeIds(@Param("userId") Long userId);
    // 查询某用户的粉丝列表（用户ID列表）
    List<Long> findFollowerIds(@Param("userId") Long userId);

    @Delete("DELETE FROM follows WHERE follower_id = #{userId} OR followee_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}