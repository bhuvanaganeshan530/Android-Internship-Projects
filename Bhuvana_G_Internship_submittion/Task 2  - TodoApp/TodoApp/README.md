# My To-Do (Android, Java + XML + SQLite)

A task manager where each user registers, logs in, and sees only their own tasks.

## How to run
1. Unzip, then in Android Studio choose **File > Open** and select the `TodoApp` folder.
2. Let Gradle sync finish (downloads Gradle 8.7 and the Android Gradle Plugin on first run; needs internet).
3. Run on an emulator or phone. Register an account, log in, add tasks.

Requires a recent Android Studio (Koala or newer) and JDK 17 (bundled).

## Feature checklist
| Requirement | Where |
|---|---|
| Login screen (email + password) | `LoginActivity`, `activity_login.xml` |
| Sign-up screen (name, email, password) | `SignUpActivity`, `activity_signup.xml` |
| Hashed passwords | `PasswordUtils` (random salt + SHA-256); only `password_hash` and `salt` are stored |
| Logout clears session, returns to login | `MainActivity.logout()` -> `SessionManager.logout()`, back stack cleared |
| Task list for the logged-in user | `MainActivity` + `TaskAdapter` (RecyclerView) |
| Add Task dialog (name + optional notes) | `MainActivity.showAddTaskDialog()`, `dialog_add_task.xml` |
| Mark complete (strikethrough, sorted to bottom) | checkbox in `item_task.xml`, `TaskAdapter` |
| Delete permanently (with confirmation) | delete icon -> `DatabaseHelper.deleteTask()` |
| Tasks linked to user accounts | `tasks.user_id` foreign key; every query filters by `user_id` |
| Empty state | `textEmpty` in `activity_main.xml` |

## Database schema
```
users(_id, name, email UNIQUE, password_hash, salt)
tasks(_id, user_id -> users._id ON DELETE CASCADE, title, notes, completed, created_at)
```

## Notes
- Email is the login identifier; it is stored trimmed and lower-case, so login is case-insensitive.
- Login failures show one generic message so the app doesn't reveal which emails exist.
- A single salted SHA-256 round is "basic hashing" as the brief asks. For a real app, use PBKDF2, bcrypt
  or Argon2 with many iterations.
- Session = user id + name in private SharedPreferences. The app opens straight to the task list
  until the user logs out.
