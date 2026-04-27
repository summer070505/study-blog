package com.xuyiming.study_blog.controller;

import com.xuyiming.study_blog.common.JwtUtil;
import com.xuyiming.study_blog.common.Result;
import com.xuyiming.study_blog.entity.Message;
import com.xuyiming.study_blog.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    // 发送私信
    @PostMapping("/send/{toUserId}")
    public Result<String> sendMessage(@PathVariable Long toUserId,
                                      @RequestBody Map<String, String> body,
                                      @RequestHeader("Authorization") String token) {
        if (token.startsWith("Bearer ")) token = token.substring(7);
        Long fromUserId = JwtUtil.getUserIdFromToken(token);
        if (fromUserId == null) return Result.error("请先登录");
        String content = body.get("content");
        try {
            messageService.sendMessage(fromUserId, toUserId, content);
            return Result.success("发送成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    // 获取与某用户的聊天记录
    @GetMapping("/conversation/{userId}")
    public Result<List<Message>> getConversation(@PathVariable Long userId,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "20") int size,
                                                 @RequestHeader("Authorization") String token) {
        if (token.startsWith("Bearer ")) token = token.substring(7);
        Long currentUserId = JwtUtil.getUserIdFromToken(token);
        if (currentUserId == null) return Result.error("请先登录");
        List<Message> messages = messageService.getConversation(currentUserId, userId, page, size);
        return Result.success(messages);
    }

    // 标记所有消息为已读
    @PutMapping("/read/{userId}")
    public Result<String> markAllAsRead(@PathVariable Long userId,
                                        @RequestHeader("Authorization") String token) {
        if (token.startsWith("Bearer ")) token = token.substring(7);
        Long currentUserId = JwtUtil.getUserIdFromToken(token);
        if (currentUserId == null) return Result.error("请先登录");
        messageService.markAllAsRead(userId, currentUserId);
        return Result.success("已读");
    }

    // 获取未读消息总数
    @GetMapping("/unread/count")
    public Result<Integer> getUnreadCount(@RequestHeader("Authorization") String token) {
        if (token.startsWith("Bearer ")) token = token.substring(7);
        Long userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) return Result.error("请先登录");
        int count = messageService.getUnreadCount(userId);
        return Result.success(count);
    }

    // 获取最近会话列表（用于消息首页）
    @GetMapping("/conversations")
    public Result<List<Message>> getRecentConversations(@RequestHeader("Authorization") String token) {
        if (token.startsWith("Bearer ")) token = token.substring(7);
        Long userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) return Result.error("请先登录");
        List<Message> conversations = messageService.getRecentConversations(userId);
        return Result.success(conversations);
    }
}