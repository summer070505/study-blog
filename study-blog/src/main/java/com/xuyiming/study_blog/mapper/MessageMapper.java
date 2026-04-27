package com.xuyiming.study_blog.mapper;

import com.xuyiming.study_blog.entity.Message;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface MessageMapper {
    int insert(Message message);
    List<Message> getConversation(@Param("userId1") Long userId1, @Param("userId2") Long userId2,
                                  @Param("offset") int offset, @Param("limit") int limit);
    int markAsRead(@Param("messageId") Long messageId);
    int markAllAsRead(@Param("fromUserId") Long fromUserId, @Param("toUserId") Long toUserId);
    int countUnread(@Param("userId") Long userId);
    List<Message> getRecentConversations(@Param("userId") Long userId);

    @Delete("DELETE FROM messages WHERE from_user_id = #{userId} OR to_user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}