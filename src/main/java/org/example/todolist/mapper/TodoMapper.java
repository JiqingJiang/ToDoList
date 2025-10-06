package org.example.todolist.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.todolist.entity.Todo;
import java.util.List;

/**
 * 待办事项数据访问层
 */
@Mapper
public interface TodoMapper {
    /**
     * 根据用户ID查询所有待办事项
     * @param userId 用户ID
     * @return 待办事项列表
     */
    List<Todo> findByUserId(@Param("userId") Long userId);

    /**
     * 根据用户ID和状态查询待办事项
     * @param userId 用户ID
     * @param status 状态
     * @return 待办事项列表
     */
    List<Todo> findByUserIdAndStatus(@Param("userId") Long userId, @Param("status") Integer status);

    /**
     * 根据ID查询待办事项
     * @param id 待办事项ID
     * @return 待办事项对象
     */
    Todo findById(@Param("id") Long id);

    /**
     * 插入待办事项
     * @param todo 待办事项对象
     * @return 影响行数
     */
    int insert(Todo todo);

    /**
     * 更新待办事项
     * @param todo 待办事项对象
     * @return 影响行数
     */
    int update(Todo todo);

    /**
     * 删除待办事项
     * @param id 待办事项ID
     * @param userId 用户ID（用于权限验证）
     * @return 影响行数
     */
    int delete(@Param("id") Long id, @Param("userId") Long userId);

    /**
     * 更新待办事项状态
     * @param id 待办事项ID
     * @param userId 用户ID（用于权限验证）
     * @param status 新状态
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("userId") Long userId, @Param("status") Integer status);
}