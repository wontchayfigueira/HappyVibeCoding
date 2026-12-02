# File ownership

Every project file has one primary owner. All three groups are required for the application to compile and run.

## Member 1 — Architecture & Security

- `pom.xml`
- `.gitignore`
- `src/main/resources/application.properties`
- `src/main/resources/schema.sql`
- `src/main/java/com/happyvibe/HappyVibeApplication.java`
- `src/main/java/com/happyvibe/JavaFxApplication.java`
- `src/main/java/com/happyvibe/config/AppConfig.java`
- `src/main/java/com/happyvibe/model/User.java`
- `src/main/java/com/happyvibe/model/Board.java`
- `src/main/java/com/happyvibe/repository/UserRepository.java`
- `src/main/java/com/happyvibe/repository/BoardRepository.java`
- `src/main/java/com/happyvibe/service/AppSession.java`
- `src/main/java/com/happyvibe/service/AuthService.java`
- `src/main/java/com/happyvibe/service/BoardService.java`
- `src/main/java/com/happyvibe/service/DemoDataService.java`

## Member 2 — Core Kanban Logic & UI

- `src/main/java/com/happyvibe/model/TaskStatus.java`
- `src/main/java/com/happyvibe/model/TaskItem.java`
- `src/main/java/com/happyvibe/model/SortMode.java`
- `src/main/java/com/happyvibe/repository/TaskRepository.java`
- `src/main/java/com/happyvibe/service/TaskService.java`
- `src/main/java/com/happyvibe/ui/MainView.java`
- `src/main/resources/styles.css`

## Member 3 — Advanced Features & Integration

- `src/main/java/com/happyvibe/model/BoardMember.java`
- `src/main/java/com/happyvibe/model/Invitation.java`
- `src/main/java/com/happyvibe/model/DeadlineStatus.java`
- `src/main/java/com/happyvibe/repository/InvitationRepository.java`
- `src/main/java/com/happyvibe/service/CollaborationService.java`
- `src/main/java/com/happyvibe/service/DeadlineService.java`
- `src/main/java/com/happyvibe/service/NotificationService.java`
- `src/main/java/com/happyvibe/service/CalendarExportService.java`
- `src/test/java/com/happyvibe/service/DeadlineServiceTest.java`

## Shared documentation

The README and member guides are documentation only; they do not change runtime behavior.
