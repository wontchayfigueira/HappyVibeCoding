package com.happyvibe.service;

import com.happyvibe.model.TaskItem;
import com.happyvibe.repository.TaskRepository;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.property.Description;
import net.fortuna.ical4j.model.property.Uid;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CalendarExportService {
    private final TaskRepository tasks;
    private final BoardService boards;
    private final AppSession session;

    public CalendarExportService(TaskRepository tasks, BoardService boards, AppSession session) {
        this.tasks = tasks;
        this.boards = boards;
        this.session = session;
    }

    public void exportBoard(long boardId, Path destination) {
        boards.requireMember(boardId);
        writeCalendar(tasks.findByBoard(boardId), destination);
    }

    public void exportMyTasks(Path destination) {
        writeCalendar(tasks.findAssignedToUser(session.currentUser().id()), destination);
    }

    private void writeCalendar(List<TaskItem> taskList, Path destination) {
        Calendar calendar = new Calendar()
                .withProdId("-//HappyVibeCoding//Student Kanban//EN")
                .withDefaults()
                .getFluentTarget();

        for (TaskItem task : taskList) {
            if (task.dueAt() == null) {
                continue;
            }
            LocalDateTime end = task.dueAt();
            LocalDateTime start = end.minusMinutes(15);
            VEvent event = new VEvent(start, end, task.title());
            event.add(new Uid("happyvibe-task-" + task.id() + "@student-project"));
            event.add(new Description(
                    "Course: " + safe(task.course()) + "\n" +
                    "Status: " + task.status().label() + "\n" +
                    safe(task.description())));
            calendar.add(event);
        }

        try {
            Files.writeString(destination, calendar.toString(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save the calendar file.", ex);
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
