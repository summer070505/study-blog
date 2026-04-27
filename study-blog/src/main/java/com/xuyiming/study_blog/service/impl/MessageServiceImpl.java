package com.xuyiming.study_blog.service.impl;

import com.xuyiming.study_blog.entity.Message;
import com.xuyiming.study_blog.mapper.MessageMapper;
import com.xuyiming.study_blog.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;

    @Override
    public void sendMessage(Long fromUserId, Long toUserId, String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new RuntimeException("消息内容不能为空");
        }
        Message message = new Message();
        message.setFromUserId(fromUserId);
        message.setToUserId(toUserId);
        message.setContent(content.trim());
        message.setIsRead(false);
        messageMapper.insert(message);
    }

    @Override
    public List<Message> getConversation(Long userId1, Long userId2, int page, int size) {
        int offset = (page - 1) * size;
        return messageMapper.getConversation(userId1, userId2, offset, size);
    }

    @Override
    public void markAsRead(Long messageId) {
        messageMapper.markAsRead(messageId);
    }

    @Override
    public void markAllAsRead(Long fromUserId, Long toUserId) {
        messageMapper.markAllAsRead(fromUserId, toUserId);
    }

    @Override
    public int getUnreadCount(Long userId) {
        return messageMapper.countUnread(userId);
    }

    @Override
    public List<Message> getRecentConversations(Long userId) {
        return messageMapper.getRecentConversations(userId);
    }

    @Override
    public void deleteByUserId(Long userId) {
        messageMapper.deleteByUserId(userId);
    }

}