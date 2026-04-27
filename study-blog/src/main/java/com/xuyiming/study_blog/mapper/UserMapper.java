package com.xuyiming.study_blog.mapper;

import com.xuyiming.study_blog.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

// 加上 @Mapper 注解，告诉 Spring 这是一个 MyBatis 的接口
@Mapper
public interface UserMapper {

    // 定义一个方法，用来根据用户名查用户
    User findByUsername(String username);
    // 2. 查询所有用户（解决 findAll 报错）
    List<User> findAll();

    // 3. 保存用户（解决 save 报错，MyBatis 通常叫 insert）
    void insert(User user);

    // 添加这两个方法
    User selectById(Long id);
    int updateById(User user);
    void deleteById(Long id);
    List<User> selectByIds(@Param("ids") List<Long> ids);
}