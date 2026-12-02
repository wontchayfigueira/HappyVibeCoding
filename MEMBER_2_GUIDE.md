# Member 2 — Core Kanban Logic & UI

## Your responsibilities

1. JavaFX interface.
2. Three Kanban states: To Do, In Progress, Done.
3. Add tasks.
4. Change task status.
5. Sort tasks by due date, course or title.
6. Display data supplied by the other services.

## Important files to explain

- `MainView.java`: all screens, buttons and dialogs.
- `TaskItem.java`: task data object.
- `TaskStatus.java`: the three allowed task states.
- `SortMode.java`: sorting choices.
- `TaskRepository.java`: task SQL.
- `TaskService.java`: create/update/sort task logic.
- `styles.css`: JavaFX appearance.

## Why buttons instead of drag-and-drop?

The assignment allows drag-and-drop **or status update logic**. Status buttons are much simpler to explain and test.

## Demo

1. Open a board.
2. Add a task.
3. Click `Start ->`.
4. Click `Done`.
5. Reopen the task.
6. Change sorting between Due date, Course and Title.
