package com.xuyiming.study_blog.service;

import com.xuyiming.study_blog.entity.Message;
import java.util.List;

public interface MessageService {
    void sendMessage(Long fromUserId, Long toUserId, String content);
    List<Message> getConversation(Long userId1, Long userId2, int page, int size);
    void markAsRead(Long messageId);
    void markAllAsRead(Long fromUserId, Long toUserId);
    int getUnreadCount(Long userId);
    List<Message> getRecentConversations(Long userId);
    void deleteByUserId(Long userId);
}