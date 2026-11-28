package com.happyvibe.service;

import com.happyvibe.model.DeadlineStatus;
import com.happyvibe.model.TaskItem;
import com.happyvibe.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {
    private final TaskRepository tasks;
    private final DeadlineService deadlines;
    private final AppSession session;

    public NotificationService(TaskRepository tasks, DeadlineService deadlines, AppSession session) {
        this.tasks = tasks;
        this.deadlines = deadlines;
        this.session = session;
    }

    public List<TaskItem> urgentTasksForCurrentUser() {
        return tasks.findAssignedToUser(session.currentUser().id()).stream()
                .filter(task -> {
                    DeadlineStatus status = deadlines.classify(task);
                    return status == DeadlineStatus.OVERDUE || status == DeadlineStatus.DUE_SOON;
                })
                .toList();
    }
}
