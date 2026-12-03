
package com.smartlostfound.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.User;
import javafx.scene.control.ScrollPane;
import com.smartlostfound.service.NotificationService;
import com.smartlostfound.util.NotificationAnimation;

import javafx.application.Platform;
import javafx.scene.control.ContentDisplay;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import com.smartlostfound.service.MessagingService;
import javafx.geometry.NodeOrientation;
import com.smartlostfound.util.LanguageManager;

public class Sidebar extends VBox {

    private List<Button> navigationButtons = new ArrayList<>();
    private Button activeNavigationButton;
    private boolean activeButtonPositioned = false;

    private final NotificationService notificationService =
            new NotificationService();

    private final MessagingService messagingService =
        new MessagingService();

    private ScheduledExecutorService notificationPoller;

    private Label unreadBadge;
    private Label unreadMessagesBadge;

    private int lastUnreadMessagesCount = -1;

    private int lastUnreadCount = -1;
    private boolean isBadgeAnimating = false;

    public Sidebar(String activePage, Consumer<String> onNavigate) {

        setPrefWidth(250);
        setMinWidth(250);
        setPadding(new Insets(30, 18, 20, 18));
        setSpacing(12);

        setStyle(
            "-fx-background-color: #183D32;"
        );

        setNodeOrientation(
            LanguageManager.isArabic()
                ? NodeOrientation.RIGHT_TO_LEFT
                : NodeOrientation.LEFT_TO_RIGHT
        );

        // Application logo
        Label logo = new Label(LanguageManager.get("sidebar.logo"));

        logo.setStyle(
            "-fx-text-fill: #D6AA57;" +
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI';"
        );

        Label subtitle = new Label(LanguageManager.get("sidebar.subtitle"));

        subtitle.setStyle(
            "-fx-text-fill: #AFC2B7;" +
            "-fx-font-size: 9px;" +
            "-fx-font-family: 'Segoe UI';" +
            "-fx-letter-spacing: 2px;"
        );

        VBox branding = new VBox(7, logo, subtitle);

        branding.setPadding(new Insets(5, 5, 25, 5));

        // Navigation buttons
        Button dashboardButton = createNavigationButton(
            "▦   Dashboard", "Dashboard", activePage, onNavigate
        );

        Button lostItemsButton = createNavigationButton(
            "⌕   Lost Items", "Lost Items", activePage, onNavigate
        );

        Button foundItemsButton = createNavigationButton(
            "◇   Found Items", "Found Items", activePage, onNavigate
        );

        Button savedSearchesButton = createNavigationButton(
            "⌕   Saved Searches",
            "Saved Searches",
            activePage,
            onNavigate
        );

        Button favoritesButton = createNavigationButton(
            "♡   Favorites", "Favorites", activePage, onNavigate
        );

        Button matchesButton = createNavigationButton(
            "✧   Potential Matches",
            "Potential Matches",
            activePage,
            onNavigate
        );

        Button reportButton = createNavigationButton(
            "+   Report an Item", "Report Item", activePage, onNavigate
        );

        Button claimsButton = createNavigationButton(
                "", "Claims", activePage, onNavigate
        );

        // Claims button text
        Label claimsText = new Label(
            "✓   " + LanguageManager.get("sidebar.claims")
        );

        claimsText.setStyle(
                "-fx-text-fill: #D5E0D9;" +
                "-fx-font-size: 13px;" +
                "-fx-font-family: 'Segoe UI';"
        );

        // Unread messages badge
        unreadMessagesBadge = new Label();

        unreadMessagesBadge.setAlignment(Pos.CENTER);
        unreadMessagesBadge.setMinSize(26, 22);
        unreadMessagesBadge.setPadding(new Insets(2, 6, 2, 6));

        unreadMessagesBadge.setStyle(
                "-fx-background-color: #D6AA57;" +
                "-fx-background-radius: 20;" +
                "-fx-text-fill: #183D32;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;"
        );

        unreadMessagesBadge.setVisible(false);
        unreadMessagesBadge.setManaged(false);

        Region claimsBadgeSpacer = new Region();

        HBox claimsContent = new HBox(
                claimsText,
                claimsBadgeSpacer,
                unreadMessagesBadge
        );

        claimsContent.setNodeOrientation(NodeOrientation.LEFT_TO_RIGHT);
        claimsContent.setAlignment(Pos.CENTER_LEFT);
        claimsContent.setPrefWidth(185);

        HBox.setHgrow(claimsBadgeSpacer, Priority.ALWAYS);

        claimsButton.setGraphic(claimsContent);
        claimsButton.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        claimsButton.setAlignment(Pos.CENTER_LEFT);

        Button notificationsButton = createNavigationButton(
                "", "Notifications", activePage, onNavigate
        );

        // Notification button content
        Label notificationText = new Label(
            "♧   " + LanguageManager.get("sidebar.notifications")
        );

        notificationText.setStyle(
                "-fx-text-fill: #D5E0D9;" +
                "-fx-font-size: 13px;" +
                "-fx-font-family: 'Segoe UI';"
        );

        // Badge
        unreadBadge = new Label();

        unreadBadge.setAlignment(Pos.CENTER);
        unreadBadge.setMinSize(26, 22);
        unreadBadge.setPadding(new Insets(2, 6, 2, 6));

        unreadBadge.setStyle(
                "-fx-background-color: #D6AA57;" +
                "-fx-background-radius: 20;" +
                "-fx-text-fill: #183D32;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;"
        );

        unreadBadge.setVisible(false);
        unreadBadge.setManaged(false);

        // Spacer pushes badge to the right
        Region badgeSpacer = new Region();

        HBox notificationContent = new HBox(
                notificationText,
                badgeSpacer,
                unreadBadge
        );

        notificationContent.setNodeOrientation(NodeOrientation.LEFT_TO_RIGHT);
        notificationContent.setAlignment(Pos.CENTER_LEFT);
        notificationContent.setPrefWidth(185);

        HBox.setHgrow(badgeSpacer, Priority.ALWAYS);

        notificationsButton.setGraphic(notificationContent);
        notificationsButton.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        notificationsButton.setAlignment(Pos.CENTER_LEFT);

        Button profileButton = createNavigationButton(
            "◉   My Profile", "Profile", activePage, onNavigate
        );

        Button settingsButton = createNavigationButton(
            "⚙   Settings", "Settings", activePage, onNavigate
        );

        VBox navigation = new VBox(8);

        navigation.getChildren().addAll(
            dashboardButton,
            lostItemsButton,
            foundItemsButton,
            savedSearchesButton,
            favoritesButton,
            matchesButton,
            reportButton,
            claimsButton
        );

        // Administrator-only navigation
        if (AppSession.isAdmin()) {

            Button claimsReviewButton = createNavigationButton(
                "⚖   Claims Review",
                "Claims Review",
                activePage,
                onNavigate
            );

            navigation.getChildren().add(claimsReviewButton);
        }

        navigation.getChildren().addAll(
            notificationsButton,
            profileButton,
            settingsButton
        );

        // Spacer pushes the bottom section down
        // Scrollable navigation area
        ScrollPane navigationScroll = new ScrollPane(navigation);

        // Keep navigation content in its correct language direction.
        navigation.setNodeOrientation(
            LanguageManager.isArabic()
                ? NodeOrientation.RIGHT_TO_LEFT
                : NodeOrientation.LEFT_TO_RIGHT
        );

        // Position scrollbar: left in English, right in Arabic.
        navigationScroll.setNodeOrientation(
            LanguageManager.isArabic()
                ? NodeOrientation.LEFT_TO_RIGHT
                : NodeOrientation.RIGHT_TO_LEFT
        );

        navigationScroll.getStyleClass().add("app-scroll-pane");

        navigationScroll.setFitToWidth(true);
        navigationScroll.setHbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
        );
        navigationScroll.setVbarPolicy(
            ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        navigationScroll.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-background: transparent;"
        );

        navigationScroll.setMaxHeight(Double.MAX_VALUE);

        VBox.setVgrow(navigationScroll, Priority.ALWAYS);
        // Bottom profile section
        VBox profileSection = new VBox(12);

        profileSection.setPadding(new Insets(15, 5, 5, 5));

        profileSection.setStyle(
            "-fx-border-color: #3B5C50 transparent transparent transparent;" +
            "-fx-border-width: 1px 0 0 0;"
        );

        User currentUser = AppSession.getCurrentUser();

        String displayName = currentUser != null
                ? currentUser.getFullName()
                : LanguageManager.get("sidebar.guest");

        String accountType = currentUser != null
                ? currentUser.getRole().name()
                : LanguageManager.get("sidebar.guest");

        String initials = getInitials(displayName);

        // Avatar
        Label avatar = new Label(initials);

        avatar.setMinSize(38, 38);
        avatar.setMaxSize(38, 38);

        avatar.setAlignment(Pos.CENTER);

        avatar.setStyle(
            "-fx-background-color: #D6AA57;" +
            "-fx-background-radius: 50%;" +
            "-fx-text-fill: #183D32;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;"
        );

        // User information
        Label userName = new Label(displayName);

        userName.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;"
        );

        Label userRole = new Label(accountType);

        userRole.setStyle(
            "-fx-text-fill: #AFC2B7;" +
            "-fx-font-size: 10px;"
        );

        VBox userInfo = new VBox(4, userName, userRole);

        HBox userDetails = new HBox(10, avatar, userInfo);

        userDetails.setAlignment(Pos.CENTER_LEFT);

        // Logout button
        Button logoutButton = new Button(
            "↪   " + LanguageManager.get("sidebar.signOut")
        );

        logoutButton.setMaxWidth(Double.MAX_VALUE);
        logoutButton.setPrefHeight(38);

        logoutButton.setStyle(
            "-fx-background-color: #245747;" +
            "-fx-background-radius: 7;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-cursor: hand;" +
            "-fx-alignment: CENTER_LEFT;" +
            "-fx-padding: 0 12px;"
        );

        logoutButton.setOnAction(event -> {
            AppSession.logout();
            onNavigate.accept("Logout");
        });

        profileSection.getChildren().addAll(
            userDetails,
            logoutButton
        );

        getChildren().addAll(
            branding,
            navigationScroll,
            profileSection
        );

        // Wait until JavaFX has calculated the actual viewport dimensions.
        navigationScroll.viewportBoundsProperty().addListener(
            (observable, oldBounds, newBounds) ->
                scheduleActiveButtonScroll(navigationScroll, navigation)
        );

        navigation.layoutBoundsProperty().addListener(
            (observable, oldBounds, newBounds) ->
                scheduleActiveButtonScroll(navigationScroll, navigation)
        );

        // Initial attempt after the sidebar is constructed.
        Platform.runLater(() ->
            scheduleActiveButtonScroll(navigationScroll, navigation)
        );

        // Start checking when this sidebar enters a scene.
        // Stop checking when it is removed.
        sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(this::startNotificationPolling);
            } else {
                stopNotificationPolling();
            }
        });
    }


    
    private void scheduleActiveButtonScroll(
            ScrollPane scrollPane,
            VBox navigation) {

        if (activeButtonPositioned || activeNavigationButton == null) {
            return;
        }

        Platform.runLater(() -> {

            if (activeButtonPositioned || activeNavigationButton == null) {
                return;
            }

            double contentHeight =
                    navigation.getLayoutBounds().getHeight();

            double viewportHeight =
                    scrollPane.getViewportBounds().getHeight();

            double buttonHeight =
                    activeNavigationButton.getLayoutBounds().getHeight();

            // Wait until JavaFX has completed the necessary layout.
            if (contentHeight <= 0 ||
                    viewportHeight <= 0 ||
                    buttonHeight <= 0) {
                return;
            }

            double maxScroll = contentHeight - viewportHeight;

            if (maxScroll <= 0) {
                activeButtonPositioned = true;
                return;
            }

            double buttonY =
                    activeNavigationButton.getBoundsInParent().getMinY();

            // Center the selected button in the visible area.
            double targetOffset =
                    buttonY - (viewportHeight - buttonHeight) / 2;

            targetOffset = Math.max(
                    0,
                    Math.min(maxScroll, targetOffset)
            );

            scrollPane.setVvalue(targetOffset / maxScroll);

            activeButtonPositioned = true;
        });
    }



    
    private Button createNavigationButton(
        String text,
        String page,
        String activePage,
        Consumer<String> onNavigate
    ) {

        String translationKey;

        switch (page) {
            case "Dashboard":
                translationKey = "sidebar.dashboard";
                break;

            case "Lost Items":
                translationKey = "sidebar.lostItems";
                break;

            case "Found Items":
                translationKey = "sidebar.foundItems";
                break;

            case "Saved Searches":
                translationKey = "sidebar.savedSearches";
                break;

            case "Favorites":
                translationKey = "sidebar.favorites";
                break;

            case "Potential Matches":
                translationKey = "sidebar.matches";
                break;

            case "Report Item":
                translationKey = "sidebar.report";
                break;

            case "Claims":
                translationKey = "sidebar.claims";
                break;

            case "Claims Review":
                translationKey = "sidebar.claimsReview";
                break;

            case "Notifications":
                translationKey = "sidebar.notifications";
                break;

            case "Profile":
                translationKey = "sidebar.profile";
                break;

            case "Settings":
                translationKey = "sidebar.settings";
                break;

            default:
                translationKey = page;
        }

        String icon = "";

        switch (page) {
            case "Dashboard": icon = "▦   "; break;
            case "Lost Items": icon = "⌕   "; break;
            case "Found Items": icon = "◇   "; break;
            case "Saved Searches": icon = "⌕   "; break;
            case "Favorites": icon = "♡   "; break;
            case "Potential Matches": icon = "✧   "; break;
            case "Report Item": icon = "+   "; break;
            case "Claims": icon = "✓   "; break;
            case "Claims Review": icon = "⚖   "; break;
            case "Profile": icon = "◉   "; break;
            case "Settings": icon = "⚙   "; break;
        }

        Button button = new Button(
            icon + LanguageManager.get(translationKey)
        );

        button.setNodeOrientation(
            LanguageManager.isArabic()
                ? NodeOrientation.RIGHT_TO_LEFT
                : NodeOrientation.LEFT_TO_RIGHT
        );

        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(44);
        button.setAlignment(
            LanguageManager.isArabic()
                ? Pos.CENTER_RIGHT
                : Pos.CENTER_LEFT
        );

        boolean active = page.equals(activePage);

        if (active) {
            activeNavigationButton = button;
        }

        if (active) {

            button.setStyle(
                "-fx-background-color: #245747;" +
                "-fx-background-radius: 8;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-font-family: 'Segoe UI';" +
                "-fx-font-weight: bold;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 0 14px;"
            );

        } else {

            button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-background-radius: 8;" +
                "-fx-text-fill: #D5E0D9;" +
                "-fx-font-size: 13px;" +
                "-fx-font-family: 'Segoe UI';" +
                "-fx-cursor: hand;" +
                "-fx-padding: 0 14px;"
            );

            button.setOnMouseEntered(e ->
                button.setStyle(
                    "-fx-background-color: #245747;" +
                    "-fx-background-radius: 8;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-family: 'Segoe UI';" +
                    "-fx-cursor: hand;" +
                    "-fx-padding: 0 14px;"
                )
            );

            button.setOnMouseExited(e ->
                button.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-background-radius: 8;" +
                    "-fx-text-fill: #D5E0D9;" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-family: 'Segoe UI';" +
                    "-fx-cursor: hand;" +
                    "-fx-padding: 0 14px;"
                )
            );
        }

        button.setOnAction(e -> onNavigate.accept(page));

        navigationButtons.add(button);

        return button;
    }


    private void startNotificationPolling() {

        if (notificationPoller != null
                && !notificationPoller.isShutdown()) {
            return;
        }

        notificationPoller = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(
                    runnable,
                    "notification-badge-poller"
            );
            thread.setDaemon(true);
            return thread;
        });

        notificationPoller.scheduleWithFixedDelay(
                this::refreshUnreadCount,
                0,
                10,
                TimeUnit.SECONDS
        );
    }

    private void refreshUnreadCount() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null || !currentUser.isActive()) {
            return;
        }

        // Refresh notification count
        try {

            int count = notificationService.countUnread(currentUser);

            Platform.runLater(() -> {

                if (unreadBadge.getScene() == null) {
                    return;
                }

                updateUnreadBadge(count);
            });

        } catch (Exception e) {

            System.err.println(
                    "Could not refresh notification count: "
                    + e.getMessage()
            );
        }

        // Refresh unread message count
        try {

            int count = messagingService.countUnreadMessages(currentUser);

            Platform.runLater(() -> {

                if (unreadMessagesBadge.getScene() == null) {
                    return;
                }

                updateUnreadMessagesBadge(count);
            });

        } catch (Exception e) {

            System.err.println(
                    "Could not refresh unread message count: "
                    + e.getMessage()
            );
        }
    }

    private void updateUnreadMessagesBadge(int count) {

        int unread = Math.max(0, count);

        if (unread == 0) {

            unreadMessagesBadge.setVisible(false);
            unreadMessagesBadge.setManaged(false);

            unreadMessagesBadge.setScaleX(1);
            unreadMessagesBadge.setScaleY(1);

            lastUnreadMessagesCount = 0;

            return;
        }

        unreadMessagesBadge.setText(
                unread > 99 ? "99+" : String.valueOf(unread)
        );

        unreadMessagesBadge.setManaged(true);
        unreadMessagesBadge.setVisible(true);

        if (lastUnreadMessagesCount >= 0
                && unread > lastUnreadMessagesCount) {

            NotificationAnimation.playPulse(unreadMessagesBadge);
        }

        lastUnreadMessagesCount = unread;
    }

    private void updateUnreadBadge(int count) {

        int unread = Math.max(0, count);

        if (unread == 0) {
            unreadBadge.setVisible(false);
            unreadBadge.setManaged(false);
            unreadBadge.setScaleX(1);
            unreadBadge.setScaleY(1);
            lastUnreadCount = 0;
            return;
        }

        unreadBadge.setText(unread > 99 ? "99+" : String.valueOf(unread));

        unreadBadge.setManaged(true);
        unreadBadge.setVisible(true);

        if (lastUnreadCount >= 0 && unread > lastUnreadCount) {
            NotificationAnimation.playPulse(unreadBadge);
        }

        lastUnreadCount = unread;
    }

    private void stopNotificationPolling() {

        if (notificationPoller != null) {
            notificationPoller.shutdownNow();
            notificationPoller = null;
        }
    }

    public List<Button> getNavigationButtons() {
        return navigationButtons;
    }

    private String getInitials(String name) {

        if (name == null || name.isBlank()) {
            return "U";
        }

        String[] parts = name.trim().split("\\s+");

        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }

        return (
                parts[0].substring(0, 1)
                        + parts[parts.length - 1].substring(0, 1)
        ).toUpperCase();
    }
}
