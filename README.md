# SafeCircle — Bloom Edition

**Anonymous Moderated Peer-Support Chat**

SafeCircle is a JavaFX desktop application that provides topic-based peer-support discussion rooms. It supports account registration and login, anonymous nicknames in chat rooms, saved messages, moderator announcements, message moderation, and administrator-managed user profiles.

> SafeCircle is a peer-support community project, not a substitute for professional counselling, medical care, or emergency services.

## Features

- Account registration and login
- BCrypt password hashing
- SQLite persistence through JDBC
- Five discussion rooms: Relationships, Family, Career, Study, and General
- Anonymous display nicknames
- Message IDs and timestamps
- Moderator announcements and message deletion
- Role-based permissions: `MEMBER`, `MODERATOR`, and `ADMIN`
- Administrator-only user management
- One-time administrator setup for databases created before role-based access
- User profile create, read, check, update, and delete operations

## Technology stack

- Java 25
- JavaFX 21
- SQLite
- JDBC
- jBCrypt
- Maven

## Project structure

```text
SafeCircle/
├── database/                 # Local SQLite database (not committed)
├── docs/                     # Project documentation
├── src/main/java/
│   ├── client/               # JavaFX application
│   ├── model/                # Account and User models
│   ├── repository/           # User data access
│   ├── server/               # Reserved for a future server component
│   ├── service/               # Authentication and business rules
│   └── util/                 # Database initialization
├── pom.xml
└── README.md
```

## Run locally

1. Install JDK 25 and Maven.
2. Open a terminal in the project root.
3. Run:

   ```bash
   mvn clean javafx:run
   ```

4. On a brand-new database, the first account created receives the `ADMIN` role. Later registrations receive `MEMBER`.
5. An administrator can open **Manage Users** and assign `MEMBER`, `MODERATOR`, or `ADMIN` to an account.

## Existing database migration

If you are updating an older SafeCircle installation:

1. Back up your existing `database/safecircle.db` file.
2. Copy that database into the `database/` folder of this updated project.
3. Run the application. Database initialization adds the `role` column and preserves existing accounts.
4. Since older accounts are migrated as `MEMBER`, use **Set Up First Administrator** on the welcome screen.
5. Enter the username and password of the existing account that should own the project. This one-time setup promotes that account to `ADMIN`.
6. Log in normally. The administrator can then assign moderator roles.

Do not upload your real `.db` files to a public GitHub repository. They can contain email addresses, account information, password hashes, and private chat content.

## Roles and permissions

| Role | Permissions |
|---|---|
| `MEMBER` | Join rooms and send messages |
| `MODERATOR` | Member permissions, announcements, and message moderation |
| `ADMIN` | Moderator permissions, user management, and role assignment |

The application prevents the active administrator from demoting themselves and prevents the last administrator from being demoted.

## Security and scope

SafeCircle is currently a **local JavaFX desktop application**. Role checks protect the application's normal user interface and service operations, but this is not yet a production multi-user network service. The `server/` package is reserved for a future client-server implementation. For deployment to real users, authorization must also be enforced on a trusted server, with stronger operational controls, secure backups, and privacy policies.

## Future improvements

- Implement a real client-server API
- Add automated unit and integration tests
- Add stronger input validation and account recovery
- Add configurable retention and privacy controls for chat data
- Add deployment packaging and release automation

## Author

Makamba Tariro
