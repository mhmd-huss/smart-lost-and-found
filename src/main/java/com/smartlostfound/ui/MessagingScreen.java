
package com.smartlostfound.ui;

import java.time.format.DateTimeFormatter;
import java.util.List;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.Conversation;
import com.smartlostfound.model.Message;
import com.smartlostfound.model.User;
import com.smartlostfound.service.MessagingService;
import com.smartlostfound.util.KeyboardNavigation;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MessagingScreen {

    private final Stage stage;
    private final int claimId;

    private final MessagingService messagingService =
            new MessagingService();

    private final User currentUser = AppSession.getCurrentUser();

    private BorderPane root;
    private VBox messagesContainer;
    private ScrollPane messagesScroll;
    private TextArea messageInput;
    private Button sendButton;
    private Label conversationStatus;

    private int conversationId = -1;

    private final DateTimeFormatter timeFormatter =
            DateTimeFormatter.ofPattern("MMM d, yyyy  h:mm a");

    public MessagingScreen(Stage stage, int claimId) {

        this.stage = stage;
        this.claimId = claimId;

        createUI();
        loadConversation();
    }

    // =========================================
    // CREATE UI
    // =========================================

    private void createUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F3EC;");

        Sidebar sidebar = new Sidebar(
                "Claims",
                page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        VBox content = new VBox(20);
        content.setPadding(new Insets(30, 35, 30, 35));

        // Header
        Label title = new Label("Private Messages");

        title.setStyle(
                "-fx-font-size: 27px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
                "Communicate privately about your approved claim."
        );

        subtitle.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #78877F;"
        );

        Button backButton = new Button("←  Back to Claims");

        backButton.setStyle(
                "-fx-background-color: #EAF1EC;" +
                "-fx-text-fill: #245747;" +
                "-fx-background-radius: 7;" +
                "-fx-padding: 9 14;" +
                "-fx-cursor: hand;"
        );

        backButton.setOnAction(e -> openClaimsScreen());

        HBox header = new HBox(
                15,
                new VBox(6, title, subtitle),
                backButton
        );

        header.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(header.getChildren().get(0), Priority.ALWAYS);

        // Conversation status
        conversationStatus = new Label("Loading conversation...");

        conversationStatus.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #78877F;"
        );

        // Messages container
        messagesContainer = new VBox(14);
        messagesContainer.setPadding(new Insets(18));

        messagesScroll = new ScrollPane(messagesContainer);
        messagesScroll.setFitToWidth(true);
        messagesScroll.setStyle(
                "-fx-background: white;" +
                "-fx-background-color: white;" +
                "-fx-border-color: #E5EAE5;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;"
        );

        VBox.setVgrow(messagesScroll, Priority.ALWAYS);

        // Message input
        messageInput = new TextArea();
        messageInput.setPromptText("Write your message...");
        messageInput.setWrapText(true);
        messageInput.setPrefRowCount(2);
        messageInput.setMaxHeight(90);
        messageInput.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: #DCE4DD;" +
                "-fx-border-radius: 7;" +
                "-fx-background-radius: 7;" +
                "-fx-font-size: 12px;"
        );

        sendButton = new Button("Send");

        sendButton.setPrefHeight(45);
        sendButton.setPrefWidth(95);

        sendButton.setStyle(
                "-fx-background-color: #183D32;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;"
        );

        sendButton.setDisable(true);
        sendButton.setOnAction(e -> sendMessage());

        HBox inputArea = new HBox(12, messageInput, sendButton);
        inputArea.setAlignment(Pos.CENTER);
        HBox.setHgrow(messageInput, Priority.ALWAYS);

        content.getChildren().addAll(
                header,
                conversationStatus,
                messagesScroll,
                inputArea
        );

        root.setCenter(content);

        KeyboardNavigation.enable(
                root,
                List.copyOf(sidebar.getNavigationButtons())
        );
    }

    // =========================================
    // LOAD CONVERSATION
    // =========================================

    private void loadConversation() {

        if (currentUser == null) {
            showError("Session Error", "Please log in again.");
            return;
        }

        Task<Conversation> task = new Task<>() {

            @Override
            protected Conversation call() throws Exception {

                return messagingService.getOrCreateConversation(
                        claimId,
                        currentUser
                );
            }
        };

        task.setOnSucceeded(event -> {

            Conversation conversation = task.getValue();

            conversationId = conversation.getId();

            conversationStatus.setText(
                    "Conversation for Claim #" + claimId
            );

            sendButton.setDisable(false);

            loadMessages();
        });

        task.setOnFailed(event -> {

            sendButton.setDisable(true);

            conversationStatus.setText(
                    "Conversation unavailable."
            );

            showError(
                    "Messaging Unavailable",
                    getErrorMessage(task.getException())
            );
        });

        Thread thread = new Thread(task, "conversation-loader");
        thread.setDaemon(true);
        thread.start();
    }

    // =========================================
    // LOAD MESSAGES
    // =========================================

    private void loadMessages() {

        if (conversationId <= 0) {
            return;
        }

        Task<List<Message>> task = new Task<>() {

            @Override
            protected List<Message> call() throws Exception {

                List<Message> messages = messagingService.getMessages(
                        conversationId,
                        currentUser
                );

                messagingService.markMessagesAsRead(
                        conversationId,
                        currentUser
                );

                return messages;
            }
        };

        task.setOnSucceeded(event -> {

            displayMessages(task.getValue());

        });

        task.setOnFailed(event -> {

            showError(
                    "Messages Error",
                    getErrorMessage(task.getException())
            );
        });

        Thread thread = new Thread(task, "messages-loader");
        thread.setDaemon(true);
        thread.start();
    }

    // =========================================
    // DISPLAY MESSAGES
    // =========================================

    private void displayMessages(List<Message> messages) {

        messagesContainer.getChildren().clear();

        if (messages.isEmpty()) {

            Label emptyLabel = new Label(
                    "No messages yet. Start the conversation!"
            );

            emptyLabel.setStyle(
                    "-fx-text-fill: #78877F;" +
                    "-fx-font-size: 13px;" +
                    "-fx-padding: 25px;"
            );

            messagesContainer.getChildren().add(emptyLabel);

        } else {

            for (Message message : messages) {
                messagesContainer.getChildren().add(
                        createMessageBubble(message)
                );
            }
        }

        messagesScroll.setVvalue(1.0);
    }

    // =========================================
    // CREATE MESSAGE BUBBLE
    // =========================================

    private HBox createMessageBubble(Message message) {

        boolean isMine =
                message.getSenderId() == currentUser.getId();

        Label senderLabel = new Label(
                isMine ? "You" : "Other participant"
        );

        senderLabel.setStyle(
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #78877F;"
        );

        Label messageText = new Label(message.getMessageText());

        messageText.setWrapText(true);
        messageText.setMaxWidth(430);

        messageText.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #26352E;"
        );

        String sentTime = message.getSentAt() == null
                ? ""
                : message.getSentAt().format(timeFormatter);

        Label timeLabel = new Label(sentTime);

        timeLabel.setStyle(
                "-fx-font-size: 9px;" +
                "-fx-text-fill: #78877F;"
        );

        VBox bubble = new VBox(
                7,
                senderLabel,
                messageText,
                timeLabel
        );

        bubble.setMaxWidth(490);
        bubble.setPadding(new Insets(12, 15, 12, 15));

        bubble.setStyle(
                isMine
                        ? "-fx-background-color: #EAF1EC;" +
                          "-fx-background-radius: 12;"
                        : "-fx-background-color: white;" +
                          "-fx-border-color: #E5EAE5;" +
                          "-fx-border-radius: 12;" +
                          "-fx-background-radius: 12;"
        );

        HBox wrapper = new HBox(bubble);

        wrapper.setAlignment(
                isMine
                        ? Pos.CENTER_RIGHT
                        : Pos.CENTER_LEFT
        );

        return wrapper;
    }

    // =========================================
    // SEND MESSAGE
    // =========================================

    private void sendMessage() {

        String text = messageInput.getText();

        if (text == null || text.isBlank()) {
            return;
        }

        if (text.trim().length() > 2000) {

            showError(
                    "Message Too Long",
                    "Messages cannot exceed 2000 characters."
            );

            return;
        }

        String messageText = text.trim();

        sendButton.setDisable(true);
        messageInput.setDisable(true);

        Task<Integer> task = new Task<>() {

            @Override
            protected Integer call() throws Exception {

                return messagingService.sendMessage(
                        conversationId,
                        messageText,
                        currentUser
                );
            }
        };

        task.setOnSucceeded(event -> {

            messageInput.clear();
            messageInput.setDisable(false);
            sendButton.setDisable(false);

            loadMessages();
        });

        task.setOnFailed(event -> {

            messageInput.setDisable(false);
            sendButton.setDisable(false);

            showError(
                    "Message Not Sent",
                    getErrorMessage(task.getException())
            );
        });

        Thread thread = new Thread(task, "message-sender");
        thread.setDaemon(true);
        thread.start();
    }

    // =========================================
    // NAVIGATION
    // =========================================

    private void openClaimsScreen() {

        ClaimsScreen claimsScreen = new ClaimsScreen(stage);

        stage.getScene().setRoot(claimsScreen.getView());
    }

    private void handleNavigation(String page) {

        switch (page) {

            case "Claims":
                openClaimsScreen();
                break;

            case "Dashboard":
                DashboardScreen dashboard =
                        new DashboardScreen(stage);

                stage.getScene().setRoot(dashboard.getView());
                break;

            case "Lost Items":
                LostItemsScreen lostItems =
                        new LostItemsScreen(stage);

                stage.getScene().setRoot(lostItems.getView());
                break;

            case "Found Items":
                FoundItemsScreen foundItems =
                        new FoundItemsScreen(stage);

                stage.getScene().setRoot(foundItems.getView());
                break;

            case "Report Item":
                ReportItemScreen report =
                        new ReportItemScreen(stage);

                stage.getScene().setRoot(report.getView());
                break;

            case "Notifications":
                NotificationsScreen notifications =
                        new NotificationsScreen(stage);

                stage.getScene().setRoot(notifications.getView());
                break;

            case "Profile":
                ProfileScreen profile =
                        new ProfileScreen(stage);

                stage.getScene().setRoot(profile.getView());
                break;

            case "Settings":
                SettingsScreen settings =
                        new SettingsScreen(stage);

                stage.getScene().setRoot(settings.getView());
                break;

            case "Logout":
                AppSession.logout();

                LoginScreen login = new LoginScreen(stage);

                stage.getScene().setRoot(login.getView());
                break;
        }
    }

    // =========================================
    // ALERTS
    // =========================================

    private String getErrorMessage(Throwable error) {

        if (error == null || error.getMessage() == null) {
            return "An unexpected error occurred.";
        }

        return error.getMessage();
    }

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    public BorderPane getView() {
        return root;
    }
}
