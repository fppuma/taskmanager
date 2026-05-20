package com.example.taskmanager.exception;

import com.example.taskmanager.model.TaskStatus;

public class TaskStatusTransitionException extends RuntimeException {

    public TaskStatusTransitionException(Long id, TaskStatus currentStatus) {
        super(String.format(
                "Task %d cannot change status because it is already %s. Please create a new task instead.",
                id, currentStatus
        ));
    }
}
