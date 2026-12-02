package com.happyvibe.service;

import com.happyvibe.model.SortMode;
import com.happyvibe.model.TaskItem;
import com.happyvibe.model.TaskStatus;
import com.happyvibe.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class TaskService {
    private final TaskRepository tasks;
    private final BoardService boards;

    public TaskService(TaskRepository tasks, BoardService boards) {
        this.tasks = tasks;
        this.boards = boards;
    }

    public TaskItem createTask(long boardId, String title, String course, String description, LocalDateTime dueAt) {
        boards.requireMember(boardId);
        String cleanTitle = title == null ? "" : title.trim();
        if (cleanTitle.isEmpty() || cleanTitle.length() > 120) {
            throw new IllegalArgumentException("Task title must be 1 to 120 characters.");
        }
        String cleanCourse = course == null ? "" : course.trim();
        String cleanDescription = description == null ? "" : description.trim();
        long id = tasks.create(boardId, cleanTitle, cleanCourse, cleanDescription, dueAt);
        return tasks.findById(id).orElseThrow();
    }

    public List<TaskItem> list(long boardId, SortMode sortMode) {
        boards.requireMember(boardId);
        Comparator<TaskItem> comparator = switch (sortMode) {
            case COURSE -> Comparator.comparing(
                            TaskItem::course,
                            String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(TaskItem::title, String.CASE_INSENSITIVE_ORDER);
            case TITLE -> Comparator.comparing(
                    TaskItem::title,
                    String.CASE_INSENSITIVE_ORDER);
            case DUE_DATE -> Comparator.comparing(
                    TaskItem::dueAt,
                    Comparator.nullsLast(Comparator.naturalOrder()));
        };
        return tasks.findByBoard(boardId).stream().sorted(comparator).toList();
    }

    public void changeStatus(long taskId, TaskStatus newStatus) {
        TaskItem task = tasks.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found."));
        boards.requireMember(task.boardId());
        tasks.updateStatus(taskId, newStatus);
    }

    @Transactional
    public void deleteTask(long taskId) {
        TaskItem task = tasks.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Task not found."));
        boards.requireMember(task.boardId());
        tasks.delete(taskId);
    }

    public List<String> assigneeNames(long taskId) {
        return tasks.findAssigneeNames(taskId);
    }
}
