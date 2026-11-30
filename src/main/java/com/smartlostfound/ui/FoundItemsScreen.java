
package com.smartlostfound.ui;

import java.util.ArrayList;
import java.util.List;

import com.smartlostfound.util.KeyboardNavigation;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.enums.ItemStatus;
import com.smartlostfound.model.enums.ReportType;
import com.smartlostfound.service.ItemReportService;

import javafx.concurrent.Task;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javafx.scene.image.ImageView;
import com.smartlostfound.util.ImageLoader;
import java.util.HashSet;
import java.util.Set;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.User;
import com.smartlostfound.service.FavoriteReportService;
import javafx.scene.control.TextInputDialog;
import com.smartlostfound.model.SavedSearch;
import com.smartlostfound.model.User;
import com.smartlostfound.app.AppSession;
import com.smartlostfound.service.SavedSearchService;

public class FoundItemsScreen {

    private Stage stage;
    private BorderPane root;

    private TextField searchField;
    private ComboBox<String> categoryFilter;
    private ComboBox<String> statusFilter;

    private FlowPane itemsContainer;

    private final ItemReportService itemReportService =
            new ItemReportService();
    private final FavoriteReportService favoriteService =
            new FavoriteReportService();

    private Set<Integer> favoriteReportIds = new HashSet<>();

    private List<ItemReport> items = new ArrayList<>();
    private final SavedSearchService savedSearchService =
        new SavedSearchService();
    private SavedSearch pendingSavedSearch;

    public FoundItemsScreen(Stage stage) {
        this.stage = stage;
        createUI();
    }

    public FoundItemsScreen(Stage stage, SavedSearch savedSearch) {
        this.stage = stage;
        this.pendingSavedSearch = savedSearch;
        createUI();
    }

    private void createUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F3EC;");

        // Sidebar
        Sidebar sidebar = new Sidebar(
            "Found Items",
            page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        // Main content
        VBox content = new VBox(25);
        content.setPadding(new Insets(35, 40, 35, 40));

        // Header
        Label title = new Label("Found Items");
        title.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
            "Browse items that have been found and reported."
        );

        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #78877F;"
        );

        Button reportButton = new Button("+  Report Found Item");
        reportButton.setPrefHeight(42);
        reportButton.setStyle(
            "-fx-background-color: #183D32;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        reportButton.setOnAction(e -> {
            ReportItemScreen reportScreen = new ReportItemScreen(stage);
            stage.getScene().setRoot(reportScreen.getView());
        });

        HBox header = new HBox(
            15,
            new VBox(7, title, subtitle),
            reportButton
        );

        header.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(header.getChildren().get(0), Priority.ALWAYS);

        // Search field
        searchField = new TextField();
        searchField.setPromptText(
            "Search by item name, description, or location..."
        );
        searchField.setPrefHeight(42);
        searchField.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 7;" +
            "-fx-border-color: #DCE4DD;" +
            "-fx-border-radius: 7;" +
            "-fx-padding: 0 12px;" +
            "-fx-font-size: 12px;"
        );

        // Category filter
        categoryFilter = new ComboBox<>();
        categoryFilter.getItems().addAll(
            "All Categories",
            "Electronics",
            "Personal Belongings",
            "Documents & Accessories"
        );
        categoryFilter.setValue("All Categories");
        categoryFilter.setPrefHeight(42);

        // Status filter
        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll(
                "All Statuses",
                "Available",
                "Matched",
                "Claim Pending",
                "Returned",
                "Closed"
        );
        statusFilter.setValue("All Statuses");
        statusFilter.setPrefHeight(42);

        Button saveSearchButton = new Button("♡ Save Search");

        saveSearchButton.setPrefHeight(42);
        saveSearchButton.setStyle(
                "-fx-background-color: #EAF1EC;" +
                "-fx-text-fill: #245747;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;"
        );

        saveSearchButton.setOnAction(e -> saveCurrentSearch());

        HBox filters = new HBox(
                12,
                searchField,
                categoryFilter,
                statusFilter,
                saveSearchButton
        );

        filters.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        filters.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        // Items section title
        Label resultsTitle = new Label("Recently Found Items");
        resultsTitle.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;"
        );

        itemsContainer = new FlowPane();
        itemsContainer.setHgap(18);
        itemsContainer.setVgap(18);
        itemsContainer.setPrefWrapLength(850);

        loadFoundItems();

        // Search and filter listeners
        searchField.textProperty().addListener(
            (observable, oldValue, newValue) -> filterItems()
        );

        categoryFilter.valueProperty().addListener(
            (observable, oldValue, newValue) -> filterItems()
        );

        statusFilter.valueProperty().addListener(
            (observable, oldValue, newValue) -> filterItems()
        );

        VBox mainContent = new VBox(
            20,
            header,
            filters,
            resultsTitle,
            itemsContainer
        );

        content.getChildren().add(mainContent);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
            "-fx-background: #F5F3EC;" +
            "-fx-background-color: transparent;"
        );

        root.setCenter(scrollPane);

        // Keyboard navigation
        KeyboardNavigation.enable(
            root,
            List.copyOf(sidebar.getNavigationButtons())
        );
    }

    
    private void loadFoundItems() {

        itemsContainer.getChildren().clear();

        Label loadingLabel = new Label("Loading found reports...");

        loadingLabel.setStyle(
                "-fx-text-fill: #78877F;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 20px;"
        );

        itemsContainer.getChildren().add(loadingLabel);

        Task<List<ItemReport>> task = new Task<>() {

            @Override
            protected List<ItemReport> call() throws Exception {

                return itemReportService.findByType(ReportType.FOUND);
            }
        };

        task.setOnSucceeded(event -> {
            items = task.getValue();
            applyPendingSavedSearch();
            loadFavoriteStatuses();
        });

        task.setOnFailed(event -> {

            items.clear();
            itemsContainer.getChildren().clear();

            Label errorLabel = new Label(
                    "Could not load found reports from the database."
            );

            errorLabel.setStyle(
                    "-fx-text-fill: #B45B50;" +
                    "-fx-font-size: 13px;" +
                    "-fx-padding: 20px;"
            );

            itemsContainer.getChildren().add(errorLabel);

            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task, "found-items-loader");
        thread.setDaemon(true);
        thread.start();
    }


    
    private void filterItems() {

        itemsContainer.getChildren().clear();

        String searchText = searchField.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        String selectedCategory = categoryFilter.getValue();
        String selectedStatus = statusFilter.getValue();

        int resultCount = 0;

        for (ItemReport item : items) {

            String title = safeText(item.getTitle());
            String description = safeText(item.getDescription());
            String location = safeText(item.getLocation());
            String color = safeText(item.getColor());
            String brand = safeText(item.getBrand());
            String features = safeText(item.getDistinguishingFeatures());

            String category = item.getCategory() == null
                    ? "Uncategorized"
                    : item.getCategory().getName();

            String status = formatStatus(item.getStatus());

            boolean matchesSearch =
                    title.toLowerCase(Locale.ROOT).contains(searchText)
                    || description.toLowerCase(Locale.ROOT).contains(searchText)
                    || location.toLowerCase(Locale.ROOT).contains(searchText)
                    || color.toLowerCase(Locale.ROOT).contains(searchText)
                    || brand.toLowerCase(Locale.ROOT).contains(searchText)
                    || features.toLowerCase(Locale.ROOT).contains(searchText);

            boolean matchesCategory =
                    "All Categories".equals(selectedCategory)
                    || category.equals(selectedCategory);

            boolean matchesStatus =
                    "All Statuses".equals(selectedStatus)
                    || status.equals(selectedStatus);

            if (matchesSearch && matchesCategory && matchesStatus) {

                itemsContainer.getChildren().add(
                        createItemCard(item)
                );

                resultCount++;
            }
        }

        if (resultCount == 0) {

            Label emptyMessage = new Label(
                    items.isEmpty()
                            ? "No found items have been reported yet."
                            : "No found items match your search."
            );

            emptyMessage.setStyle(
                    "-fx-text-fill: #78877F;" +
                    "-fx-font-size: 13px;" +
                    "-fx-padding: 20px;"
            );

            itemsContainer.getChildren().add(emptyMessage);
        }
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }

    private String formatStatus(ItemStatus status) {

        if (status == null) {
            return "Unknown";
        }

        return switch (status) {
            case OPEN -> "Available";
            case MATCHED -> "Matched";
            case CLAIM_PENDING -> "Claim Pending";
            case RETURNED -> "Returned";
            case CLOSED -> "Closed";
        };
    }


    
    private VBox createItemCard(ItemReport item) {

        VBox card = new VBox(12);

        card.setPrefWidth(350);
        card.setMinHeight(300);
        card.setPadding(new Insets(18));

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: #E5EAE5;" +
                "-fx-border-radius: 10;" +
                "-fx-cursor: hand;"
        );

        ImageView itemImage = new ImageView();

        itemImage.setFitWidth(310);
        itemImage.setFitHeight(150);
        itemImage.setPreserveRatio(true);
        itemImage.setSmooth(true);

        VBox imageContainer = new VBox(itemImage);
        imageContainer.setAlignment(Pos.CENTER);
        imageContainer.setPrefHeight(150);
        imageContainer.setMinHeight(150);

        imageContainer.setStyle(
                "-fx-background-color: #F5F3EC;" +
                "-fx-background-radius: 8;"
        );

        ImageLoader.load(itemImage, item.getImagePath());

        String categoryName = item.getCategory() == null
                ? "Uncategorized"
                : item.getCategory().getName();

        String itemStatus = formatStatus(item.getStatus());

        String itemDate;

        if (item.getCreatedAt() != null) {

            itemDate = item.getCreatedAt().format(
                    DateTimeFormatter.ofPattern("MMMM d, yyyy")
            );

        } else if (item.getItemDate() != null) {

            itemDate = item.getItemDate().format(
                    DateTimeFormatter.ofPattern("MMMM d, yyyy")
            );

        } else {

            itemDate = "Unknown date";
        }

        Label category = new Label(categoryName);

        category.setStyle(
                "-fx-background-color: #EAF1EC;" +
                "-fx-text-fill: #245747;" +
                "-fx-background-radius: 5;" +
                "-fx-padding: 5 9;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;"
        );

        Label itemTitle = new Label(safeText(item.getTitle()));

        itemTitle.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        Label description = new Label(
                safeText(item.getDescription())
        );

        description.setWrapText(true);

        description.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #78877F;"
        );

        Label location = new Label(
                "Location: " + safeText(item.getLocation())
        );

        location.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #64776C;"
        );

        Label date = new Label("Reported: " + itemDate);

        date.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #64776C;"
        );

        Label status = new Label(itemStatus);

        status.setStyle(
                "-fx-background-color: #F5F3EC;" +
                "-fx-text-fill: #245747;" +
                "-fx-background-radius: 5;" +
                "-fx-padding: 5 9;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;"
        );

        Button favoriteButton = createFavoriteButton(item);

        HBox bottom = new HBox(
                10,
                favoriteButton,
                status
        );

        bottom.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(
                imageContainer,
                category,
                itemTitle,
                description,
                location,
                date,
                bottom
        );

        card.setOnMouseClicked(event -> {

            ItemDetailsScreen details = new ItemDetailsScreen(
                stage,
                item,
                "Found Items"
            );

            stage.getScene().setRoot(details.getView());
        });

        return card;
    }


    private void handleNavigation(String page) {

        switch (page) {

            case "Found Items":
                return;

            case "Dashboard":
                DashboardScreen dashboard = new DashboardScreen(stage);
                stage.getScene().setRoot(dashboard.getView());
                break;

            case "Lost Items":
                LostItemsScreen lostItems = new LostItemsScreen(stage);
                stage.getScene().setRoot(lostItems.getView());
                break;

            case "Logout":
                LoginScreen loginScreen = new LoginScreen(stage);
                stage.getScene().setRoot(loginScreen.getView());
                break;

            case "Report Item":
                ReportItemScreen reportScreen = new ReportItemScreen(stage);
                stage.getScene().setRoot(reportScreen.getView());
                break;

            case "Claims":
                ClaimsScreen claimsScreen = new ClaimsScreen(stage);
                stage.getScene().setRoot(claimsScreen.getView());
                break;

            case "Notifications":
                NotificationsScreen notificationsScreen =
                    new NotificationsScreen(stage);

                stage.getScene().setRoot(notificationsScreen.getView());
                break;

            case "Profile":
                ProfileScreen profileScreen = new ProfileScreen(stage);
                stage.getScene().setRoot(profileScreen.getView());
                break;

            case "Settings":
                SettingsScreen settingsScreen = new SettingsScreen(stage);
                stage.getScene().setRoot(settingsScreen.getView());
                break;

            case "Claims Review":
                AdminClaimsScreen adminClaims = new AdminClaimsScreen(stage);
                stage.getScene().setRoot(adminClaims.getView());
                break;

            case "Favorites":
                FavoritesScreen favorites = new FavoritesScreen(stage);
                stage.getScene().setRoot(favorites.getView());
                break;

            case "Saved Searches":
                SavedSearchesScreen savedSearches =
                        new SavedSearchesScreen(stage);

                stage.getScene().setRoot(savedSearches.getView());
                break;

            case "Potential Matches":
                PotentialMatchesScreen matchesScreen =
                        new PotentialMatchesScreen(stage);

                stage.getScene().setRoot(matchesScreen.getView());
                break;

            default:
                showMessage(
                    "Navigation",
                    page + " screen will be implemented soon."
                );
        }
    }

    private void showMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public BorderPane getView() {
        return root;
    }

    private void loadFavoriteStatuses() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            favoriteReportIds.clear();
            filterItems();
            return;
        }

        Task<Set<Integer>> task = new Task<>() {

            @Override
            protected Set<Integer> call() throws Exception {

                Set<Integer> ids = new HashSet<>();

                for (ItemReport favorite :
                        favoriteService.getFavoriteReports(currentUser)) {

                    ids.add(favorite.getId());
                }

                return ids;
            }
        };

        task.setOnSucceeded(event -> {
            favoriteReportIds = task.getValue();
            filterItems();
        });

        task.setOnFailed(event -> {
            task.getException().printStackTrace();
            favoriteReportIds.clear();
            filterItems();
        });

        Thread thread = new Thread(task, "lost-favorites-loader");
        thread.setDaemon(true);
        thread.start();
    }

    private Button createFavoriteButton(ItemReport item) {

        boolean isFavorite = favoriteReportIds.contains(item.getId());

        Button button = new Button();

        updateFavoriteButton(button, isFavorite);

        User currentUser = AppSession.getCurrentUser();

        button.setDisable(currentUser == null);

        button.setOnAction(event -> {

            button.setDisable(true);

            Task<Boolean> task = new Task<>() {

                @Override
                protected Boolean call() throws Exception {

                    boolean currentlyFavorite =
                            favoriteService.isFavorite(
                                    item.getId(),
                                    currentUser
                            );

                    if (currentlyFavorite) {
                        favoriteService.removeFavorite(
                                item.getId(),
                                currentUser
                        );
                    } else {
                        favoriteService.addFavorite(
                                item.getId(),
                                currentUser
                        );
                    }

                    return favoriteService.isFavorite(
                            item.getId(),
                            currentUser
                    );
                }
            };

            task.setOnSucceeded(e -> {

                boolean nowFavorite = task.getValue();

                if (nowFavorite) {
                    favoriteReportIds.add(item.getId());
                } else {
                    favoriteReportIds.remove(item.getId());
                }

                updateFavoriteButton(button, nowFavorite);
                button.setDisable(false);
            });

            task.setOnFailed(e -> {

                button.setDisable(false);

                Throwable error = task.getException();

                if (error != null) {
                    error.printStackTrace();
                }

                showMessage(
                        "Favorites",
                        "Could not update this report's favorite status."
                );
            });

            Thread thread = new Thread(task, "favorite-card-toggle");
            thread.setDaemon(true);
            thread.start();
        });

        return button;
    }

    private void updateFavoriteButton(
            Button button,
            boolean isFavorite) {

        button.setText(
                isFavorite
                        ? "♥ Saved"
                        : "♡ Save"
        );

        button.setStyle(
                isFavorite
                ? "-fx-background-color: #FCEEEE;" +
                "-fx-text-fill: #B54747;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
                : "-fx-background-color: #EAF1EC;" +
                "-fx-text-fill: #245747;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
        );
    }

        
    private void saveCurrentSearch() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            showMessage("Login Required", "Please log in to save searches.");
            return;
        }

        String keyword = searchField.getText().trim();

        String selectedCategory = categoryFilter.getValue();
        String selectedStatus = statusFilter.getValue();

        Integer categoryId = null;

        if (!"All Categories".equals(selectedCategory)) {

            for (ItemReport item : items) {

                if (item.getCategory() != null
                        && item.getCategory().getName().equals(selectedCategory)) {

                    categoryId = item.getCategory().getId();
                    break;
                }
            }

            if (categoryId == null) {
                showMessage(
                        "Category Not Found",
                        "Could not identify the selected category."
                );
                return;
            }
        }

        ItemStatus status = null;

        if (!"All Statuses".equals(selectedStatus)) {

            status = switch (selectedStatus) {
                case "Open", "Available" -> ItemStatus.OPEN;
                case "Matched" -> ItemStatus.MATCHED;
                case "Claim Pending" -> ItemStatus.CLAIM_PENDING;
                case "Returned" -> ItemStatus.RETURNED;
                case "Closed" -> ItemStatus.CLOSED;
                default -> null;
            };
        }

        // Final copies for use inside the lambda
        final Integer finalCategoryId = categoryId;
        final ItemStatus finalStatus = status;

        TextInputDialog dialog = new TextInputDialog();

        dialog.setTitle("Save Search");
        dialog.setHeaderText("Save your current filters");
        dialog.setContentText("Search name:");

        dialog.showAndWait().ifPresent(name -> {

            if (name.isBlank()) {
                showMessage(
                        "Invalid Name",
                        "Please enter a name for this saved search."
                );
                return;
            }

            SavedSearch savedSearch = new SavedSearch();

            savedSearch.setName(name.trim());
            savedSearch.setKeyword(keyword);
            savedSearch.setReportType(ReportType.FOUND);
            savedSearch.setCategoryId(finalCategoryId);
            savedSearch.setStatus(finalStatus);

            Task<SavedSearch> task = new Task<>() {

                @Override
                protected SavedSearch call() throws Exception {
                    return savedSearchService.saveSearch(
                            savedSearch,
                            currentUser
                    );
                }
            };

            task.setOnSucceeded(event -> {

                if (task.getValue() != null) {
                    showMessage(
                            "Search Saved",
                            "Your search has been saved successfully."
                    );
                } else {
                    showMessage(
                            "Save Failed",
                            "Could not save this search."
                    );
                }
            });

            task.setOnFailed(event -> {

                Throwable error = task.getException();

                showMessage(
                        "Save Failed",
                        error == null
                                ? "An error occurred while saving the search."
                                : error.getMessage()
                );
            });

            Thread thread = new Thread(task, "save-search");
            thread.setDaemon(true);
            thread.start();
        });
    }


    private void applyPendingSavedSearch() {

        if (pendingSavedSearch == null) {
            return;
        }

        searchField.setText(
                pendingSavedSearch.getKeyword() == null
                        ? ""
                        : pendingSavedSearch.getKeyword()
        );

        if (pendingSavedSearch.getCategoryId() != null) {

            for (ItemReport item : items) {

                if (item.getCategory() != null
                        && item.getCategory().getId()
                                == pendingSavedSearch.getCategoryId()) {

                    categoryFilter.setValue(
                            item.getCategory().getName()
                    );

                    break;
                }
            }
        }

        if (pendingSavedSearch.getStatus() != null) {

            String statusText = switch (pendingSavedSearch.getStatus()) {
                case OPEN -> "Open";
                case MATCHED -> "Matched";
                case CLAIM_PENDING -> "Claim Pending";
                case RETURNED -> "Returned";
                case CLOSED -> "Closed";
            };

            if (pendingSavedSearch.getReportType() == ReportType.FOUND
                    && pendingSavedSearch.getStatus()
                            == com.smartlostfound.model.enums.ItemStatus.OPEN) {

                statusText = "Available";
            }

            statusFilter.setValue(statusText);
        }

        pendingSavedSearch = null;
    }

}
