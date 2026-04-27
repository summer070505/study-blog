package com.xuyiming.study_blog.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xuyiming.study_blog.enums.ArticleCategory;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Article {

    private Long id;
    private String title;
    private String content;
    private String summary;

    // --- 关键修改 1：对应数据库里的 user_id 列 ---
    private Long userId;

    // --- 关键修改 2：这是一个“虚拟字段” ---
    // 数据库 articles 表里没有 author_name 这一列
    // 它是专门用来接收 SQL 查询结果中 "author_name" 这个别名的值的
    private String authorName;

    // 分类
    @Enumerated(EnumType.STRING)
    private ArticleCategory category;

    // 标签
    private String tags;

    // 封面图
    private String coverImage;

    // 附件
    private String attachment;

    private String authorAvatar;// 作者头像URL

    private Integer views; // 浏览量
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    private String visibility; // 默认值在数据库为 PUBLIC
}