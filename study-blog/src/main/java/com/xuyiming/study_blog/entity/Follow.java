package com.xuyiming.study_blog.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Follow {
    private Long id;
    private Long followerId;   // 关注者
    private Long followeeId;   // 被关注者
    private LocalDateTime createTime;
}