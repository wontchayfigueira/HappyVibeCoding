package com.happyvibe.service;

import com.happyvibe.model.DeadlineStatus;
import com.happyvibe.model.TaskItem;
import com.happyvibe.model.TaskStatus;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeadlineServiceTest {
    private final ZoneId zone = ZoneId.of("Europe/Budapest");
    private final Clock clock = Clock.fixed(Instant.parse("2026-10-15T10:00:00Z"), zone);
    private final DeadlineService service = new DeadlineService(clock);
    private final LocalDateTime now = LocalDateTime.now(clock);

    @Test
    void incompletePastTaskIsOverdue() {
        assertEquals(DeadlineStatus.OVERDUE,
                service.classify(task(now.minusHours(1), TaskStatus.TODO)));
    }

    @Test
    void incompleteTaskWithin48HoursIsDueSoon() {
        assertEquals(DeadlineStatus.DUE_SOON,
                service.classify(task(now.plusHours(24), TaskStatus.IN_PROGRESS)));
    }

    @Test
    void futureTaskAfter48HoursIsOnTime() {
        assertEquals(DeadlineStatus.ON_TIME,
                service.classify(task(now.plusDays(5), TaskStatus.TODO)));
    }

    @Test
    void completedTaskIsCompletedEvenAfterDeadline() {
        assertEquals(DeadlineStatus.COMPLETED,
                service.classify(task(now.minusDays(5), TaskStatus.DONE)));
    }

    private TaskItem task(LocalDateTime dueAt, TaskStatus status) {
        return new TaskItem(1, 1, "Test task", "Course", "", dueAt, status);
    }
}
