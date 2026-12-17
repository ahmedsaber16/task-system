package com.system.task_management.service;

import com.system.task_management.client.UserClient;
import com.system.task_management.client.UserInfo;
import com.system.task_management.dto.TaskReq;
import com.system.task_management.dto.TaskRes;
import com.system.task_management.exception.ServiceUnavailableException;
import com.system.task_management.exception.TaskNotFoundException;
import com.system.task_management.exception.UserNotFoundException;
import com.system.task_management.model.Task;
import com.system.task_management.model.TaskStatus;
import com.system.task_management.repository.TaskRepo;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {
    private TaskRepo taskRepo;
    private UserClient userClient;

    public TaskService (TaskRepo taskRepo , UserClient userClient){
        this.taskRepo = taskRepo;
        this.userClient = userClient;
    }

    public List<TaskRes> getAllTasks(){
        List<Task> taskList = taskRepo.findAll();
        return taskList.stream().map(this::convertToResponse).toList();
    }

    public TaskRes createTask(TaskReq req){
        Task task = convertToEntity(req);
        Task savedTask = taskRepo.save(task);
        return convertToResponse(savedTask);
    }

    public TaskRes getTaskById(Long id){
        Task task= taskRepo.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("task not found with id" + id));
        return convertToResponse(task);
    }


    public TaskRes updateTask(TaskReq updatedTask , Long id){
       Task existingTask = taskRepo.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("task not found"));
        existingTask.setDescription(updatedTask.getDescription());
        existingTask.setStatus(updatedTask.getStatus());
        existingTask.setTitle(updatedTask.getTitle());
        existingTask.setDueDate(updatedTask.getDueDate());
        Task savedTask = taskRepo.save(existingTask);
        return convertToResponse(savedTask);
    }

    public String deleteTask(Long id){
        Task taskFound = taskRepo.findById(id)
                .orElseThrow(() ->new TaskNotFoundException("task not found"));

        taskRepo.delete(taskFound);
        return "task deleted successfully";
    }

    public List<TaskRes> getTasksByStatus(TaskStatus status){
        List<Task> taskList = taskRepo.findByStatus(status);
        return taskList.stream().map(this::convertToResponse).toList();
    }

    public TaskRes assignTaskToUser(Long taskId , Long userId){
        Task task = taskRepo.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("taskNotFound"));

        UserInfo userInfo = userClient.getUserById(userId);
        if(userInfo == null){
            throw new UserNotFoundException("user not found");
        }
        task.setAssignedUserId(userId);
        Task savedTask = taskRepo.save(task);
        return convertToResponse(savedTask);
    }

    public List<TaskRes> getTasksByUser(Long userId){
        UserInfo userInfo = userClient.getUserById(userId);
        if (userInfo == null)
            throw new UserNotFoundException("user not found");
        List<Task> tasks = taskRepo.findByAssignedUserId(userId);
        return tasks.stream().map(this::convertToResponse).toList();

    }



    public Task convertToEntity(TaskReq req){
        Task task = new Task();
        task.setTitle(req.getTitle());
        task.setStatus(req.getStatus());
        task.setDescription(req.getDescription());
        task.setCreatedAt(LocalDateTime.now());
        task.setDueDate(req.getDueDate());
        return task;
    }

    public TaskRes convertToResponse(Task task){
        String assignedUserName = "unassigned";
        if (task.getAssignedUserId() != null){
            try {
                UserInfo userInfo = userClient.getUserById(task.getAssignedUserId());
                if (userInfo != null && userInfo.getUserName() != null) {
                    assignedUserName = userInfo.getUserName();
                }
            } catch (ServiceUnavailableException e) {
                assignedUserName = "unavailable";
            } catch (UserNotFoundException e) {
                assignedUserName = "unknown user";
            }


        }

        return new TaskRes(task.getId() , task.getTitle() ,task.getDescription() ,task.getStatus() , task.getCreatedAt() , task.getDueDate() , assignedUserName , task.getAssignedUserId());
    }




}
