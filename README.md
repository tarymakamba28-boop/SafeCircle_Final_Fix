# SafeCircle — Bloom Edition 🌸

### Anonymous Moderated Peer-Support Chat

SafeCircle is a JavaFX desktop application designed to provide a welcoming and moderated environment where users can participate in topic-based peer-support discussions.

The application supports account registration, secure password hashing, anonymous display nicknames, persistent chat messages, moderator announcements, message moderation, and administrator-managed user accounts.

**A safe space. A supportive community.**

> SafeCircle is a peer-support community project, not a substitute for professional counselling, medical care, or emergency services.

## Features

- **User Authentication:** Account registration and login with BCrypt password hashing.
- **Discussion Rooms:** Five dedicated rooms covering Relationships, Family, Career, Study, and General.
- **Anonymous Chat:** Users participate using display nicknames.
- **Persistent Messaging:** Messages retain their IDs, timestamps, and room history.
- **Moderation:** Moderators can publish announcements and delete messages.
- **Role-Based Access Control:** Three roles — `MEMBER`, `MODERATOR`, and `ADMIN`.
- **User Management:** Administrators can view, check, update, and delete user accounts.
- **Administrator Setup:** One-time first-administrator setup for migrated databases.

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
![Administrator Dashboard](screenshots/admin-dashboard.png)s

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Application programming language |
| JavaFX 21 | Desktop graphical interface |
| SQLite | Local database |
| JDBC | Database connectivity |
| jBCrypt | Password hashing |
| Maven | Dependency and build management |

## Project Structure

```text
SafeCircle/
├── database/                 # Local SQLite database (not committed)
├── docs/                     # Project documentation
├── src/main/java/
│   ├── client/               # JavaFX application
│   ├── model/                # Account and User models
│   ├── repository/           # User data access
│   ├── server/               # Reserved for future server component
│   ├── service/              # Authentication and business logic
│   └── util/                 # Database initialization
├── pom.xml
└── README.md
```

## Getting Started

### Prerequisites

- JDK 25
- Apache Maven
- Git (optional, for cloning the repository)

### Installation

1. Clone the repository:

   ```bash
   git clone YOUR_REPOSITORY_URL
   ```

2. Open the project directory:

   ```bash
   cd SafeCircle
   ```

3. Start the application:

   ```bash
   mvn clean javafx:run
   ```

### Initial Administrator Setup

On a fresh database:
- The first registered account receives the `ADMIN` role.
- Subsequent registrations receive the `MEMBER` role.
- Administrators can manage accounts and assign roles.

For older databases, use the welcome-screen administrator setup option after migrating the database.

## Roles and Permissions

| Role | Permissions |
|---|---|
| `MEMBER` | Access discussion rooms and send messages |
| `MODERATOR` | Member permissions, announcements, and message moderation |
| `ADMIN` | Moderator permissions, account management, and role assignment |

## Database Migration

When updating an existing installation:

1. Back up the existing `database/safecircle.db` file.
2. Copy it into the updated project's `database/` folder.
3. Run the application to initialize the database migration.
4. Use **Set Up First Administrator** if the existing accounts were migrated as members.
5. Log in and configure moderator permissions where required.

**Important:** Never upload real SQLite database files to a public repository. They may contain account information, password hashes, and private messages.

## Testing

The following application functions have been manually tested:

- Account registration and login
- Administrator and member role recognition
- User viewing, updating, ID checking, and deletion
- Discussion room navigation
- Message sending and persistence
- Message IDs and timestamps
- Moderator announcements
- Message deletion
- Logout and restricted access to discussion rooms

Moderator login and permissions still require independent verification.

## Security and Project Scope

SafeCircle is currently a local JavaFX desktop application using SQLite for data persistence.

Although the application includes authentication, password hashing, and role-based permissions, it is not yet a production multi-user network service.

The `server/` package is reserved for a future client-server implementation. A production deployment would require trusted server-side authorization, secure account recovery, privacy controls, and operational security measures.

## Future Improvements

- Implement a client-server architecture and API.
- Add automated unit and integration tests.
- Improve input validation and account recovery.
- Introduce configurable message retention and privacy controls.
- Add deployment packaging and release automation.

## Author

**Makamba Tariro**

Computer Science Student