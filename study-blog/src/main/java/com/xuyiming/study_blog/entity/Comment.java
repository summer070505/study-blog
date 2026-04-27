package com.xuyiming.study_blog.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Comment {
    private Long id;
    private Long articleId;
    private Long userId;
    private String content;
    private Long parentId;   // 父评论ID，可为空，后续扩展
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    // 以下字段用于前端展示（非数据库字段）
    private String username;      // 评论者用户名
    private String userAvatar;    // 评论者头像
}