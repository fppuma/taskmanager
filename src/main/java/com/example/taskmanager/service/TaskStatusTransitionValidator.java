package com.example.taskmanager.service;

import com.example.taskmanager.exception.TaskStatusTransitionException;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.TaskStatus;
import org.springframework.stereotype.Component;

@Component
public class TaskStatusTransitionValidator {

    public void validate(Task task, TaskStatus newStatus) {
        if (task.getStatus() == TaskStatus.DONE) {
            throw new TaskStatusTransitionException(task.getId(), task.getStatus());
        }
    }
}
