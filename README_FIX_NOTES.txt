SafeCircle update notes

- User list now joins users and accounts, displaying username, email and role.
- Manage Users screen shows linked account details.
- Welcome screen and terminal show the exact SQLite database path.
- First-administrator setup/check remains available when accounts exist; it still refuses promotion if an ADMIN already exists.
- Existing scroll pane and Back to Categories control are preserved.
- Private database files are not included.

Before running: back up your database/safecircle.db, copy your existing database into this project's database folder, open the folder containing pom.xml in VS Code, and run: mvn clean javafx:run

If your account still displays MEMBER, use Set Up / Check First Administrator. If it reports an administrator already exists, this database already has an ADMIN account; use that administrator account. The welcome screen displays the exact database path so you can confirm the correct file is in use.
