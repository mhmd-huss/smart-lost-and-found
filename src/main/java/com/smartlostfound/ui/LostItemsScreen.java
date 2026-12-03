
package com.smartlostfound.ui;

import java.util.ArrayList;
import java.util.List;

import com.smartlostfound.util.KeyboardNavigation;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
import com.smartlostfound.model.SavedSearch;
import com.smartlostfound.service.SavedSearchService;
import com.smartlostfound.util.LanguageManager;
import com.smartlostfound.util.AppDialog;
import javafx.scene.image.Image;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.StackPane;

public class LostItemsScreen {

    private Stage stage;
    private BorderPane root;

    private TextField searchField;
    private ComboBox<String> categoryFilter;
    private ComboBox<String> statusFilter;

    private FlowPane itemsContainer;
    private StackPane loadingOverlay;

    private final ItemReportService itemReportService =
            new ItemReportService();

    private final FavoriteReportService favoriteService =
            new FavoriteReportService();

    private Set<Integer> favoriteReportIds = new HashSet<>();

    private List<ItemReport> items = new ArrayList<>();
    private final SavedSearchService savedSearchService =
        new SavedSearchService();
    private SavedSearch pendingSavedSearch;

    public LostItemsScreen(Stage stage) {
        this.stage = stage;
        createUI();
    }

    public LostItemsScreen(Stage stage, SavedSearch savedSearch) {
        this.stage = stage;
        this.pendingSavedSearch = savedSearch;
        createUI();
    }

    private void createUI() {

        root = new BorderPane();
        var cssResource = getClass().getResource("/css/app.css");

        if (cssResource != null) {
            root.getStylesheets().add(cssResource.toExternalForm());
        } else {
            System.err.println("Could not find /css/app.css");
        }
        root.setStyle("-fx-background-color: #F5F3EC;");
        root.setNodeOrientation(
                LanguageManager.isArabic()
                        ? javafx.geometry.NodeOrientation.RIGHT_TO_LEFT
                        : javafx.geometry.NodeOrientation.LEFT_TO_RIGHT
        );

        Sidebar sidebar = new Sidebar(
                "Lost Items",
                page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        VBox content = new VBox(25);
        content.setPadding(new Insets(35, 40, 35, 40));

        Label title = new Label(LanguageManager.get("lost.title"));
        title.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(LanguageManager.get("lost.subtitle"));
        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #78877F;"
        );

        Button reportButton = new Button(
                LanguageManager.get("lost.reportButton")
        );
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

        searchField = new TextField();
        searchField.setPromptText(
                LanguageManager.get("lost.searchPrompt")
        );
       searchField.setPrefHeight(42);
        searchField.setPrefWidth(350);
        searchField.setMinWidth(220);

        searchField.getStyleClass().add("search-field");

        categoryFilter = new ComboBox<>();
        categoryFilter.getItems().addAll(
                LanguageManager.get("lost.allCategories"),
                LanguageManager.get("lost.electronics"),
                LanguageManager.get("lost.personalBelongings"),
                LanguageManager.get("lost.documentsAccessories")
        );
        categoryFilter.setValue(
                LanguageManager.get("lost.allCategories")
        );
        categoryFilter.setPrefHeight(42);
        categoryFilter.setPrefWidth(180);
        categoryFilter.setMinWidth(150);

        categoryFilter.getStyleClass().add("filter-combo");

        statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll(
                LanguageManager.get("lost.allStatuses"),
                LanguageManager.get("lost.open"),
                LanguageManager.get("lost.matched"),
                LanguageManager.get("lost.claimPending"),
                LanguageManager.get("lost.returned"),
                LanguageManager.get("lost.closed")
        );
        statusFilter.setValue(
                LanguageManager.get("lost.allStatuses")
        );
        statusFilter.setPrefHeight(42);
        statusFilter.setPrefWidth(180);
        statusFilter.setMinWidth(150);

        statusFilter.getStyleClass().add("filter-combo");

        Button saveSearchButton = new Button(
                LanguageManager.get("lost.saveSearch")
        );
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

        FlowPane filters = new FlowPane(
                12,
                12,
                searchField,
                categoryFilter,
                statusFilter,
                saveSearchButton
        );

        filters.setAlignment(Pos.CENTER_LEFT);
        filters.getStyleClass().add("filter-bar");

        Label resultsTitle = new Label(
                LanguageManager.get("lost.recentReports")
        );
        resultsTitle.setStyle(
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #26352E;"
        );

        itemsContainer = new FlowPane();
        itemsContainer.setHgap(18);
        itemsContainer.setVgap(18);
        itemsContainer.setPrefWrapLength(850);

        VBox mainContent = new VBox(
                20,
                header,
                filters,
                resultsTitle,
                itemsContainer
        );

        content.getChildren().add(mainContent);

        ScrollPane scrollPane = new ScrollPane(content);

        // Use the same scrollbar styling as the Dashboard.
        scrollPane.getStyleClass().add("app-scroll-pane");

        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setStyle(
                "-fx-background: #F5F3EC;" +
                "-fx-background-color: transparent;"
        );

        StackPane contentContainer = new StackPane(scrollPane);

        loadingOverlay = createLoadingOverlay();
        contentContainer.getChildren().add(loadingOverlay);

        root.setCenter(contentContainer);

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> filterItems()
        );

        categoryFilter.valueProperty().addListener(
                (observable, oldValue, newValue) -> filterItems()
        );

        statusFilter.valueProperty().addListener(
                (observable, oldValue, newValue) -> filterItems()
        );

        KeyboardNavigation.enable(
                root,
                List.copyOf(sidebar.getNavigationButtons())
        );

        loadLostItems();
    }

    private StackPane createLoadingOverlay() {
        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setPrefSize(48, 48);
        spinner.setMaxSize(48, 48);
        spinner.setStyle("-fx-progress-color: #245747;");

        VBox loadingCard = new VBox(spinner);
        loadingCard.setAlignment(Pos.CENTER);
        loadingCard.setPadding(new Insets(28));
        loadingCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: #DCE4DD;" +
            "-fx-border-radius: 14;" +
            "-fx-effect: dropshadow(gaussian, rgba(24,61,50,0.15), 20, 0.1, 0, 5);"
        );

        StackPane overlay = new StackPane(loadingCard);
        overlay.setAlignment(Pos.CENTER);
        overlay.setStyle(
            "-fx-background-color: rgba(245,243,236,0.75);"
        );
        overlay.setPickOnBounds(true);

        return overlay;
    }

    private void finishLoading() {
        if (loadingOverlay != null) {
            loadingOverlay.setVisible(false);
            loadingOverlay.setManaged(false);
        }
    }

    private void loadLostItems() {

        itemsContainer.getChildren().clear();

        Label loadingLabel = new Label(
                LanguageManager.get("lost.loading")
        );

        loadingLabel.setStyle(
                "-fx-text-fill: #78877F;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 20px;"
        );

        itemsContainer.getChildren().add(loadingLabel);

        Task<List<ItemReport>> task = new Task<>() {

            @Override
            protected List<ItemReport> call() throws Exception {
                return itemReportService.findByType(ReportType.LOST);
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
                    LanguageManager.get("lost.loadError")
            );

            errorLabel.setStyle(
                    "-fx-text-fill: #B45B50;" +
                    "-fx-font-size: 13px;" +
                    "-fx-padding: 20px;"
            );

            itemsContainer.getChildren().add(errorLabel);

            task.getException().printStackTrace();
            finishLoading();
        });

        Thread thread = new Thread(task, "lost-items-loader");
        thread.setDaemon(true);
        thread.start();
    }

    private void filterItems() {

        itemsContainer.getChildren().clear();

        String searchText = searchField.getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        String selectedCategory = getCategoryFilterValue(
                categoryFilter.getValue()
        );

        String selectedStatus = getStatusFilterValue(
                statusFilter.getValue()
        );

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

            String status = getStatusFilterValue(
                    formatStatus(item.getStatus())
            );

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

                itemsContainer.getChildren().add(createItemCard(item));
                resultCount++;
            }
        }

        if (resultCount == 0) {

            Label emptyMessage = new Label(
                    items.isEmpty()
                            ? LanguageManager.get("lost.noReports")
                            : LanguageManager.get("lost.noMatches")
            );

            emptyMessage.setStyle(
                    "-fx-text-fill: #78877F;" +
                    "-fx-font-size: 13px;" +
                    "-fx-padding: 20px;"
            );

            itemsContainer.getChildren().add(emptyMessage);
        }
    }

    
    private VBox createItemCard(ItemReport item) {

        VBox card = new VBox(12);

        card.setPrefWidth(420);
        card.setMinWidth(420);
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

        itemImage.setFitWidth(380);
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

        String imagePath = item.getImagePath();

        if (imagePath == null || imagePath.isBlank()) {

            var logoResource = getClass().getResource(
                    "/images/placeholder-logo.png"
            );

            if (logoResource != null) {

                itemImage.setImage(
                        new Image(logoResource.toExternalForm())
                );

            } else {

                System.err.println(
                        "Could not find /images/placeholder-logo.png"
                );
            }

        } else {

            ImageLoader.load(itemImage, imagePath);
        }

        String categoryName = item.getCategory() == null
                ? LanguageManager.get("lost.uncategorized")
                : item.getCategory().getName();

        String itemStatus = formatStatus(item.getStatus());

        Locale locale = Locale.forLanguageTag(
                LanguageManager.getCurrentLanguage()
        );

        String itemDate = item.getItemDate() == null
                ? LanguageManager.get("lost.unknownDate")
                : item.getItemDate().format(
                        DateTimeFormatter.ofPattern("MMMM d, yyyy", locale)
                );

        Label category = new Label(categoryName);

        category.setStyle(
                "-fx-background-color: #EAF1EC;" +
                "-fx-text-fill: #245747;" +
                "-fx-background-radius: 5;" +
                "-fx-padding: 5 9;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;"
        );

        Label itemTitle = new Label(item.getTitle());

        itemTitle.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        Label description = new Label(item.getDescription());

        description.setWrapText(true);

        description.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #78877F;"
        );

        Label location = new Label(
                LanguageManager.get("lost.location")
                        + safeText(item.getLocation())
        );

        location.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #64776C;"
        );

        Label date = new Label(
                LanguageManager.get("lost.reported") + itemDate
        );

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
                    "Lost Items"
            );

            stage.getScene().setRoot(details.getView());
        });

        return card;
    }


    private void handleNavigation(String page) {

        switch (page) {

            case "Lost Items":
                return;

            case "Dashboard":
                DashboardScreen dashboard = new DashboardScreen(stage);
                stage.getScene().setRoot(dashboard.getView());
                break;

            case "Found Items":
                FoundItemsScreen foundItems = new FoundItemsScreen(stage);
                stage.getScene().setRoot(foundItems.getView());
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

            default:
                showMessage(
                    "Navigation",
                    page + " screen will be implemented soon."
                );
        }
    }

    private void showMessage(String title, String message) {
        AppDialog.showInfo(title, message);
    }

    public BorderPane getView() {
        return root;
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }

    private String formatStatus(ItemStatus status) {

        return LanguageManager.get(
                getStatusTranslationKey(status)
        );
    }

    private void loadFavoriteStatuses() {

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            favoriteReportIds.clear();
            filterItems();
            finishLoading();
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
            finishLoading();
        });

        task.setOnFailed(event -> {
            task.getException().printStackTrace();
            favoriteReportIds.clear();
            filterItems();
            finishLoading();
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
                        LanguageManager.get("lost.favorites"),
                        LanguageManager.get("lost.favoriteError")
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
                        ? LanguageManager.get("lost.favoriteSaved")
                        : LanguageManager.get("lost.favoriteSave")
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
            showMessage(
                    LanguageManager.get("lost.loginRequired"),
                    LanguageManager.get("lost.loginRequiredMessage")
            );
            return;
        }

        String keyword = searchField.getText().trim();

        String selectedCategory = getCategoryFilterValue(
                categoryFilter.getValue()
        );

        String selectedStatus = getStatusFilterValue(
                statusFilter.getValue()
        );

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
                        LanguageManager.get("lost.categoryNotFound"),
                        LanguageManager.get("lost.categoryNotFoundMessage")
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

        final Integer finalCategoryId = categoryId;
        final ItemStatus finalStatus = status;

        AppDialog.showInput(
                LanguageManager.get("lost.saveSearchTitle"),
                LanguageManager.get("lost.saveSearchHeader"),
                LanguageManager.get("lost.searchName")
        ).ifPresent(name -> {

            if (name.isBlank()) {
                showMessage(
                        LanguageManager.get("lost.invalidName"),
                        LanguageManager.get("lost.invalidNameMessage")
                );
                return;
            }

            SavedSearch savedSearch = new SavedSearch();

            savedSearch.setName(name.trim());
            savedSearch.setKeyword(keyword);
            savedSearch.setReportType(ReportType.LOST);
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
                    AppDialog.showSuccess(
                            LanguageManager.get("lost.searchSaved"),
                            LanguageManager.get("lost.searchSavedMessage")
                    );
                } else {
                    AppDialog.showError(
                            LanguageManager.get("lost.saveFailed"),
                            LanguageManager.get("lost.saveFailedMessage")
                    );
                }
            });

            task.setOnFailed(event -> {

                Throwable error = task.getException();

                AppDialog.showError(
                        LanguageManager.get("lost.saveFailed"),
                        error == null
                                ? LanguageManager.get("lost.saveError")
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
                            getTranslatedCategory(item.getCategory().getName())
                    );

                    break;
                }
            }
        }

        if (pendingSavedSearch.getStatus() != null) {

            statusFilter.setValue(
                    LanguageManager.get(
                            getStatusTranslationKey(
                                    pendingSavedSearch.getStatus()
                            )
                    )
            );
        }

        pendingSavedSearch = null;
    }

    private String getCategoryFilterValue(String displayedValue) {

        if (displayedValue == null) {
            return "All Categories";
        }

        if (displayedValue.equals(LanguageManager.get("lost.allCategories"))) {
            return "All Categories";
        }

        if (displayedValue.equals(LanguageManager.get("lost.electronics"))) {
            return "Electronics";
        }

        if (displayedValue.equals(LanguageManager.get("lost.personalBelongings"))) {
            return "Personal Belongings";
        }

        if (displayedValue.equals(LanguageManager.get("lost.documentsAccessories"))) {
            return "Documents & Accessories";
        }

        return displayedValue;
    }

    private String getStatusFilterValue(String displayedValue) {

        if (displayedValue == null) {
            return "All Statuses";
        }

        if (displayedValue.equals(LanguageManager.get("lost.allStatuses"))) {
            return "All Statuses";
        }

        if (displayedValue.equals(LanguageManager.get("lost.open"))) {
            return "Open";
        }

        if (displayedValue.equals(LanguageManager.get("lost.matched"))) {
            return "Matched";
        }

        if (displayedValue.equals(LanguageManager.get("lost.claimPending"))) {
            return "Claim Pending";
        }

        if (displayedValue.equals(LanguageManager.get("lost.returned"))) {
            return "Returned";
        }

        if (displayedValue.equals(LanguageManager.get("lost.closed"))) {
            return "Closed";
        }

        return displayedValue;
    }

    private String getStatusTranslationKey(ItemStatus status) {

        if (status == null) {
            return "lost.unknown";
        }

        return switch (status) {
            case OPEN -> "lost.open";
            case MATCHED -> "lost.matched";
            case CLAIM_PENDING -> "lost.claimPending";
            case RETURNED -> "lost.returned";
            case CLOSED -> "lost.closed";
        };
    }

    private String getTranslatedCategory(String category) {

        return switch (category) {
            case "Electronics" ->
                    LanguageManager.get("lost.electronics");

            case "Personal Belongings" ->
                    LanguageManager.get("lost.personalBelongings");

            case "Documents & Accessories" ->
                    LanguageManager.get("lost.documentsAccessories");

            default -> category;
        };
    }
}
