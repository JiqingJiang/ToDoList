package org.example.todolist.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 待办事项DTO
 */
@Data
public class TodoDTO {
    /**
     * 待办事项ID（更新时需要）
     */
    private Long id;

    /**
     * 待办事项标题
     */
    @NotBlank(message = "标题不能为空")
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dueDate;
}