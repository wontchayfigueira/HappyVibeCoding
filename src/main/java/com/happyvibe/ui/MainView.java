package com.happyvibe.ui;

import com.happyvibe.model.*;
import com.happyvibe.service.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.springframework.stereotype.Component;

import java.io.File;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Component
public class MainView {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    private final AuthService auth;
    private final BoardService boards;
    private final TaskService tasks;
    private final CollaborationService collaboration;
    private final DeadlineService deadlines;
    private final NotificationService notifications;
    private final CalendarExportService calendars;
    private final AppSession session;

    private Stage stage;
    private Long selectedBoardId;
    private SortMode sortMode = SortMode.DUE_DATE;

    public MainView(AuthService auth, BoardService boards, TaskService tasks,
                    CollaborationService collaboration, DeadlineService deadlines,
                    NotificationService notifications, CalendarExportService calendars,
                    AppSession session) {
        this.auth = auth;
        this.boards = boards;
        this.tasks = tasks;
        this.collaboration = collaboration;
        this.deadlines = deadlines;
        this.notifications = notifications;
        this.calendars = calendars;
        this.session = session;
    }

    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("HappyVibeCoding - Student Kanban");
        stage.setMinWidth(1050);
        stage.setMinHeight(700);
        showLogin();
        stage.show();
    }

    private void showLogin() {
        Label logo = new Label("HappyVibeCoding");
        logo.getStyleClass().add("logo");
        Label subtitle = new Label("Student Kanban Board");
        subtitle.getStyleClass().add("subtitle");

        TextField username = new TextField();
        username.setPromptText("Username");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        Button login = primaryButton("Log in");
        Button register = secondaryButton("Register new account");
        login.setMaxWidth(Double.MAX_VALUE);
        register.setMaxWidth(Double.MAX_VALUE);

        login.setOnAction(e -> runSafely(() -> {
            auth.login(username.getText(), password.getText());
            selectedBoardId = null;
            showDashboard();
        }));

        register.setOnAction(e -> runSafely(() -> {
            auth.register(username.getText(), password.getText());
            selectedBoardId = null;
            showDashboard();
        }));

        VBox form = new VBox(12,
                logo, subtitle,
                new Label("Username"), username,
                new Label("Password"), password,
                login, register);
        form.setPadding(new Insets(32));
        form.setMaxWidth(410);
        form.getStyleClass().add("login-card");

        Label demo = new Label("Demo accounts:\nwontchay / wontchay123!\nanton / anton123!\nalvaro / alvaro123!\nlina / Demo123!");
        demo.getStyleClass().add("demo-note");
        form.getChildren().add(demo);

        StackPane root = new StackPane(form);
        root.getStyleClass().add("login-background");
        setScene(root, 1150, 760);
        username.requestFocus();
    }

    private void showDashboard() {
        List<Board> myBoards = boards.myBoards();
        Board selected = chooseSelectedBoard(myBoards);

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setTop(buildTopBar());
        root.setLeft(buildSidebar(myBoards, selected));
        root.setCenter(selected == null ? buildNoBoardView() : buildBoardView(selected));
        root.setRight(buildNotificationsPanel());

        setScene(root, 1400, 850);
    }

    private Board chooseSelectedBoard(List<Board> myBoards) {
        if (myBoards.isEmpty()) {
            selectedBoardId = null;
            return null;
        }
        Board selected = myBoards.stream()
                .filter(board -> selectedBoardId != null && board.id() == selectedBoardId)
                .findFirst()
                .orElse(myBoards.getFirst());
        selectedBoardId = selected.id();
        return selected;
    }

    private Node buildTopBar() {
        Label brand = new Label("HappyVibeCoding");
        brand.getStyleClass().add("top-brand");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label currentUser = new Label("Signed in as " + session.currentUser().username());
        Button exportMine = secondaryButton("Export my .ics");
        Button refresh = secondaryButton("Refresh");
        Button logout = secondaryButton("Log out");

        exportMine.setOnAction(e -> exportMyCalendar());
        refresh.setOnAction(e -> showDashboard());
        logout.setOnAction(e -> {
            auth.logout();
            selectedBoardId = null;
            showLogin();
        });

        HBox bar = new HBox(10, brand, spacer, currentUser, exportMine, refresh, logout);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(14, 20, 14, 20));
        bar.getStyleClass().add("top-bar");
        return bar;
    }

    private Node buildSidebar(List<Board> myBoards, Board selected) {
        Label boardsTitle = sectionTitle("Boards");
        ListView<Board> boardList = new ListView<>();
        boardList.getItems().setAll(myBoards);
        boardList.setPrefHeight(235);
        if (selected != null) {
            boardList.getSelectionModel().select(selected);
        }
        boardList.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null && (selectedBoardId == null || newValue.id() != selectedBoardId)) {
                selectedBoardId = newValue.id();
                showDashboard();
            }
        });

        Button newBoard = primaryButton("+ New board");
        newBoard.setMaxWidth(Double.MAX_VALUE);
        newBoard.setOnAction(e -> createBoardDialog());

        Label invitesTitle = sectionTitle("Pending invitations");
        VBox inviteList = new VBox(8);
        List<Invitation> invitations = collaboration.myPendingInvitations();
        if (invitations.isEmpty()) {
            Label none = new Label("No pending invitations");
            none.getStyleClass().add("muted");
            inviteList.getChildren().add(none);
        } else {
            for (Invitation invitation : invitations) {
                inviteList.getChildren().add(invitationCard(invitation));
            }
        }

        Button deleteBoard = dangerButton("Delete board");
        deleteBoard.setMaxWidth(Double.MAX_VALUE);
        deleteBoard.setDisable(selected == null || !boards.currentUserIsOwner(selected.id()));
        deleteBoard.setOnAction(e -> {
            if (selected != null) {
                deleteBoardDialog(selected);
            }
        });

        VBox sidebar = new VBox(12, boardsTitle, boardList, newBoard, deleteBoard,
                new Separator(), invitesTitle, inviteList);
        sidebar.setPadding(new Insets(18));
        sidebar.setPrefWidth(250);
        sidebar.getStyleClass().add("sidebar");
        return sidebar;
    }

    private Node invitationCard(Invitation invitation) {
        Label boardName = new Label(invitation.boardName());
        boardName.getStyleClass().add("small-bold");
        Label by = new Label("From " + invitation.inviterUsername());
        by.getStyleClass().add("muted-small");
        Button accept = primaryButton("Accept");
        Button decline = secondaryButton("Decline");
        accept.setOnAction(e -> runSafely(() -> {
            collaboration.respondToInvitation(invitation.id(), true);
            selectedBoardId = invitation.boardId();
            showDashboard();
        }));
        decline.setOnAction(e -> runSafely(() -> {
            collaboration.respondToInvitation(invitation.id(), false);
            showDashboard();
        }));
        HBox buttons = new HBox(6, accept, decline);
        VBox card = new VBox(5, boardName, by, buttons);
        card.getStyleClass().add("invite-card");
        return card;
    }

    private Node buildNoBoardView() {
        Label title = new Label("Create your first board");
        title.getStyleClass().add("empty-title");
        Label text = new Label("A board contains To Do, In Progress and Done tasks.");
        text.getStyleClass().add("muted");
        Button create = primaryButton("+ Create board");
        create.setOnAction(e -> createBoardDialog());
        VBox box = new VBox(12, title, text, create);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private Node buildBoardView(Board board) {
        Label title = new Label(board.name());
        title.getStyleClass().add("board-title");

        Button addTask = primaryButton("+ Add task");
        Button invite = secondaryButton("Invite user");
        Button members = secondaryButton("Members");
        Button export = secondaryButton("Export board .ics");
        ComboBox<SortMode> sort = new ComboBox<>();
        sort.getItems().setAll(SortMode.values());
        sort.setValue(sortMode);
        sort.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null && newValue != sortMode) {
                sortMode = newValue;
                showDashboard();
            }
        });

        addTask.setOnAction(e -> createTaskDialog(board));
        invite.setOnAction(e -> inviteDialog(board));
        members.setOnAction(e -> membersDialog(board));
        export.setOnAction(e -> exportBoardCalendar(board));
        invite.setDisable(!boards.currentUserIsOwner(board.id()));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox toolbar = new HBox(8, title, spacer,
                new Label("Sort:"), sort, addTask, invite, members, export);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(18, 20, 12, 20));

        List<TaskItem> allTasks = tasks.list(board.id(), sortMode);
        VBox todo = taskColumn("TO DO", allTasks.stream().filter(t -> t.status() == TaskStatus.TODO).toList());
        VBox doing = taskColumn("IN PROGRESS", allTasks.stream().filter(t -> t.status() == TaskStatus.IN_PROGRESS).toList());
        VBox done = taskColumn("DONE", allTasks.stream().filter(t -> t.status() == TaskStatus.DONE).toList());
        HBox.setHgrow(todo, Priority.ALWAYS);
        HBox.setHgrow(doing, Priority.ALWAYS);
        HBox.setHgrow(done, Priority.ALWAYS);

        HBox columns = new HBox(14, todo, doing, done);
        columns.setPadding(new Insets(0, 20, 20, 20));

        VBox content = new VBox(toolbar, columns);
        VBox.setVgrow(columns, Priority.ALWAYS);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("board-scroll");
        return scroll;
    }

    private VBox taskColumn(String heading, List<TaskItem> taskList) {
        Label title = new Label(heading + "  " + taskList.size());
        title.getStyleClass().add("column-title");
        VBox cards = new VBox(10);
        if (taskList.isEmpty()) {
            Label empty = new Label("No tasks");
            empty.getStyleClass().add("muted");
            cards.getChildren().add(empty);
        } else {
            for (TaskItem task : taskList) {
                cards.getChildren().add(taskCard(task));
            }
        }
        VBox column = new VBox(12, title, cards);
        column.setPadding(new Insets(14));
        column.setMinWidth(280);
        column.setMaxWidth(Double.MAX_VALUE);
        column.getStyleClass().add("kanban-column");
        return column;
    }

    private Node taskCard(TaskItem task) {
        DeadlineStatus deadline = deadlines.classify(task);
        Label course = new Label(task.course().isBlank() ? "GENERAL" : task.course());
        course.getStyleClass().add("course-label");
        Label status = new Label(deadline.label());
        status.getStyleClass().addAll("deadline-pill", deadlineCss(deadline));
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);
        HBox top = new HBox(6, course, topSpacer, status);

        Label title = new Label(task.title());
        title.setWrapText(true);
        title.getStyleClass().add("task-title");

        Label description = new Label(task.description());
        description.setWrapText(true);
        description.getStyleClass().add("task-description");
        description.setVisible(!task.description().isBlank());
        description.setManaged(!task.description().isBlank());

        String dueText = task.dueAt() == null ? "No deadline" : "Due " + DATE_TIME.format(task.dueAt());
        Label due = new Label(dueText);
        due.getStyleClass().add("task-meta");

        List<String> names = tasks.assigneeNames(task.id());
        Label assigned = new Label("Assigned: " + (names.isEmpty() ? "Nobody" : String.join(", ", names)));
        assigned.setWrapText(true);
        assigned.getStyleClass().add("task-meta");

        Button assign = secondaryButton("Assign");
        assign.setOnAction(e -> assignDialog(task));

        HBox moves = new HBox(6);
        if (task.status() == TaskStatus.TODO) {
            Button start = primaryButton("Start →");
            start.setOnAction(e -> changeStatus(task, TaskStatus.IN_PROGRESS));
            moves.getChildren().add(start);
        } else if (task.status() == TaskStatus.IN_PROGRESS) {
            Button back = secondaryButton("← To Do");
            Button finish = primaryButton("Done ✓");
            back.setOnAction(e -> changeStatus(task, TaskStatus.TODO));
            finish.setOnAction(e -> changeStatus(task, TaskStatus.DONE));
            moves.getChildren().addAll(back, finish);
        } else {
            Button reopen = secondaryButton("Reopen");
            reopen.setOnAction(e -> changeStatus(task, TaskStatus.IN_PROGRESS));
            moves.getChildren().add(reopen);
        }
        Region moveSpacer = new Region();
        HBox.setHgrow(moveSpacer, Priority.ALWAYS);
        moves.getChildren().addAll(moveSpacer, assign);

        Button delete = dangerButton("Delete task");
        delete.setOnAction(e -> deleteTaskDialog(task));
        HBox deleteRow = new HBox(delete);
        deleteRow.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(9, top, title, description, due, assigned, moves, deleteRow);
        card.setPadding(new Insets(13));
        card.getStyleClass().add("task-card");
        if (deadline == DeadlineStatus.OVERDUE) {
            card.getStyleClass().add("task-overdue");
        }
        return card;
    }

    private Node buildNotificationsPanel() {
        Label title = sectionTitle("My urgent deadlines");
        VBox list = new VBox(9);
        List<TaskItem> urgent = notifications.urgentTasksForCurrentUser();
        if (urgent.isEmpty()) {
            Label none = new Label("No overdue or due-soon assigned tasks.");
            none.setWrapText(true);
            none.getStyleClass().add("muted");
            list.getChildren().add(none);
        } else {
            for (TaskItem task : urgent) {
                DeadlineStatus status = deadlines.classify(task);
                Label name = new Label(task.title());
                name.setWrapText(true);
                name.getStyleClass().add("small-bold");
                Label deadline = new Label(status.label());
                deadline.getStyleClass().addAll("deadline-pill", deadlineCss(status));
                Label due = new Label(task.dueAt() == null ? "" : DATE_TIME.format(task.dueAt()));
                due.getStyleClass().add("muted-small");
                VBox alert = new VBox(5, deadline, name, due);
                alert.getStyleClass().add("notification-card");
                list.getChildren().add(alert);
            }
        }
        VBox panel = new VBox(12, title, list);
        panel.setPadding(new Insets(18));
        panel.setPrefWidth(245);
        panel.getStyleClass().add("notifications-panel");
        return panel;
    }

    private void createBoardDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create board");
        dialog.setHeaderText("Create a new Kanban board");
        dialog.setContentText("Board name:");
        dialog.showAndWait().ifPresent(name -> runSafely(() -> {
            Board board = boards.createBoard(name);
            selectedBoardId = board.id();
            showDashboard();
        }));
    }

    private void deleteBoardDialog(Board board) {
        if (confirmDelete("Delete board", "Delete \"" + board.name() + "\"?",
                "This permanently deletes the board, all its tasks, assignments, memberships and invitations. "
                        + "Other users will lose access to this board.")) {
            runSafely(() -> {
                boards.deleteBoard(board.id());
                selectedBoardId = null;
                showDashboard();
            });
        }
    }

    private void deleteTaskDialog(TaskItem task) {
        if (confirmDelete("Delete task", "Delete \"" + task.title() + "\"?",
                "This permanently deletes the task and its assignments for everyone on the board.")) {
            runSafely(() -> {
                tasks.deleteTask(task.id());
                showDashboard();
            });
        }
    }

    private boolean confirmDelete(String title, String header, String message) {
        ButtonType delete = new ButtonType("Delete", ButtonBar.ButtonData.OK_DONE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, delete, ButtonType.CANCEL);
        alert.initOwner(stage);
        alert.setTitle(title);
        alert.setHeaderText(header);
        ((Button) alert.getDialogPane().lookupButton(delete)).setDefaultButton(false);
        ((Button) alert.getDialogPane().lookupButton(ButtonType.CANCEL)).setDefaultButton(true);
        return alert.showAndWait().filter(delete::equals).isPresent();
    }

    private void inviteDialog(Board board) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Invite user");
        dialog.setHeaderText("Invite a registered user to " + board.name());
        dialog.setContentText("Username:");
        dialog.showAndWait().ifPresent(username -> runSafely(() -> {
            collaboration.invite(board.id(), username);
            info("Invitation sent", "The invitation is now pending until the user accepts it.");
            showDashboard();
        }));
    }

    private void membersDialog(Board board) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Board members");
        dialog.setHeaderText(board.name() + " contributors");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        VBox content = new VBox(8);
        boolean owner = boards.currentUserIsOwner(board.id());
        for (BoardMember member : collaboration.boardMembers(board.id())) {
            Label name = new Label(member.username() + "  ·  " + member.role());
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            HBox row = new HBox(8, name, spacer);
            row.setAlignment(Pos.CENTER_LEFT);
            if (owner && !member.role().equals("OWNER")) {
                Button remove = dangerButton("Remove");
                remove.setOnAction(e -> runSafely(() -> {
                    collaboration.removeMember(board.id(), member.userId());
                    dialog.close();
                    showDashboard();
                }));
                row.getChildren().add(remove);
            }
            content.getChildren().add(row);
        }
        dialog.getDialogPane().setContent(content);
        dialog.showAndWait();
    }

    private void createTaskDialog(Board board) {
        Dialog<TaskForm> dialog = new Dialog<>();
        dialog.setTitle("New task");
        dialog.setHeaderText("Add a task to " + board.name());
        ButtonType createButton = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButton, ButtonType.CANCEL);

        TextField title = new TextField();
        TextField course = new TextField();
        TextArea description = new TextArea();
        description.setPrefRowCount(3);
        DatePicker dueDate = new DatePicker();
        TextField dueTime = new TextField("17:00");
        dueTime.setPromptText("HH:mm");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Title:"), title);
        grid.addRow(1, new Label("Course:"), course);
        grid.addRow(2, new Label("Description:"), description);
        grid.addRow(3, new Label("Due date:"), dueDate);
        grid.addRow(4, new Label("Due time:"), dueTime);
        GridPane.setHgrow(title, Priority.ALWAYS);
        GridPane.setHgrow(course, Priority.ALWAYS);
        GridPane.setHgrow(description, Priority.ALWAYS);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(button -> {
            if (button != createButton) {
                return null;
            }
            LocalDateTime dueAt = null;
            if (dueDate.getValue() != null) {
                try {
                    LocalTime time = LocalTime.parse(dueTime.getText().trim());
                    dueAt = LocalDateTime.of(dueDate.getValue(), time);
                } catch (DateTimeParseException ex) {
                    error("Invalid time", "Use 24-hour HH:mm format, for example 17:30.");
                    return null;
                }
            }
            return new TaskForm(title.getText(), course.getText(), description.getText(), dueAt);
        });

        dialog.showAndWait().ifPresent(form -> runSafely(() -> {
            tasks.createTask(board.id(), form.title(), form.course(), form.description(), form.dueAt());
            showDashboard();
        }));
    }

    private void assignDialog(TaskItem task) {
        Dialog<List<Long>> dialog = new Dialog<>();
        dialog.setTitle("Assign contributors");
        dialog.setHeaderText(task.title());
        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        List<Long> current = collaboration.assigneeIds(task.id());
        List<CheckBox> checks = new ArrayList<>();
        VBox content = new VBox(8);
        for (BoardMember member : collaboration.boardMembers(task.boardId())) {
            CheckBox check = new CheckBox(member.username() + " (" + member.role() + ")");
            check.setUserData(member.userId());
            check.setSelected(current.contains(member.userId()));
            checks.add(check);
            content.getChildren().add(check);
        }
        dialog.getDialogPane().setContent(content);
        dialog.setResultConverter(button -> {
            if (button != save) {
                return null;
            }
            return checks.stream()
                    .filter(CheckBox::isSelected)
                    .map(check -> (Long) check.getUserData())
                    .toList();
        });
        dialog.showAndWait().ifPresent(userIds -> runSafely(() -> {
            collaboration.assignTask(task.id(), userIds);
            showDashboard();
        }));
    }

    private void changeStatus(TaskItem task, TaskStatus status) {
        runSafely(() -> {
            tasks.changeStatus(task.id(), status);
            showDashboard();
        });
    }

    private void exportBoardCalendar(Board board) {
        File file = chooseIcsFile("board-" + board.id() + "-deadlines.ics");
        if (file == null) {
            return;
        }
        runSafely(() -> {
            calendars.exportBoard(board.id(), file.toPath());
            info("Calendar exported", "Saved to:\n" + file.getAbsolutePath());
        });
    }

    private void exportMyCalendar() {
        File file = chooseIcsFile("my-deadlines.ics");
        if (file == null) {
            return;
        }
        runSafely(() -> {
            calendars.exportMyTasks(file.toPath());
            info("Calendar exported", "Saved to:\n" + file.getAbsolutePath());
        });
    }

    private File chooseIcsFile(String defaultName) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save iCalendar file");
        chooser.setInitialFileName(defaultName);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("iCalendar (*.ics)", "*.ics"));
        return chooser.showSaveDialog(stage);
    }

    private String deadlineCss(DeadlineStatus status) {
        return switch (status) {
            case OVERDUE -> "deadline-overdue";
            case DUE_SOON -> "deadline-soon";
            case COMPLETED -> "deadline-completed";
            default -> "deadline-normal";
        };
    }

    private Label sectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
        return label;
    }

    private Button primaryButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("primary-button");
        return button;
    }

    private Button secondaryButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("secondary-button");
        return button;
    }

    private Button dangerButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("danger-button");
        return button;
    }

    private void setScene(javafx.scene.Parent root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        String css = getClass().getResource("/styles.css").toExternalForm();
        scene.getStylesheets().add(css);
        stage.setScene(scene);
    }

    private void runSafely(Runnable action) {
        try {
            action.run();
        } catch (Exception ex) {
            String message = ex.getMessage();
            if (message == null || message.isBlank()) {
                message = ex.getClass().getSimpleName();
            }
            error("Something went wrong", message);
        }
    }

    private void info(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void error(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private record TaskForm(String title, String course, String description, LocalDateTime dueAt) {
    }
}
