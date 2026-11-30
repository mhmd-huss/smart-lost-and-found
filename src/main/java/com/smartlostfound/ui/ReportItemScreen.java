
package com.smartlostfound.ui;

import java.io.File;
import java.util.List;

import com.smartlostfound.util.KeyboardNavigation;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.Category;
import com.smartlostfound.model.FoundReport;
import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.LostReport;
import com.smartlostfound.model.User;
import com.smartlostfound.service.CategoryService;
import com.smartlostfound.service.ItemReportService;

import javafx.concurrent.Task;

import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

public class ReportItemScreen {

    private Stage stage;
    private BorderPane root;

    private RadioButton lostRadio;
    private RadioButton foundRadio;

    private TextField titleField;
    private ComboBox<String> categoryBox;
    private TextField colorField;
    private TextField brandField;
    private DatePicker datePicker;
    private TextField locationField;
    private Double selectedLatitude;
    private Double selectedLongitude;
    private Label mapSelectionLabel;
    private TextArea descriptionArea;
    private TextArea featuresArea;

    private Label photoNameLabel;
    private ImageView photoPreview;

    private File selectedPhoto;

    private final CategoryService categoryService = new CategoryService();
    private final ItemReportService itemReportService = new ItemReportService();

    private Button submitButton;
    private final BooleanProperty submitting =
        new SimpleBooleanProperty(false);

    public ReportItemScreen(Stage stage) {
        this.stage = stage;
        createUI();
    }

    private void createUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F3EC;");

        // Sidebar
        Sidebar sidebar = new Sidebar(
            "Report Item",
            page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        // Main content
        VBox content = new VBox(22);
        content.setPadding(new Insets(35, 40, 35, 40));

        // Header
        Label title = new Label("Report an Item");
        title.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
            "Provide details to help reunite an item with its owner."
        );

        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox header = new VBox(7, title, subtitle);

        // Form card
        VBox formCard = new VBox(22);
        formCard.setPadding(new Insets(25));
        formCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #E5EAE5;" +
            "-fx-border-radius: 12;"
        );

        // Report type
        Label typeLabel = createSectionTitle("Report Type");

        ToggleGroup reportTypeGroup = new ToggleGroup();

        lostRadio = new RadioButton("I Lost an Item");
        foundRadio = new RadioButton("I Found an Item");

        lostRadio.setToggleGroup(reportTypeGroup);
        foundRadio.setToggleGroup(reportTypeGroup);

        lostRadio.setSelected(true);

        lostRadio.setStyle("-fx-font-size: 13px; -fx-text-fill: #26352E;");
        foundRadio.setStyle("-fx-font-size: 13px; -fx-text-fill: #26352E;");

        HBox reportTypeBox = new HBox(25, lostRadio, foundRadio);
        reportTypeBox.setAlignment(Pos.CENTER_LEFT);

        // Form fields
        titleField = new TextField();
        titleField.setPromptText("Example: Black iPhone 13");
        styleField(titleField);

        categoryBox = new ComboBox<>();
        categoryBox.setPromptText("Select a category");
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        categoryBox.setPrefHeight(42);
        categoryBox.setPromptText("Select a category");
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        categoryBox.setPrefHeight(42);

        colorField = new TextField();
        colorField.setPromptText("Example: Black");
        styleField(colorField);

        brandField = new TextField();
        brandField.setPromptText("Example: Apple");
        styleField(brandField);

        datePicker = new DatePicker();
        datePicker.setPromptText("Select date");
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setPrefHeight(42);

        locationField = new TextField();
        locationField.setPromptText("Example: University Library");
        styleField(locationField);

        Button chooseLocationButton = new Button("Select on Map");
        chooseLocationButton.setPrefHeight(42);
        chooseLocationButton.setStyle(
                "-fx-background-color: #EAF1EC;" +
                "-fx-text-fill: #245747;" +
                "-fx-background-radius: 6;" +
                "-fx-font-size: 11px;" +
                "-fx-cursor: hand;"
        );

        chooseLocationButton.setOnAction(e -> chooseLocationOnMap());

        HBox locationInput = new HBox(8, locationField, chooseLocationButton);
        locationInput.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(locationField, Priority.ALWAYS);

        mapSelectionLabel = new Label("No map location selected");
        mapSelectionLabel.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #78877F;"
        );

        VBox locationContainer = new VBox(7, locationInput, mapSelectionLabel);

        descriptionArea = new TextArea();
        descriptionArea.setPromptText(
            "Describe the item and its general appearance..."
        );
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setWrapText(true);
        styleTextArea(descriptionArea);

        featuresArea = new TextArea();
        featuresArea.setPromptText(
            "Mention distinguishing details, marks, stickers, etc."
        );
        featuresArea.setPrefRowCount(3);
        featuresArea.setWrapText(true);
        styleTextArea(featuresArea);

        // Grid layout
        GridPane grid = new GridPane();
        grid.setHgap(18);
        grid.setVgap(18);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        col1.setHgrow(Priority.ALWAYS);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        col2.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(col1, col2);

        grid.add(createFormField("Item Title *", titleField), 0, 0);
        grid.add(createFormField("Category *", categoryBox), 1, 0);

        grid.add(createFormField("Color", colorField), 0, 1);
        grid.add(createFormField("Brand", brandField), 1, 1);

        grid.add(createFormField("Date *", datePicker), 0, 2);
        grid.add(
        createFormField("Approximate Location *", locationContainer),
                1, 2
        );

        grid.add(createFormField("Description *", descriptionArea), 0, 3, 2, 1);
        grid.add(createFormField("Distinguishing Features", featuresArea), 0, 4, 2, 1);

        // Photo selection
        photoPreview = new ImageView();
        photoPreview.setFitWidth(100);
        photoPreview.setFitHeight(100);
        photoPreview.setPreserveRatio(true);

        Label photoPlaceholder = new Label("No photo selected");
        photoPlaceholder.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 12px;"
        );

        photoNameLabel = photoPlaceholder;

        Button choosePhotoButton = new Button("Choose Photo");
        choosePhotoButton.setPrefHeight(36);
        choosePhotoButton.setStyle(
            "-fx-background-color: #EAF1EC;" +
            "-fx-text-fill: #245747;" +
            "-fx-background-radius: 6;" +
            "-fx-font-size: 11px;" +
            "-fx-cursor: hand;"
        );

        choosePhotoButton.setOnAction(e -> choosePhoto());

        VBox photoDetails = new VBox(10, photoNameLabel, choosePhotoButton);
        photoDetails.setAlignment(Pos.CENTER_LEFT);

        HBox photoBox = new HBox(18, photoPreview, photoDetails);
        photoBox.setAlignment(Pos.CENTER_LEFT);

        grid.add(createFormField("Item Photo", photoBox), 0, 5, 2, 1);

        // Buttons
        submitButton = new Button("Submit Report");
        submitButton.setPrefSize(145, 42);
        submitButton.setStyle(
            "-fx-background-color: #183D32;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        Button clearButton = new Button("Clear Form");
        clearButton.setPrefSize(110, 42);
        clearButton.setStyle(
            "-fx-background-color: #F5F3EC;" +
            "-fx-text-fill: #64776C;" +
            "-fx-font-size: 12px;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        submitButton.disableProperty().bind(
            Bindings.createBooleanBinding(
                () -> titleField.getText().isBlank()
                        || categoryBox.getValue() == null
                        || datePicker.getValue() == null
                        || locationField.getText().isBlank()
                        || descriptionArea.getText().isBlank()
                        || submitting.get(),

                titleField.textProperty(),
                categoryBox.valueProperty(),
                datePicker.valueProperty(),
                locationField.textProperty(),
                descriptionArea.textProperty(),
                submitting
            )
        );

        submitButton.setOnAction(e -> submitReport());
        clearButton.setOnAction(e -> clearForm());

        HBox buttons = new HBox(12, clearButton, submitButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        formCard.getChildren().addAll(
            typeLabel,
            reportTypeBox,
            grid,
            buttons
        );

        content.getChildren().addAll(header, formCard);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle(
            "-fx-background: #F5F3EC;" +
            "-fx-background-color: transparent;"
        );

        root.setCenter(scrollPane);

        loadCategories();

        // Keyboard navigation
        KeyboardNavigation.enable(
            root,
            List.copyOf(sidebar.getNavigationButtons())
        );
    }

    private void loadCategories() {

        Task<List<Category>> task = new Task<>() {
            @Override
            protected List<Category> call() throws Exception {
                return categoryService.findAll();
            }
        };

        task.setOnSucceeded(e -> {
            List<Category> categories = task.getValue();

            categoryBox.getItems().setAll(
                categories.stream()
                    .map(Category::getName)
                    .toList()
            );
        });

        task.setOnFailed(e -> {
            showMessage(
                "Database Error",
                "Could not load item categories.\n" +
                task.getException().getMessage()
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private VBox createFormField(String labelText, Node field) {

        Label label = new Label(labelText);
        label.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #26352E;"
        );

        VBox container = new VBox(8, label, field);

        VBox.setVgrow(field, Priority.ALWAYS);
        return container;
    }

    private Label createSectionTitle(String text) {

        Label label = new Label(text);

        label.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        return label;
    }

    private void styleField(TextField field) {

        field.setPrefHeight(42);

        field.setStyle(
            "-fx-background-color: #FFFFFF;" +
            "-fx-background-radius: 6;" +
            "-fx-border-color: #DCE4DD;" +
            "-fx-border-radius: 6;" +
            "-fx-padding: 0 12px;" +
            "-fx-font-size: 12px;"
        );
    }

    private void styleTextArea(TextArea area) {

        area.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #DCE4DD;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-font-size: 12px;"
        );
    }

    private void chooseLocationOnMap() {

        MapLocationPicker picker = new MapLocationPicker(
                selectedLatitude,
                selectedLongitude
        );

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.initOwner(stage);
        dialog.setTitle("Select Item Location");
        dialog.setHeaderText(
                "Click on the map or drag the marker to select the approximate location."
        );

        ButtonType useLocationButton = new ButtonType(
                "Use This Location",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.CANCEL,
                useLocationButton
        );

        dialog.getDialogPane().setContent(picker);
        dialog.getDialogPane().setPrefSize(720, 560);

        Button useButton = (Button) dialog.getDialogPane()
                .lookupButton(useLocationButton);

        useButton.disableProperty().bind(
                picker.selectionAvailableProperty().not()
        );

        dialog.showAndWait().ifPresent(result -> {

            if (result == useLocationButton && picker.hasSelection()) {

                selectedLatitude = picker.getLatitude();
                selectedLongitude = picker.getLongitude();

                mapSelectionLabel.setText(
                        String.format(
                                java.util.Locale.US,
                                "Map location selected: %.6f, %.6f",
                                selectedLatitude,
                                selectedLongitude
                        )
                );

                mapSelectionLabel.setStyle(
                        "-fx-font-size: 11px;" +
                        "-fx-text-fill: #245747;"
                );
            }
        });
    }

    private void choosePhoto() {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Choose Item Photo");

        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "Image Files",
                "*.png",
                "*.jpg",
                "*.jpeg"
            )
        );

        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {

            try {

                Image image = new Image(file.toURI().toString());

                if (image.isError()) {
                    showMessage("Invalid Image", "The selected image could not be loaded.");
                    return;
                }

                selectedPhoto = file;

                photoPreview.setImage(image);

                photoNameLabel.setText(file.getName());

            } catch (Exception e) {

                showMessage("Error", "Unable to load the selected image.");
            }
        }
    }

    private void submitReport() {

        // Validate required fields
        if (titleField.getText().isBlank() ||
            categoryBox.getValue() == null ||
            datePicker.getValue() == null ||
            locationField.getText().isBlank() ||
            descriptionArea.getText().isBlank()) {

            showMessage(
                "Missing Information",
                "Please complete all required fields marked with *."
            );

            return;
        }

        // Make sure a user is logged in
        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            showMessage(
                "Session Error",
                "You must be logged in to submit a report."
            );
            return;
        }

        // Save the selected report type before starting the task
        boolean isLostReport = lostRadio.isSelected();

        // Capture form values
        String title = titleField.getText().trim();
        String categoryName = categoryBox.getValue();
        String color = colorField.getText().trim();
        String brand = brandField.getText().trim();
        String location = locationField.getText().trim();
        String description = descriptionArea.getText().trim();
        String features = featuresArea.getText().trim();
        Double latitude = selectedLatitude;
        Double longitude = selectedLongitude;

        java.time.LocalDate itemDate = datePicker.getValue();

        String imagePath = selectedPhoto == null
            ? null
            : selectedPhoto.getAbsolutePath();

        submitting.set(true);
        submitButton.setText("Submitting...");

        // Perform database operations in the background
        Task<Void> task = new Task<>() {

            @Override
            protected Void call() throws Exception {

                // Retrieve the selected category from the database
                Category category = categoryService.findByName(categoryName)
                    .orElseThrow(() ->
                        new IllegalArgumentException(
                            "The selected category no longer exists."
                        )
                    );

                // Create the correct report object
                ItemReport report;

                if (isLostReport) {
                    report = new LostReport();
                } else {
                    report = new FoundReport();
                }

                // Set report information
                report.setTitle(title);
                report.setCategory(category);
                report.setColor(color);
                report.setBrand(brand);
                report.setItemDate(itemDate);
                report.setLocation(location);
                report.setLatitude(latitude);
                report.setLongitude(longitude);
                report.setDescription(description);
                report.setDistinguishingFeatures(features);
                report.setImagePath(imagePath);

                // Save through the service layer
                itemReportService.createReport(report, currentUser);

                return null;
            }
        };

        task.setOnSucceeded(e -> {

            submitting.set(false);
            submitButton.setText("Submit Report");

            showMessage(
                "Report Submitted",
                "Your " + (isLostReport ? "lost" : "found") +
                " item report has been successfully saved!"
            );

            // Navigate to the corresponding screen
            if (isLostReport) {
                LostItemsScreen screen = new LostItemsScreen(stage);
                stage.getScene().setRoot(screen.getView());
            } else {
                FoundItemsScreen screen = new FoundItemsScreen(stage);
                stage.getScene().setRoot(screen.getView());
            }
        });

        task.setOnFailed(e -> {

            submitting.set(false);
            submitButton.setText("Submit Report");

            Throwable error = task.getException();

            showMessage(
                "Submission Failed",
                error == null
                    ? "An unexpected error occurred."
                    : error.getMessage()
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void clearForm() {

        titleField.clear();
        categoryBox.setValue(null);
        colorField.clear();
        brandField.clear();
        datePicker.setValue(null);
        locationField.clear();
        selectedLatitude = null;
        selectedLongitude = null;

        mapSelectionLabel.setText("No map location selected");
        mapSelectionLabel.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #78877F;"
        );
        descriptionArea.clear();
        featuresArea.clear();

        lostRadio.setSelected(true);

        selectedPhoto = null;
        photoPreview.setImage(null);
        photoNameLabel.setText("No photo selected");
    }

    private void handleNavigation(String page) {

        switch (page) {

            case "Report Item":
                return;

            case "Dashboard":
                DashboardScreen dashboard = new DashboardScreen(stage);
                stage.getScene().setRoot(dashboard.getView());
                break;

            case "Lost Items":
                LostItemsScreen lostItems = new LostItemsScreen(stage);
                stage.getScene().setRoot(lostItems.getView());
                break;

            case "Found Items":
                FoundItemsScreen foundItems = new FoundItemsScreen(stage);
                stage.getScene().setRoot(foundItems.getView());
                break;

            case "Logout":
                LoginScreen loginScreen = new LoginScreen(stage);
                stage.getScene().setRoot(loginScreen.getView());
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

            case "Favorites":
                FavoritesScreen favorites = new FavoritesScreen(stage);
                stage.getScene().setRoot(favorites.getView());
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
}
