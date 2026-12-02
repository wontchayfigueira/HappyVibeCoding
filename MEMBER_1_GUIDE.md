# Member 1 — Architecture & Security

## Your responsibilities

1. Database structure.
2. User registration and login.
3. Password security using BCrypt.
4. Current logged-in user session.
5. Board creation and owner/member permission checks.
6. Spring Boot/Maven application setup.

## The simple explanation

`JavaFX -> Service -> Repository -> SQLite`

Spring Boot creates the Java objects and connects them. Repositories contain SQL. Services contain rules.

## Important files to explain

- `schema.sql`: creates users, boards, memberships, invitations, tasks and assignments.
- `AuthService.java`: validates registration/login and hashes/checks passwords.
- `AppSession.java`: remembers the logged-in desktop user.
- `BoardService.java`: checks owner/member permissions.
- `UserRepository.java`: user SQL.
- `BoardRepository.java`: board and membership SQL.
- `pom.xml`: Maven dependencies.

## Demo

1. Login with `wontchay / wontchay123!`.
2. Logout.
3. Register a new user.
4. Create a new board.
5. Explain that the real password is never stored; only its BCrypt hash is stored.
