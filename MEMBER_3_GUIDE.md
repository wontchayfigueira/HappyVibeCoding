# Member 3 — Advanced Features & Integration

## Your responsibilities

1. Invite registered users to boards.
2. Accept/decline invitations.
3. Multiple contributors on one task.
4. Remove board members.
5. Overdue/due-soon/completed deadline classification.
6. Urgent deadline notifications panel.
7. Export board and personal `.ics` calendar files.

## Important files to explain

- `InvitationRepository.java`: invitation SQL.
- `CollaborationService.java`: invitations, memberships and multi-assignee rules.
- `DeadlineService.java`: deadline classification.
- `NotificationService.java`: finds urgent tasks assigned to the current user.
- `CalendarExportService.java`: creates iCalendar events using iCal4j.
- `BoardMember.java`, `Invitation.java`, `DeadlineStatus.java`: supporting models.
- `DeadlineServiceTest.java`: automated deadline tests.

## Deadline rules

1. DONE -> Completed.
2. No date -> No deadline.
3. Deadline in the past -> Overdue.
4. Deadline in the next 48 hours -> Due Soon.
5. Otherwise -> On schedule.

## Demo

1. Login as wontchay and invite Lina.
2. Login as Lina and accept.
3. Assign the same task to two or more users.
4. Show red, yellow and green deadline badges.
5. Export a board `.ics` file.
6. Export `my-deadlines.ics`.
