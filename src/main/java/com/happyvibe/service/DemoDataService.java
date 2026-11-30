package com.happyvibe.service;

import com.happyvibe.model.TaskStatus;
import com.happyvibe.repository.BoardRepository;
import com.happyvibe.repository.TaskRepository;
import com.happyvibe.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DemoDataService implements CommandLineRunner {
    private final UserRepository users;
    private final BoardRepository boards;
    private final TaskRepository tasks;
    private final PasswordEncoder encoder;
    private final Clock clock;

    public DemoDataService(UserRepository users, BoardRepository boards, TaskRepository tasks,
                           PasswordEncoder encoder, Clock clock) {
        this.users = users;
        this.boards = boards;
        this.tasks = tasks;
        this.encoder = encoder;
        this.clock = clock;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) {
            return;
        }

        long wontchay= users.create("wontchay", encoder.encode("wontchay123!"));
        long anton = users.create("anton", encoder.encode("anton123!"));
        long alvaro = users.create("alvaro", encoder.encode("alvaro123!"));
        users.create("lina", encoder.encode("Demo123!"));

        long boardId = boards.create("Mechatronics Semester Project", wontchay);
        boards.addMember(boardId, anton);
        boards.addMember(boardId, alvaro);

        LocalDateTime now = LocalDateTime.now(clock);

        long task1 = tasks.create(boardId, "Research control sensors", "Mechatronics",
                "Compare motion and pressure sensor options.", now.minusDays(1));
        tasks.replaceAssignees(task1, List.of(anton));

        long task2 = tasks.create(boardId, "Design circuit simulation", "Electronics",
                "Create and test the circuit simulation.", now.plusHours(24));
        tasks.updateStatus(task2, TaskStatus.IN_PROGRESS);
        tasks.replaceAssignees(task2, List.of(anton, alvaro));

        long task3 = tasks.create(boardId, "Complete project plan", "Project Management",
                "Finalize the team plan and milestones.", now.plusDays(7));
        tasks.updateStatus(task3, TaskStatus.DONE);
        tasks.replaceAssignees(task3, List.of(wontchay));
    }
}
