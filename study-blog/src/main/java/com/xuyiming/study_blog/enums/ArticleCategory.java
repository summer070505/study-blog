package com.xuyiming.study_blog.enums;

public enum ArticleCategory {
    COURSE_PROJECT("课程项目"),
    RESEARCH_PAPER("科研论文"),
    COMPETITION_AWARD("竞赛获奖"),
    INTERNSHIP_EXPERIENCE("实习经历"),
    SKILL_CERTIFICATE("技能证书");

    private final String description;

    ArticleCategory(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}