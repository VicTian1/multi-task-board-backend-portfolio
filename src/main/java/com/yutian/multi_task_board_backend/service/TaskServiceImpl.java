package com.yutian.multi_task_board_backend.service;


import com.yutian.multi_task_board_backend.dao.TaskRepository;
import com.yutian.multi_task_board_backend.dto.TaskCreateRequest;
import com.yutian.multi_task_board_backend.dto.TaskUpdateRequest;
import com.yutian.multi_task_board_backend.dto.UpdateMoveRequest;
import com.yutian.multi_task_board_backend.entity.Task;
import com.yutian.multi_task_board_backend.entity.TaskStatus;
import com.yutian.multi_task_board_backend.exception.TaskNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TaskServiceImpl implements TaskService{

    private final TaskRepository taskRepository;
    private final LabelService labelService;

    public TaskServiceImpl(TaskRepository taskRepository,LabelService labelService){
        this.taskRepository=taskRepository;
        this.labelService=labelService;

    }


    @Override
    public List<Task> getAllTasks(int userId) {
        return taskRepository.findByUserIdOrderByStatusAscIndexAsc(userId);
    }

    @Override
    public Task getTaskById(int taskId,int userId) {
        Optional<Task> result = taskRepository.findByIdAndUserId(taskId,userId);
        return result.orElseThrow(()-> new TaskNotFoundException("Task id not found-"+taskId));

    }



    private void validateLabel(Task task) {
        if (task.getLabel() != null && !labelService.existsByType(task.getLabel())) {
            throw new IllegalArgumentException(
                    "Label Type " + task.getLabel() + " does not exist"
            );
        }
    }

    private String trimToNull(String str){
        if(str==null || str.trim().isEmpty()){
            return null;
        }
        return str.trim();
    }

    private void normalizeTaskFields(Task task) {
        if(task.getTitle()!=null){
            task.setTitle(task.getTitle().trim());
        }

        task.setDescription(trimToNull(task.getDescription()));
        task.setLabel(trimToNull(task.getLabel()));
        if(task.getLabel()!=null){
            task.setLabel(task.getLabel().toLowerCase());
        }
    }

    private int getMaxIndex(int userId, TaskStatus status){
        return taskRepository.findFirstByUserIdAndStatusOrderByIndexDesc(userId,status)
                .map(Task::getIndex)
                .orElse(-1);
    }

    @Override
    public Task createTask(TaskCreateRequest request,int userId) {
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setLabel(request.getLabel());
        task.setStatus(request.getStatus());
        task.setDueDate(request.getDueDate());
        normalizeTaskFields(task);
        validateLabel(task);
        task.setUserId(userId);
        task.setId(0);
        task.setIndex(getMaxIndex(userId,task.getStatus())+1);
        return taskRepository.save(task);
    }

    @Override
    public Task updateTask(int taskId,int userId,TaskUpdateRequest request) {
        Task tempTask=getTaskById(taskId,userId);

        if(request.getDueDate()!=null && !request.getDueDate().equals(tempTask.getDueDate())) {
            if(request.getDueDate().isBefore(LocalDate.now())){
                throw new IllegalArgumentException("Due date must be today or in the future");
            }
        }

        Task theTask=new Task();
        theTask.setTitle(request.getTitle());
        theTask.setDescription(request.getDescription());
        theTask.setLabel(request.getLabel());
        theTask.setDueDate(request.getDueDate());
        theTask.setStatus(request.getStatus());
        normalizeTaskFields(theTask);
        validateLabel(theTask);
        theTask.setUserId(userId);
        theTask.setId(taskId);
        theTask.setIndex(tempTask.getIndex());
        return taskRepository.save(theTask);
    }

    @Override
    @Transactional
    public Task updateTaskStatus(int taskId, int userId,TaskStatus status) {
        UpdateMoveRequest moveRequest=new UpdateMoveRequest();
        moveRequest.setIndex(getMaxIndex(userId,status)+1);
        moveRequest.setStatus(status);
        return updateTaskStatusAndIndex(taskId,userId,moveRequest);

    }


    private void reindexColumn(List<Task> tasks){

        for(int i=0;i< tasks.size();i++){
            tasks.get(i).setIndex(i);
        }
        taskRepository.saveAll(tasks);
    }

    @Override
    @Transactional
    public void deleteTaskById(int taskId,int userId) {
        Task task=getTaskById(taskId,userId);
        List<Task> tasks=taskRepository.findByUserIdAndStatusOrderByIndexAsc(userId,task.getStatus());
        tasks.removeIf(t->t.getId()==taskId);
        taskRepository.delete(task);
        reindexColumn(tasks);

    }

    @Override
    @Transactional
    public Task updateTaskStatusAndIndex(int taskId, int userId, UpdateMoveRequest request) {
        Task task=getTaskById(taskId,userId);
        TaskStatus oldStatus=task.getStatus();
        TaskStatus newStatus=(request.getStatus()==null)? oldStatus:request.getStatus();
        int newIndex=request.getIndex();
        List<Task> oldList=taskRepository.findByUserIdAndStatusOrderByIndexAsc(userId,oldStatus);
        oldList.removeIf(t->t.getId()==taskId);

        if(newStatus.equals(oldStatus)){
            if(newIndex<0) newIndex=0;
            if(newIndex>oldList.size()) newIndex=oldList.size();
            oldList.add(newIndex,task);
            reindexColumn(oldList);
            return task;
        }else{
            List<Task> targetList=taskRepository.findByUserIdAndStatusOrderByIndexAsc(userId,newStatus);
            if(newIndex<0) newIndex=0;
            if(newIndex>targetList.size()) newIndex=targetList.size();
            task.setStatus(newStatus);
            targetList.add(newIndex,task);
            reindexColumn(oldList);
            reindexColumn(targetList);
            return task;
        }

    }
}
