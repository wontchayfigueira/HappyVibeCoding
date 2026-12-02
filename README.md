# HappyVibeCoding

One connected Java desktop Kanban project using:

- Java 21
- Maven
- Spring Boot
- JavaFX
- SQLite
- BCrypt
- iCal4j

## Demo login

- `wontchay / wontchay123!`
- `anton / anton123!`
- `alvaro / alvaro123!`
- `lina / Demo123!`

## Run

Open the folder containing `pom.xml` in IntelliJ, load Maven, select JDK 21, then run the Maven goal:

`javafx:run`

## Team split

The project is intentionally divided into three ownership groups:

- Member 1: architecture, database, authentication, session and permissions.
- Member 2: Kanban task logic, sorting and JavaFX UI.
- Member 3: invitations, multiple contributors, deadline warnings and iCal export.

See `FILE_OWNERSHIP.md` and the three member guides.
