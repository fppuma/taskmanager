package com.example.taskmanager.service;

import com.example.taskmanager.dto.TaskDto;
import com.example.taskmanager.dto.TaskResponse;
import com.example.taskmanager.dto.TaskStatusUpdateDto;
import com.example.taskmanager.exception.TaskNotFoundException;
import com.example.taskmanager.exception.TaskStatusTransitionException;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.TaskStatus;
import com.example.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskStatusTransitionValidator statusTransitionValidator;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Task task;

    @BeforeEach
    void setUp() {
        task = Task.builder()
                .id(1L)
                .title("Test task")
                .description("Test description")
                .status(TaskStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Nested
    class GetAllTasks {

        @Test
        void returnsMappedResponses() {
            when(taskRepository.findAll()).thenReturn(List.of(task));

            List<TaskResponse> result = taskService.getAllTasks();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getId()).isEqualTo(1L);
            assertThat(result.get(0).getTitle()).isEqualTo("Test task");
        }

        @Test
        void returnsEmptyListWhenNoTasks() {
            when(taskRepository.findAll()).thenReturn(List.of());

            List<TaskResponse> result = taskService.getAllTasks();

            assertThat(result).isEmpty();
        }
    }

    @Nested
    class GetTaskById {

        @Test
        void returnsTask_whenExists() {
            when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

            TaskResponse result = taskService.getTaskById(1L);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getTitle()).isEqualTo("Test task");
            assertThat(result.getStatus()).isEqualTo(TaskStatus.PENDING);
        }

        @Test
        void throwsTaskNotFoundException_whenNotExists() {
            when(taskRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> taskService.getTaskById(99L))
                    .isInstanceOf(TaskNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    class CreateTask {

        @Test
        void savesAndReturnsResponse() {
            TaskDto dto = new TaskDto();
            dto.setTitle("New task");
            dto.setDescription("Some description");

            Task saved = Task.builder()
                    .id(2L)
                    .title("New task")
                    .description("Some description")
                    .status(TaskStatus.PENDING)
                    .createdAt(LocalDateTime.now())
                    .build();

            when(taskRepository.save(any(Task.class))).thenReturn(saved);

            TaskResponse result = taskService.createTask(dto);

            assertThat(result.getId()).isEqualTo(2L);
            assertThat(result.getTitle()).isEqualTo("New task");
            assertThat(result.getDescription()).isEqualTo("Some description");
            verify(taskRepository).save(any(Task.class));
        }

        @Test
        void worksWithoutDescription() {
            TaskDto dto = new TaskDto();
            dto.setTitle("No description task");

            Task saved = Task.builder()
                    .id(3L)
                    .title("No description task")
                    .status(TaskStatus.PENDING)
                    .createdAt(LocalDateTime.now())
                    .build();

            when(taskRepository.save(any(Task.class))).thenReturn(saved);

            TaskResponse result = taskService.createTask(dto);

            assertThat(result.getDescription()).isNull();
        }
    }

    @Nested
    class UpdateTaskStatus {

        @Test
        void updatesAndReturnsResponse() {
            TaskStatusUpdateDto dto = new TaskStatusUpdateDto();
            dto.setStatus(TaskStatus.IN_PROGRESS);

            when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
            doNothing().when(statusTransitionValidator).validate(task, TaskStatus.IN_PROGRESS);
            when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

            TaskResponse result = taskService.updateTaskStatus(1L, dto);

            ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
            verify(taskRepository).save(captor.capture());
            assertThat(captor.getValue().getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
            assertThat(result.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
            verify(statusTransitionValidator).validate(task, TaskStatus.IN_PROGRESS);
        }

        @Test
        void throwsTaskNotFoundException_whenNotExists() {
            TaskStatusUpdateDto dto = new TaskStatusUpdateDto();
            dto.setStatus(TaskStatus.IN_PROGRESS);

            when(taskRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> taskService.updateTaskStatus(99L, dto))
                    .isInstanceOf(TaskNotFoundException.class)
                    .hasMessageContaining("99");

            verifyNoInteractions(statusTransitionValidator);
        }

        @Test
        void throwsTaskStatusTransitionException_whenTaskIsDone() {
            TaskStatusUpdateDto dto = new TaskStatusUpdateDto();
            dto.setStatus(TaskStatus.IN_PROGRESS);

            task.setStatus(TaskStatus.DONE);

            when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
            doThrow(new TaskStatusTransitionException(1L, TaskStatus.DONE))
                    .when(statusTransitionValidator).validate(task, TaskStatus.IN_PROGRESS);

            assertThatThrownBy(() -> taskService.updateTaskStatus(1L, dto))
                    .isInstanceOf(TaskStatusTransitionException.class)
                    .hasMessageContaining("DONE");

            verify(taskRepository, never()).save(any());
        }
    }

    @Nested
    class DeleteTask {

        @Test
        void deletesSuccessfully_whenExists() {
            when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
            doNothing().when(taskRepository).deleteById(1L);

            taskService.deleteTask(1L);

            verify(taskRepository).deleteById(1L);
        }

        @Test
        void throwsTaskNotFoundException_whenNotExists() {
            when(taskRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> taskService.deleteTask(99L))
                    .isInstanceOf(TaskNotFoundException.class)
                    .hasMessageContaining("99");

            verify(taskRepository, never()).deleteById(any());
        }
    }
}
