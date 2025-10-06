package org.example.todolist.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.example.todolist.common.Result;
import org.example.todolist.dto.TodoDTO;
import org.example.todolist.entity.Todo;
import org.example.todolist.service.TodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 待办事项控制器
 */
@RestController
@RequestMapping("/todo")
public class TodoController {

    @Autowired
    private TodoService todoService;

    /**
     * 获取所有待办事项
     */
    @GetMapping("/list")
    public Result<List<Todo>> getAllTodos(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Todo> todos = todoService.getAllTodos(userId);
        return Result.success(todos);
    }

    /**
     * 根据状态获取待办事项
     */
    @GetMapping("/list/{status}")
    public Result<List<Todo>> getTodosByStatus(
            HttpServletRequest request,
            @PathVariable Integer status) {
        Long userId = (Long) request.getAttribute("userId");
        List<Todo> todos = todoService.getTodosByStatus(userId, status);
        return Result.success(todos);
    }

    /**
     * 根据ID获取待办事项
     */
    @GetMapping("/{id}")
    public Result<Todo> getTodoById(
            HttpServletRequest request,
            @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        Todo todo = todoService.getTodoById(id, userId);
        return Result.success(todo);
    }

    /**
     * 创建待办事项
     */
    @PostMapping
    public Result<Todo> createTodo(
            HttpServletRequest request,
            @Valid @RequestBody TodoDTO todoDTO) {
        Long userId = (Long) request.getAttribute("userId");
        Todo todo = todoService.createTodo(todoDTO, userId);
        return Result.success(todo);
    }

    /**
     * 更新待办事项
     */
    @PutMapping
    public Result<Void> updateTodo(
            HttpServletRequest request,
            @Valid @RequestBody TodoDTO todoDTO) {
        Long userId = (Long) request.getAttribute("userId");
        todoService.updateTodo(todoDTO, userId);
        return Result.success();
    }

    /**
     * 删除待办事项
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteTodo(
            HttpServletRequest request,
            @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        todoService.deleteTodo(id, userId);
        return Result.success();
    }

    /**
     * 更新待办事项状态
     */
    @PutMapping("/{id}/status/{status}")
    public Result<Void> updateStatus(
            HttpServletRequest request,
            @PathVariable Long id,
            @PathVariable Integer status) {
        Long userId = (Long) request.getAttribute("userId");
        todoService.updateStatus(id, userId, status);
        return Result.success();
    }
}
