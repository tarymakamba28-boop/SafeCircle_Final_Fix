# SafeCircle — Bloom Edition

**Anonymous Moderated Peer-Support Chat**

*A safe space. A supportive community.*

SafeCircle is a JavaFX desktop application designed to provide a supportive environment where users can participate in discussions through anonymous display names. It includes discussion rooms, persistent messaging, and role-based moderation and administration features.

The project was developed as a second-year Computer Science project, with an emphasis on Java programming, database integration, graphical user interface design, and user management.

## Features

### Account Management
- User registration and login.
- Anonymous display names within discussion rooms.
- Password hashing using BCrypt.
- Persistent account information using SQLite.

### Discussion Rooms
SafeCircle provides five discussion categories:

- Relationships
- Family
- Career
- Study
- General

Users can enter discussion rooms and participate in conversations by sending messages.

### Messaging
- Send messages within discussion rooms.
- Display message IDs, timestamps, and usernames.
- Store messages in an SQLite database.
- Preserve messages when switching between rooms or restarting the application.

### Moderation
- Moderators can publish announcements.
- Moderators can delete inappropriate messages.
- Messages identify the user who posted them.

### Administrator Dashboard
- View registered users.
- Check user IDs.
- Update user information.
- Delete user accounts.
- Assign user roles.

## Screenshots

### Welcome Page
![SafeCircle Welcome Page](screenshots/welcome-page.png)

### Account Registration
![Account Registration](screenshots/registration-screen.png)

### Discussion Room
![Discussion Room](screenshots/discussion-room.png)

### Moderator Announcement
![Moderator Announcement](screenshots/moderator-announcement.png)

### Administrator Dashboard
![Administrator Dashboard](screenshots/admin-dashboard.png)

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 25 | Main programming language |
| JavaFX 21 | Desktop graphical user interface |
| Maven | Project and dependency management |
| SQLite | Local database storage |
| JDBC | Database connectivity |
| BCrypt | Password hashing |
| Git and GitHub | Version control and project hosting |

## Project Structure

```text
SafeCircle/
│
├── database/
│   └── safecircle.db
│
├── screenshots/
│   ├── welcome-page.png
│   ├── registration-screen.png
│   ├── discussion-room.png
│   ├── moderator-announcement.png
│   └── admin-dashboard.png
│
├── src/
│   └── main/
│       ├── java/
│       │   └── ...
│       └── resources/
│
├── .gitignore
├── pom.xml
└── README.md
```

The Java source code is organized into packages for the client interface, models, repositories, services, database utilities, and future server-side development.

## Getting Started

### Requirements

Before running SafeCircle, make sure you have:

- JDK 25 or a compatible configured Java environment.
- Apache Maven.
- An IDE such as Visual Studio Code or IntelliJ IDEA.

### Installation

1. Clone or download the repository from GitHub.
2. Open the project folder in your IDE.
3. Make sure Maven dependencies are loaded.
4. Run the application using Maven:

```bash
mvn clean javafx:run
```

The application initializes its SQLite database when it starts.

## Roles and Permissions

SafeCircle uses three account roles:

| Role | Permissions |
|---|---|
| `MEMBER` | Access discussion rooms and send messages |
| `MODERATOR` | Member permissions, announcements, and message moderation |
| `ADMIN` | Moderator permissions, account management, and role assignment |

The administrator dashboard provides access to account management functions.

## Database Migration

When updating an existing installation:

1. Back up your existing `database/safecircle.db` file.
2. Copy that database into the updated project's `database/` folder.
3. Run the application to initialize the database migration.
4. Existing accounts migrated without a role are assigned the `MEMBER` role.
5. Use **Set Up First Administrator** on the welcome screen to promote the appropriate existing account to `ADMIN`.
6. Log in normally and assign moderator roles where required.

**Important:** Never upload real SQLite database files to a public repository. They may contain account information, password hashes, and private messages.

## Testing

The following application functions have been manually tested:

- Account registration and login.
- Administrator and member role recognition.
- User viewing, updating, ID checking, and deletion.
- Discussion room navigation.
- Message sending and persistence.
- Message IDs and timestamps.
- Moderator announcements.
- Message deletion.
- Logout and restricted access to discussion rooms.

Independent verification of moderator login and permissions remains a testing task.

## Security and Project Scope

SafeCircle is currently a local JavaFX desktop application that uses SQLite for data persistence.

The application includes authentication, password hashing, and role-based functionality. However, it is not yet a production multi-user network service.

The `server/` package is reserved for a future client-server implementation. A production deployment would require trusted server-side authorization, secure account recovery, privacy controls, and additional security measures.

The application is intended for peer support and discussion. It is not a substitute for professional counselling or mental health services.

## Future Improvements

- Implement a client-server architecture and API.
- Add automated unit and integration tests.
- Improve input validation and account recovery.
- Introduce configurable message retention and privacy controls.
- Add deployment packaging and release automation.
- Improve the user interface and overall accessibility.

## Author

**Makamba Tariro**

Computer Science Student