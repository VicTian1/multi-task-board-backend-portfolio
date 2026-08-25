package com.yutian.multi_task_board_backend.service;

import com.yutian.multi_task_board_backend.dto.TaskCreateRequest;
import com.yutian.multi_task_board_backend.dto.TaskUpdateRequest;
import com.yutian.multi_task_board_backend.dto.UpdateMoveRequest;
import com.yutian.multi_task_board_backend.entity.Task;
import com.yutian.multi_task_board_backend.entity.TaskStatus;

import java.util.List;

public interface TaskService {
    List<Task> getAllTasks(int userId);
    Task getTaskById(int taskId,int userId);
    Task createTask(TaskCreateRequest request,int userId);
    Task updateTask(int taskId, int userId,TaskUpdateRequest request);
    Task updateTaskStatus(int taskId, int userId,TaskStatus status);
    void deleteTaskById(int taskId,int userId);
    Task updateTaskStatusAndIndex(int taskId, int userId, UpdateMoveRequest request);


}
