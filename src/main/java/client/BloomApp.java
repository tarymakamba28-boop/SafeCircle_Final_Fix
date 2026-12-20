package client;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;

import model.User;
import model.Account;
import service.UserService;
import util.Database;

public class BloomApp extends Application {

    private static final String PURPLE = "#70469A";
    private static final String BACKGROUND = "#F7F0FF";
    private static final String TEXT_COLOR = "#80658F";

    private static final String CHAT_DATABASE_URL =
        "jdbc:sqlite:database/safecircle.db";

    private static final DateTimeFormatter TIME_FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final UserService userService = new UserService();

    @Override
    public void start(Stage stage) {
        Database.initialize();
        initializeChatTable();
        stage.setTitle("SafeCircle - Bloom Edition");
        showWelcome(stage);
        stage.show();
    }

    // --------------------------------------------------
    // REUSABLE DESIGN AND ALERT METHODS
    // --------------------------------------------------

    private Label createTitle(String text) {
        Label label = new Label(text);
        label.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + PURPLE + ";"
        );
        return label;
    }

    private Label createSubtitle(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: " + TEXT_COLOR + ";"
        );
        return label;
    }

    private Button createButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(300);
        button.setStyle(
            "-fx-background-color: " + PURPLE + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 11 20 11 20;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;"
        );
        return button;
    }

    private TextField createTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setMaxWidth(320);
        field.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #DCC9EF;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 11;"
        );
        return field;
    }

    private PasswordField createPasswordField(String prompt) {
        PasswordField field = new PasswordField();
        field.setPromptText(prompt);
        field.setMaxWidth(320);
        field.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #DCC9EF;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 11;"
        );
        return field;
    }

    private VBox createLayout(int spacing) {
        VBox layout = new VBox(spacing);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        layout.setStyle(
            "-fx-background-color: " + BACKGROUND + ";"
        );
        return layout;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private Optional<String> askForText(
            String title, String header, String prompt) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }

    // --------------------------------------------------
    // CHAT DATABASE
    // --------------------------------------------------

    private Connection connectToChatDatabase() throws SQLException {
        return DriverManager.getConnection(CHAT_DATABASE_URL);
    }

    private void initializeChatTable() {
        String sql =
            "CREATE TABLE IF NOT EXISTS chat_messages (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "room TEXT NOT NULL, " +
            "nickname TEXT NOT NULL, " +
            "message TEXT NOT NULL, " +
            "created_at TEXT NOT NULL, " +
            "is_announcement INTEGER NOT NULL DEFAULT 0" +
            ")";

        try (Connection connection = connectToChatDatabase();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException ex) {
            showAlert(
                "Chat database error",
                "Could not prepare chat storage: " + ex.getMessage()
            );
        }
    }

    private boolean saveChatMessage(
            String room,
            String nickname,
            String message,
            boolean announcement) {

        String sql =
            "INSERT INTO chat_messages " +
            "(room, nickname, message, created_at, is_announcement) " +
            "VALUES (?, ?, ?, ?, ?)";

        String timestamp = LocalDateTime.now().format(TIME_FORMAT);

        try (Connection connection = connectToChatDatabase();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, room);
            statement.setString(2, nickname);
            statement.setString(3, message);
            statement.setString(4, timestamp);
            statement.setInt(5, announcement ? 1 : 0);

            return statement.executeUpdate() > 0;

        } catch (SQLException ex) {
            showAlert(
                "Message error",
                "Could not save the message: " + ex.getMessage()
            );
            return false;
        }
    }

    private void loadChatMessages(String room, TextArea messagesArea) {
        String sql =
            "SELECT id, nickname, message, created_at, is_announcement " +
            "FROM chat_messages WHERE room = ? ORDER BY id ASC";

        StringBuilder output = new StringBuilder();

        try (Connection connection = connectToChatDatabase();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, room);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    int id = result.getInt("id");
                    String nickname = result.getString("nickname");
                    String message = result.getString("message");
                    String timestamp = result.getString("created_at");
                    boolean announcement =
                        result.getInt("is_announcement") == 1;

                    if (announcement) {
                        output.append("★ ANNOUNCEMENT ★\n");
                    }

                    output.append("[Message ID: ")
                        .append(id)
                        .append("] ")
                        .append(timestamp)
                        .append("\n")
                        .append(nickname)
                        .append(": ")
                        .append(message)
                        .append("\n\n");
                }
            }

            if (output.length() == 0) {
                messagesArea.setText(
                    "No messages yet. Be the first to share."
                );
            } else {
                messagesArea.setText(output.toString());
                messagesArea.positionCaret(messagesArea.getLength());
            }

        } catch (SQLException ex) {
            showAlert(
                "Chat loading error",
                "Could not load messages: " + ex.getMessage()
            );
        }
    }

    private boolean deleteChatMessage(String room, int messageId) {
        String sql =
            "DELETE FROM chat_messages WHERE room = ? AND id = ?";

        try (Connection connection = connectToChatDatabase();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, room);
            statement.setInt(2, messageId);

            return statement.executeUpdate() > 0;

        } catch (SQLException ex) {
            showAlert(
                "Delete error",
                "Could not delete the message: " + ex.getMessage()
            );
            return false;
        }
    }

    // --------------------------------------------------
    // WELCOME SCREEN
    // --------------------------------------------------

    private void showWelcome(Stage stage) {
        Label title = createTitle("Welcome to SafeCircle");
        Label subtitle = createSubtitle(
            "A safe space. A supportive community."
        );
        Label disclaimer = createSubtitle(
            "A supportive peer community, not professional counselling."
        );

        Button registerButton = createButton("Create Account");
        Button loginButton = createButton("Log In");
        Button adminSetupButton = createButton("Set Up / Check First Administrator");
        Label databaseInfo = createSubtitle("Database: " + Database.getDatabaseLocation());

        registerButton.setOnAction(e -> showRegistration(stage));
        loginButton.setOnAction(e -> showLogin(stage));
        adminSetupButton.setOnAction(e -> showAdminSetup(stage));

        VBox layout = createLayout(22);
        layout.getChildren().addAll(title, subtitle, registerButton, loginButton);
        // The setup action is safe to display: the service only promotes an
        // account when this database has no administrator yet.
        if (userService.hasAccounts()) {
            layout.getChildren().add(adminSetupButton);
        }
        layout.getChildren().addAll(disclaimer, databaseInfo);

        stage.setScene(new Scene(layout, 800, 550));
    }

    // --------------------------------------------------
    // ONE-TIME FIRST ADMINISTRATOR SETUP
    // --------------------------------------------------

    private void showAdminSetup(Stage stage) {
        Label title = createTitle("First Administrator Setup");
        Label note = createSubtitle(
            "One-time setup for an existing account. Enter that account's username and password."
        );
        TextField usernameField = createTextField("Existing username");
        PasswordField passwordField = createPasswordField("Existing account password");
        Label message = createSubtitle("");
        Button setupButton = createButton("Make This Account Administrator");
        Button backButton = createButton("Back");

        setupButton.setOnAction(e -> {
            String result = userService.setupFirstAdministrator(
                usernameField.getText().trim(), passwordField.getText()
            );
            message.setText(result);
            if (result.startsWith("Administrator account configured")) {
                passwordField.clear();
                showAlert("Administrator configured", result);
                showWelcome(stage);
            }
        });
        backButton.setOnAction(e -> showWelcome(stage));

        VBox layout = createLayout(16);
        layout.getChildren().addAll(
            title, note, usernameField, passwordField,
            setupButton, message, backButton
        );
        stage.setScene(new Scene(layout, 800, 600));
    }

    // --------------------------------------------------
    // REGISTRATION
    // --------------------------------------------------

    private void showRegistration(Stage stage) {
        Label title = createTitle("Create Your Account");

        TextField usernameField =
            createTextField("Enter your username");
        TextField emailField =
            createTextField("Enter your email");
        PasswordField passwordField =
            createPasswordField("Create a password");
        PasswordField confirmPasswordField =
            createPasswordField("Confirm your password");

        Button registerButton = createButton("Create Account");
        Button backButton = createButton("Back");
        Label message = createSubtitle("");

        registerButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            if (username.isEmpty() || email.isEmpty()
                    || password.isEmpty() || confirmPassword.isEmpty()) {
                message.setText("Please fill in all fields.");
            } else if (!email.matches(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                message.setText("Please enter a valid email.");
            } else if (password.length() < 8) {
                message.setText(
                    "Password must be at least 8 characters."
                );
            } else if (!password.equals(confirmPassword)) {
                message.setText("Passwords do not match.");
            } else {
                String result = userService.registerUser(
                    username, email, password
                );
                message.setText(result);
            }
        });

        backButton.setOnAction(e -> showWelcome(stage));

        VBox layout = createLayout(15);
        layout.getChildren().addAll(
            title,
            usernameField,
            emailField,
            passwordField,
            confirmPasswordField,
            registerButton,
            message,
            backButton
        );

        stage.setScene(new Scene(layout, 800, 600));
    }

    // --------------------------------------------------
    // LOGIN
    // --------------------------------------------------

    private void showLogin(Stage stage) {
        Label title = createTitle("Welcome Back");

        TextField usernameField =
            createTextField("Enter your username");
        PasswordField passwordField =
            createPasswordField("Enter your password");

        Button loginButton = createButton("Log In");
        Button backButton = createButton("Back");
        Label message = createSubtitle("");

        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                message.setText(
                    "Please enter your username and password."
                );
            } else if (userService.authenticateUser(username, password) != null) {
                passwordField.clear();
                showCategories(stage);
            } else {
                message.setText("Incorrect username or password.");
            }
        });

        backButton.setOnAction(e -> showWelcome(stage));

        VBox layout = createLayout(18);
        layout.getChildren().addAll(
            title, usernameField, passwordField,
            loginButton, message, backButton
        );

        stage.setScene(new Scene(layout, 800, 550));
    }

    // --------------------------------------------------
    // CATEGORIES
    // --------------------------------------------------

    private void showCategories(Stage stage) {
        Account account = userService.getCurrentAccount();
        if (account == null) {
            showWelcome(stage);
            return;
        }

        Label title = createTitle("Choose Your SafeCircle Space");
        Label subtitle = createSubtitle(
            "Welcome, " + account.getUsername() + " (" + account.getRole() + ")."
        );
        Label guidance = createSubtitle(
            "Choose a topic you'd like to talk about."
        );

        Button relationshipsButton = createButton("Relationships");
        Button familyButton = createButton("Family");
        Button careerButton = createButton("Career");
        Button studyButton = createButton("Study");
        Button generalButton = createButton("General");
        Button manageUsersButton = createButton("Manage Users");
        Button logoutButton = createButton("Log Out");

        relationshipsButton.setOnAction(e -> showRoom(stage, "Relationships"));
        familyButton.setOnAction(e -> showRoom(stage, "Family"));
        careerButton.setOnAction(e -> showRoom(stage, "Career"));
        studyButton.setOnAction(e -> showRoom(stage, "Study"));
        generalButton.setOnAction(e -> showRoom(stage, "General"));
        manageUsersButton.setOnAction(e -> showManageUsers(stage));
        logoutButton.setOnAction(e -> {
            userService.logout();
            showWelcome(stage);
        });

        VBox layout = createLayout(15);
        layout.getChildren().addAll(
            title, subtitle, guidance,
            relationshipsButton, familyButton,
            careerButton, studyButton, generalButton
        );
        if (userService.isAdmin()) {
            layout.getChildren().add(manageUsersButton);
        }
        layout.getChildren().add(logoutButton);

        stage.setScene(new Scene(layout, 800, 680));
    }

    // USER MANAGEMENT: CREATE, READ, CHECK, UPDATE, DELETE
    // --------------------------------------------------

    private void showManageUsers(Stage stage) {
        if (!userService.isAdmin()) {
            showAlert("Access denied", "Only administrators can manage user accounts.");
            showCategories(stage);
            return;
        }

        Label title = createTitle("Manage Users");
        Label subtitle = createSubtitle(
            "Create, view, check, update and delete community members."
        );

        TextField idField = createTextField("User ID");
        TextField nameField = createTextField("Full name");
        TextField genderField = createTextField("Gender");
        TextField birthdayField = createTextField("Birthday (YYYY-MM-DD)");
        TextField phoneField = createTextField("Phone number");
        TextField accountUsernameField =
            createTextField("Account username for role change");

        Button addButton = createButton("Add User");
        Button viewButton = createButton("View Users / Refresh List");
        Button checkButton = createButton("Check User ID");
        Button updateButton = createButton("Update User");
        Button deleteButton = createButton("Delete User");
        Button updateRoleButton = createButton("Update Account Role");
        Button backButton = createButton("Back to Categories");

        ComboBox<String> roleChoice = new ComboBox<>();
        roleChoice.getItems().addAll("MEMBER", "MODERATOR", "ADMIN");
        roleChoice.setValue("MEMBER");
        roleChoice.setMaxWidth(320);

        TextArea usersArea = new TextArea();
        usersArea.setPromptText("Registered users will appear here...");
        usersArea.setEditable(false);
        usersArea.setWrapText(true);
        usersArea.setPrefRowCount(9);
        usersArea.setPrefHeight(210);
        usersArea.setMaxWidth(620);

        // Load the list in a single place so the button and initial screen
        // always display the same result and give a useful empty-state message.
        Runnable refreshUsers = () -> {
            try {
                var users = userService.getAllUsers();
                if (users == null || users.isEmpty()) {
                    usersArea.setText(
                        "No user profiles were found in this database.\n"
                        + "Database: " + Database.getDatabaseLocation() + "\n"
                        + "Check that this is the same database file used by your earlier SafeCircle version."
                    );
                    return;
                }

                StringBuilder output = new StringBuilder();
                output.append("REGISTERED USERS: ")
                    .append(users.size()).append("\n\n");

                for (User user : users) {
                    output.append("ID: ").append(user.getId())
                        .append("\nName: ").append(nullToDisplay(user.getName()))
                        .append("\nUsername: ").append(nullToDisplay(user.getUsername()))
                        .append("\nEmail: ").append(nullToDisplay(user.getEmail()))
                        .append("\nRole: ").append(nullToDisplay(user.getRole()))
                        .append("\nGender: ").append(nullToDisplay(user.getGender()))
                        .append("\nBirthday: ").append(nullToDisplay(user.getBirthday()))
                        .append("\nPhone: ").append(nullToDisplay(user.getPhone()))
                        .append("\n----------------------------------------\n\n");
                }

                usersArea.setText(output.toString());
                usersArea.positionCaret(0);
            } catch (Exception ex) {
                usersArea.setText(
                    "Could not display users: " + ex.getMessage()
                );
                ex.printStackTrace();
            }
        };

        addButton.setOnAction(e -> {
            if (nameField.getText().trim().isEmpty()) {
                showAlert("Missing information", "Please enter a name.");
                return;
            }

            User user = new User();
            user.setName(nameField.getText().trim());
            user.setGender(genderField.getText().trim());
            user.setBirthday(birthdayField.getText().trim());
            user.setPhone(phoneField.getText().trim());

            if (userService.addUser(user)) {
                showAlert("Success", "User added successfully!");
                nameField.clear();
                genderField.clear();
                birthdayField.clear();
                phoneField.clear();
                refreshUsers.run();
            } else {
                showAlert("Error", "Could not add user. Check the Terminal for details.");
            }
        });

        viewButton.setOnAction(e -> refreshUsers.run());

        checkButton.setOnAction(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                if (userService.userExists(id)) {
                    showAlert("User found", "A user with ID " + id + " exists.");
                } else {
                    showAlert("Not found", "No user has ID " + id + ".");
                }
            } catch (NumberFormatException ex) {
                showAlert("Invalid ID", "Enter a valid numeric user ID.");
            }
        });

        updateButton.setOnAction(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                if (nameField.getText().trim().isEmpty()) {
                    showAlert("Missing information", "Please enter a name.");
                    return;
                }

                User user = new User();
                user.setId(id);
                user.setName(nameField.getText().trim());
                user.setGender(genderField.getText().trim());
                user.setBirthday(birthdayField.getText().trim());
                user.setPhone(phoneField.getText().trim());

                if (userService.updateUser(user)) {
                    showAlert("Success", "User updated successfully!");
                    refreshUsers.run();
                } else {
                    showAlert("Not updated", "No matching user was updated.");
                }
            } catch (NumberFormatException ex) {
                showAlert("Invalid ID", "Enter a valid numeric user ID.");
            }
        });

        deleteButton.setOnAction(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                if (userService.deleteUser(id)) {
                    showAlert("Success", "User profile deleted.");
                    refreshUsers.run();
                } else {
                    showAlert("Not deleted", "No matching user was deleted.");
                }
            } catch (NumberFormatException ex) {
                showAlert("Invalid ID", "Enter a valid user ID.");
            }
        });

        updateRoleButton.setOnAction(e -> {
            String targetUsername = accountUsernameField.getText().trim();
            String selectedRole = roleChoice.getValue();
            if (targetUsername.isEmpty()) {
                showAlert("Missing username", "Enter the account username.");
                return;
            }
            if (userService.updateAccountRole(targetUsername, selectedRole)) {
                showAlert("Role updated",
                    targetUsername + " now has the " + selectedRole + " role.");
                accountUsernameField.clear();
            } else {
                showAlert("Role not updated",
                    "Check the username and permissions. The last administrator cannot be demoted.");
            }
        });

        backButton.setOnAction(e -> showCategories(stage));

        VBox content = new VBox(12);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(20));
        content.getChildren().addAll(
            title, subtitle,
            // Keep the user list near the top so it is visible immediately.
            viewButton, usersArea,
            idField, nameField, genderField, birthdayField, phoneField,
            addButton, checkButton, updateButton, deleteButton,
            accountUsernameField, roleChoice, updateRoleButton
        );
        content.setStyle("-fx-background-color: " + BACKGROUND + ";");

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(
            "-fx-background: " + BACKGROUND + ";"
            + "-fx-background-color: " + BACKGROUND + ";"
        );
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        // Keep Back visible at the top even when the page is scrolled.
        VBox page = new VBox(10, backButton, scrollPane);
        page.setPadding(new Insets(12));
        page.setStyle("-fx-background-color: " + BACKGROUND + ";");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        stage.setScene(new Scene(page, 850, 700));
        refreshUsers.run();
    }

    private String nullToDisplay(String value) {
        return value == null || value.isBlank() ? "Not provided" : value;
    }

    // --------------------------------------------------
    // DISCUSSION ROOM: NICKNAMES, TIMESTAMPS, SAVED MESSAGES
    // --------------------------------------------------

    private void showRoom(Stage stage, String category) {
        Optional<String> nicknameResult = askForText(
            "Anonymous Identity",
            "Choose an anonymous nickname",
            "Nickname:"
        );

        if (!nicknameResult.isPresent()) {
            return;
        }

        String nickname = nicknameResult.get().trim();

        if (nickname.isEmpty()) {
            showAlert("Nickname required", "Please choose a nickname.");
            return;
        }

        if (nickname.length() > 20) {
            showAlert(
                "Nickname too long",
                "Please use 20 characters or fewer."
            );
            return;
        }

        Label title = createTitle(category + " Discussion Room");
        Label subtitle = createSubtitle(
            "You are participating as " + nickname + "."
        );
        Label disclaimer = createSubtitle(
            "A supportive peer community, not professional counselling."
        );

        TextArea messagesArea = new TextArea();
        messagesArea.setEditable(false);
        messagesArea.setWrapText(true);
        messagesArea.setPrefHeight(280);
        messagesArea.setMaxWidth(600);

        loadChatMessages(category, messagesArea);

        TextField messageField =
            createTextField("Write your message here...");

        Button sendButton = createButton("Send Message");
        Button moderatorButton = createButton("Moderator Tools");
        Button backButton = createButton("Back to Categories");

        sendButton.setOnAction(e -> {
            String message = messageField.getText().trim();

            if (message.isEmpty()) {
                return;
            }

            if (saveChatMessage(category, nickname, message, false)) {
                messageField.clear();
                loadChatMessages(category, messagesArea);
            }
        });

        messageField.setOnAction(e -> sendButton.fire());

        moderatorButton.setOnAction(e ->
            verifyModerator(stage, category, messagesArea)
        );

        backButton.setOnAction(e -> showCategories(stage));

        VBox layout = createLayout(14);
        layout.getChildren().addAll(
            title, subtitle, disclaimer,
            messagesArea, messageField, sendButton
        );
        if (userService.canModerate()) {
            layout.getChildren().add(moderatorButton);
        }
        layout.getChildren().add(backButton);

        stage.setScene(new Scene(layout, 900, 700));
    }

    // --------------------------------------------------
    // MODERATOR ACCESS AND TOOLS
    // --------------------------------------------------

    private void verifyModerator(
            Stage stage, String category, TextArea messagesArea) {

        if (!userService.canModerate()) {
            showAlert("Access denied",
                "Moderator or administrator permission is required.");
            return;
        }
        showModeratorTools(stage, category, messagesArea);
    }

    private void showModeratorTools(
            Stage stage, String category, TextArea messagesArea) {

        if (!userService.canModerate()) {
            showAlert("Access denied", "Moderator permission is required.");
            return;
        }

        Optional<String> actionResult = askForText(
            "Moderator Tools",
            "Choose an action",
            "Type ANNOUNCE or DELETE:"
        );

        if (!actionResult.isPresent()) {
            return;
        }

        String action = actionResult.get().trim().toUpperCase();

        if ("ANNOUNCE".equals(action)) {
            postAnnouncement(category, messagesArea);
        } else if ("DELETE".equals(action)) {
            deleteRoomMessage(category, messagesArea);
        } else {
            showAlert(
                "Unknown action",
                "Please enter ANNOUNCE or DELETE."
            );
        }
    }

    private void postAnnouncement(
            String category, TextArea messagesArea) {

        if (!userService.canModerate()) {
            showAlert("Access denied", "Moderator permission is required.");
            return;
        }

        Optional<String> announcementResult = askForText(
            "New Announcement",
            "Post a room announcement",
            "Announcement:"
        );

        if (!announcementResult.isPresent()) {
            return;
        }

        String announcement = announcementResult.get().trim();

        if (announcement.isEmpty()) {
            showAlert(
                "Empty announcement",
                "Please enter announcement text."
            );
            return;
        }

        if (saveChatMessage(
                category, "MODERATOR", announcement, true)) {

            showAlert("Success", "Announcement posted.");
            loadChatMessages(category, messagesArea);
        }
    }

    private void deleteRoomMessage(
            String category, TextArea messagesArea) {

        if (!userService.canModerate()) {
            showAlert("Access denied", "Moderator permission is required.");
            return;
        }

        Optional<String> idResult = askForText(
            "Delete Message",
            "Remove an inappropriate message",
            "Enter the Message ID shown in the chat:"
        );

        if (!idResult.isPresent()) {
            return;
        }

        try {
            int messageId = Integer.parseInt(idResult.get().trim());

            if (deleteChatMessage(category, messageId)) {
                showAlert("Success", "Message deleted.");
                loadChatMessages(category, messagesArea);
            } else {
                showAlert(
                    "Not found",
                    "No message with that ID exists in this room."
                );
            }

        } catch (NumberFormatException ex) {
            showAlert(
                "Invalid ID",
                "Please enter a numeric message ID."
            );
        }
    }

    // --------------------------------------------------
    // MAIN METHOD
    // --------------------------------------------------

    public static void main(String[] args) {
        launch(args);
    }
}
