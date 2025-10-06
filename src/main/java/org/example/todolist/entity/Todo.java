package org.example.todolist.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 待办事项实体类
 */
@Data
public class Todo {
    /**
     * 待办事项ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 待办事项标题
     */
    private String title;

    /**
     * 详细描述
     */
    private String description;

    /**
     * 状态：0-未完成，1-已完成
     */
    private Integer status;

    /**
     * 优先级：0-普通，1-重要，2-紧急
     */
    private Integer priority;

    /**
     * 截止日期
     */
    private LocalDateTime dueDate;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}