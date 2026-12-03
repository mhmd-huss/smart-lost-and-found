
package com.smartlostfound.ui;

import java.io.File;
import java.util.List;

import com.smartlostfound.app.AppSession;
import com.smartlostfound.model.Category;
import com.smartlostfound.model.FoundReport;
import com.smartlostfound.model.ItemReport;
import com.smartlostfound.model.LostReport;
import com.smartlostfound.model.User;
import com.smartlostfound.service.CategoryService;
import com.smartlostfound.service.ItemReportService;
import com.smartlostfound.util.KeyboardNavigation;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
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
import com.smartlostfound.util.LanguageManager;
import javafx.geometry.NodeOrientation;

public class EditReportScreen {

    private final Stage stage;
    private final ItemReport report;
    private final String returnTo;

    private BorderPane root;

    private TextField titleField;
    private ComboBox<String> categoryBox;
    private TextField colorField;
    private TextField brandField;
    private DatePicker datePicker;
    private TextField locationField;
    private TextArea descriptionArea;
    private TextArea featuresArea;

    private Label photoNameLabel;
    private ImageView photoPreview;

    private File selectedPhoto;
    private Button saveButton;

    private final CategoryService categoryService =
            new CategoryService();

    private final ItemReportService itemReportService =
            new ItemReportService();

    public EditReportScreen(
            Stage stage,
            ItemReport report,
            String returnTo) {

        this.stage = stage;
        this.report = report;
        this.returnTo = returnTo;

        createUI();
    }

    private void createUI() {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F5F3EC;");
                NodeOrientation orientation = LanguageManager.isArabic()
                ? NodeOrientation.RIGHT_TO_LEFT
                : NodeOrientation.LEFT_TO_RIGHT;

        root.setNodeOrientation(orientation);

        Sidebar sidebar = new Sidebar(
                report instanceof FoundReport
                        ? "Found Items"
                        : "Lost Items",
                page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        VBox content = new VBox(22);
        content.setNodeOrientation(orientation);
        content.setPadding(new Insets(35, 40, 35, 40));

        Label title = new Label("Edit Report");

        title.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
                "Update the information about your reported item."
        );

        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #78877F;"
        );

        VBox header = new VBox(7, title, subtitle);

        VBox formCard = new VBox(22);
        formCard.setPadding(new Insets(25));

        formCard.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #E5EAE5;" +
                "-fx-border-radius: 12;"
        );

        // Report type cannot be changed.
        Label typeTitle = createSectionTitle("Report Type");

        Label typeValue = new Label(
                report instanceof FoundReport
                        ? "Found Item"
                        : "Lost Item"
        );

        typeValue.setStyle(
                "-fx-background-color: #EAF1EC;" +
                "-fx-text-fill: #245747;" +
                "-fx-padding: 9 14;" +
                "-fx-background-radius: 6;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 12px;"
        );

        HBox typeSection = new HBox(15, typeTitle, typeValue);
        typeSection.setAlignment(Pos.CENTER_LEFT);

        // Form fields
        titleField = new TextField(report.getTitle());
        titleField.setPromptText("Example: Black iPhone 13");
        styleField(titleField);

        categoryBox = new ComboBox<>();
        categoryBox.setPromptText("Select a category");
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        categoryBox.setPrefHeight(42);
        categoryBox.getStyleClass().add("form-combo");

        colorField = new TextField(report.getColor());
        colorField.setPromptText("Example: Black");
        styleField(colorField);

        brandField = new TextField(report.getBrand());
        brandField.setPromptText("Example: Apple");
        styleField(brandField);

        datePicker = new DatePicker(report.getItemDate());
        datePicker.setPromptText("Select date");
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setPrefHeight(42);
        datePicker.getStyleClass().add("form-date-picker");

        locationField = new TextField(report.getLocation());
        locationField.setPromptText("Example: University Library");
        styleField(locationField);

        descriptionArea = new TextArea(report.getDescription());
        descriptionArea.setPromptText("Describe the item...");
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setWrapText(true);
        styleTextArea(descriptionArea);

        featuresArea = new TextArea(
                report.getDistinguishingFeatures()
        );

        featuresArea.setPromptText(
                "Mention distinguishing details, marks, stickers, etc."
        );

        featuresArea.setPrefRowCount(3);
        featuresArea.setWrapText(true);
        styleTextArea(featuresArea);

        // Grid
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
        grid.add(createFormField("Approximate Location *", locationField), 1, 2);

        grid.add(
                createFormField("Description *", descriptionArea),
                0, 3, 2, 1
        );

        grid.add(
                createFormField("Distinguishing Features", featuresArea),
                0, 4, 2, 1
        );

        // Photo preview
        photoPreview = new ImageView();
        photoPreview.setFitWidth(100);
        photoPreview.setFitHeight(100);
        photoPreview.setPreserveRatio(true);
        photoPreview.setSmooth(true);

        photoNameLabel = new Label("No photo selected");

        photoNameLabel.setStyle(
                "-fx-text-fill: #78877F;" +
                "-fx-font-size: 12px;"
        );

        loadExistingPhoto();

        Button choosePhotoButton = new Button("Choose Replacement");

        choosePhotoButton.setPrefHeight(36);
        choosePhotoButton.setStyle(
                "-fx-background-color: #EAF1EC;" +
                "-fx-text-fill: #245747;" +
                "-fx-background-radius: 6;" +
                "-fx-font-size: 11px;" +
                "-fx-cursor: hand;"
        );

        choosePhotoButton.setOnAction(e -> choosePhoto());

        VBox photoDetails = new VBox(
                10,
                photoNameLabel,
                choosePhotoButton
        );

        photoDetails.setAlignment(Pos.CENTER_LEFT);

        HBox photoBox = new HBox(
                18,
                photoPreview,
                photoDetails
        );

        photoBox.setAlignment(Pos.CENTER_LEFT);

        grid.add(
                createFormField("Item Photo", photoBox),
                0, 5, 2, 1
        );

        // Buttons
        Button cancelButton = new Button("Cancel");

        cancelButton.setPrefSize(105, 42);
        cancelButton.setStyle(
                "-fx-background-color: #F5F3EC;" +
                "-fx-text-fill: #64776C;" +
                "-fx-font-size: 12px;" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;"
        );

        saveButton = new Button("Save Changes");

        saveButton.setPrefSize(145, 42);
        saveButton.setStyle(
                "-fx-background-color: #183D32;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;"
        );

        cancelButton.setOnAction(e -> goBack());
        saveButton.setOnAction(e -> saveChanges());

        HBox buttons = new HBox(
                12,
                cancelButton,
                saveButton
        );

        buttons.setAlignment(Pos.CENTER_RIGHT);

        formCard.getChildren().addAll(
                typeSection,
                grid,
                buttons
        );

        content.getChildren().addAll(header, formCard);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.getStyleClass().add("app-scroll-pane");
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        scrollPane.setStyle(
                "-fx-background: #F5F3EC;" +
                "-fx-background-color: transparent;"
        );

        root.setCenter(scrollPane);

        loadCategories();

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

            if (report.getCategory() != null) {
                categoryBox.setValue(
                        report.getCategory().getName()
                );
            }
        });

        task.setOnFailed(e -> showMessage(
                "Database Error",
                "Could not load categories.\n" +
                task.getException().getMessage()
        ));

        Thread thread = new Thread(task, "edit-category-loader");
        thread.setDaemon(true);
        thread.start();
    }

    private void loadExistingPhoto() {

        String imagePath = report.getImagePath();

        if (imagePath == null || imagePath.isBlank()) {
            photoNameLabel.setText("No photo attached");
            return;
        }

        File file = new File(imagePath);

        if (!file.exists()) {
            photoNameLabel.setText("Existing photo unavailable");
            return;
        }

        Image image = new Image(file.toURI().toString());

        if (!image.isError()) {
            photoPreview.setImage(image);
            photoNameLabel.setText(file.getName());
        }
    }

    private void choosePhoto() {

        FileChooser chooser = new FileChooser();

        chooser.setTitle("Choose Replacement Photo");

        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Image Files",
                        "*.png",
                        "*.jpg",
                        "*.jpeg"
                )
        );

        File file = chooser.showOpenDialog(stage);

        if (file == null) {
            return;
        }

        try {

            Image image = new Image(file.toURI().toString());

            if (image.isError()) {
                showMessage(
                        "Invalid Image",
                        "The selected image could not be loaded."
                );
                return;
            }

            selectedPhoto = file;
            photoPreview.setImage(image);
            photoNameLabel.setText(file.getName());

        } catch (Exception e) {

            showMessage(
                    "Error",
                    "Unable to load the selected image."
            );
        }
    }

    private void saveChanges() {

        if (titleField.getText().isBlank()
                || categoryBox.getValue() == null
                || datePicker.getValue() == null
                || locationField.getText().isBlank()
                || descriptionArea.getText().isBlank()) {

            showMessage(
                    "Missing Information",
                    "Please complete all required fields marked with *."
            );

            return;
        }

        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            showMessage(
                    "Session Error",
                    "You must be logged in to edit this report."
            );
            return;
        }

        // Capture form values before starting the background task.
        String title = titleField.getText().trim();
        String categoryName = categoryBox.getValue();
        String color = colorField.getText().trim();
        String brand = brandField.getText().trim();
        String location = locationField.getText().trim();
        String description = descriptionArea.getText().trim();
        String features = featuresArea.getText().trim();

        java.time.LocalDate itemDate = datePicker.getValue();

        String imagePath = selectedPhoto == null
                ? report.getImagePath()
                : selectedPhoto.getAbsolutePath();

        saveButton.setDisable(true);
        saveButton.setText("Saving...");

        Task<ItemReport> task = new Task<>() {

            @Override
            protected ItemReport call() throws Exception {

                Category category = categoryService
                        .findByName(categoryName)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "The selected category no longer exists."
                                )
                        );

                ItemReport updatedReport;

                if (report instanceof LostReport) {
                    updatedReport = new LostReport();
                } else {
                    updatedReport = new FoundReport();
                }

                updatedReport.setTitle(title);
                updatedReport.setCategory(category);
                updatedReport.setColor(color);
                updatedReport.setBrand(brand);
                updatedReport.setItemDate(itemDate);
                updatedReport.setLocation(location);
                updatedReport.setDescription(description);
                updatedReport.setDistinguishingFeatures(features);
                updatedReport.setImagePath(imagePath);

                return itemReportService.updateReport(
                        report.getId(),
                        updatedReport,
                        currentUser
                );
            }
        };

        task.setOnSucceeded(e -> {

            saveButton.setDisable(false);
            saveButton.setText("Save Changes");

            showMessage(
                    "Report Updated",
                    "Your report has been successfully updated."
            );

            ItemDetailsScreen detailsScreen =
                    new ItemDetailsScreen(
                            stage,
                            task.getValue(),
                            returnTo
                    );

            stage.getScene().setRoot(detailsScreen.getView());
        });

        task.setOnFailed(e -> {

            saveButton.setDisable(false);
            saveButton.setText("Save Changes");

            Throwable error = task.getException();

            showMessage(
                    "Update Failed",
                    error == null
                            ? "An unexpected error occurred."
                            : error.getMessage()
            );
        });

        Thread thread = new Thread(task, "edit-report-task");
        thread.setDaemon(true);
        thread.start();
    }

    private void goBack() {

        ItemDetailsScreen screen =
                new ItemDetailsScreen(stage, report, returnTo);

        stage.getScene().setRoot(screen.getView());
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

    private void handleNavigation(String page) {

        switch (page) {

            case "Dashboard":
                DashboardScreen dashboard = new DashboardScreen(stage);
                stage.getScene().setRoot(dashboard.getView());
                break;

            case "Lost Items":
                LostItemsScreen lost = new LostItemsScreen(stage);
                stage.getScene().setRoot(lost.getView());
                break;

            case "Found Items":
                FoundItemsScreen found = new FoundItemsScreen(stage);
                stage.getScene().setRoot(found.getView());
                break;

            case "Report Item":
                ReportItemScreen reportScreen =
                        new ReportItemScreen(stage);

                stage.getScene().setRoot(reportScreen.getView());
                break;

            case "Claims":
                ClaimsScreen claims = new ClaimsScreen(stage);
                stage.getScene().setRoot(claims.getView());
                break;

            case "Notifications":
                NotificationsScreen notifications =
                        new NotificationsScreen(stage);

                stage.getScene().setRoot(notifications.getView());
                break;

            case "Profile":
                ProfileScreen profile = new ProfileScreen(stage);
                stage.getScene().setRoot(profile.getView());
                break;

            case "Settings":
                SettingsScreen settings = new SettingsScreen(stage);
                stage.getScene().setRoot(settings.getView());
                break;

            case "Logout":
                LoginScreen login = new LoginScreen(stage);
                stage.getScene().setRoot(login.getView());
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
