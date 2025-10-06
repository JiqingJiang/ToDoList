package org.example.todolist.service;

import org.example.todolist.common.BusinessException;
import org.example.todolist.dto.TodoDTO;
import org.example.todolist.entity.Todo;
import org.example.todolist.mapper.TodoMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 待办事项业务逻辑层
 */
@Service
public class TodoService {

    @Autowired
    private TodoMapper todoMapper;

    /**
     * 获取用户所有待办事项
     * @param userId 用户ID
     * @return 待办事项列表
     */
    public List<Todo> getAllTodos(Long userId) {
        return todoMapper.findByUserId(userId);
    }

    /**
     * 根据状态获取待办事项
     * @param userId 用户ID
     * @param status 状态
     * @return 待办事项列表
     */
    public List<Todo> getTodosByStatus(Long userId, Integer status) {
        return todoMapper.findByUserIdAndStatus(userId, status);
    }

    /**
     * 根据ID获取待办事项
     * @param id 待办事项ID
     * @param userId 用户ID
     * @return 待办事项对象
     */
    public Todo getTodoById(Long id, Long userId) {
        Todo todo = todoMapper.findById(id);
        if (todo == null) {
            throw new BusinessException("待办事项不存在");
        }
        // 验证权限
        if (!todo.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权访问此待办事项");
        }
        return todo;
    }

    /**
     * 创建待办事项
     * @param todoDTO 待办事项DTO
     * @param userId 用户ID
     * @return 创建的待办事项
     */
    public Todo createTodo(TodoDTO todoDTO, Long userId) {
        Todo todo = new Todo();
        BeanUtils.copyProperties(todoDTO, todo);
        todo.setUserId(userId);

        // 设置默认值
        if (todo.getStatus() == null) {
            todo.setStatus(0);
        }
        if (todo.getPriority() == null) {
            todo.setPriority(0);
        }

        todoMapper.insert(todo);
        return todo;
    }

    /**
     * 更新待办事项
     * @param todoDTO 待办事项DTO
     * @param userId 用户ID
     */
    public void updateTodo(TodoDTO todoDTO, Long userId) {
        // 验证待办事项是否存在及权限
        getTodoById(todoDTO.getId(), userId);

        Todo todo = new Todo();
        BeanUtils.copyProperties(todoDTO, todo);
        todo.setUserId(userId);

        int rows = todoMapper.update(todo);
        if (rows == 0) {
            throw new BusinessException("更新失败");
        }
    }

    /**
     * 删除待办事项
     * @param id 待办事项ID
     * @param userId 用户ID
     */
    public void deleteTodo(Long id, Long userId) {
        int rows = todoMapper.delete(id, userId);
        if (rows == 0) {
            throw new BusinessException("删除失败或无权删除");
        }
    }

    /**
     * 更新待办事项状态
     * @param id 待办事项ID
     * @param userId 用户ID
     * @param status 新状态
     */
    public void updateStatus(Long id, Long userId, Integer status) {
        int rows = todoMapper.updateStatus(id, userId, status);
        if (rows == 0) {
            throw new BusinessException("更新状态失败或无权操作");
        }
    }
}
