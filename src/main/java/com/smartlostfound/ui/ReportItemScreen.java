
package com.smartlostfound.ui;

import java.io.File;
import java.util.List;
import java.util.Locale;
import java.text.MessageFormat;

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
import javafx.scene.control.DialogPane;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import com.smartlostfound.util.LanguageManager;
import javafx.geometry.NodeOrientation;
import com.smartlostfound.util.AppDialog;

public class ReportItemScreen {

    private Stage stage;
    private BorderPane root;

    private ComboBox<String> reportTypeBox;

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
        root.getStylesheets().add(
            getClass().getResource("/css/app.css").toExternalForm()
        );
        root.setStyle("-fx-background-color: #F5F3EC;");

        NodeOrientation orientation = LanguageManager.isArabic()
                ? NodeOrientation.RIGHT_TO_LEFT
                : NodeOrientation.LEFT_TO_RIGHT;

        root.setNodeOrientation(orientation);

        // Sidebar
        Sidebar sidebar = new Sidebar(
            "Report Item",
            page -> handleNavigation(page)
        );

        root.setLeft(sidebar);

        // Main content
        VBox content = new VBox(22);
        content.setPadding(new Insets(35, 40, 35, 40));
        content.setNodeOrientation(orientation);

        // Header
        Label title = new Label(LanguageManager.get("report.title"));
        title.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label subtitle = new Label(
            LanguageManager.get("report.subtitle")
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
        Label typeLabel = createSectionTitle(
            LanguageManager.get("report.type")
        );

        reportTypeBox = new ComboBox<>();

        reportTypeBox.getItems().addAll(
            LanguageManager.get("report.lostRadio"),
            LanguageManager.get("report.foundRadio")
        );

        reportTypeBox.setValue(
            LanguageManager.get("report.lostRadio")
        );

        reportTypeBox.setMaxWidth(260);
        reportTypeBox.setPrefHeight(42);
        reportTypeBox.getStyleClass().add("form-combo");

        // Form fields
        titleField = new TextField();
        titleField.setPromptText(
            LanguageManager.get("report.titlePrompt")
        );
        styleField(titleField);

        categoryBox = new ComboBox<>();
        categoryBox.getStyleClass().add("form-combo");
        categoryBox.setPromptText(
            LanguageManager.get("report.categoryPrompt")
        );
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        categoryBox.setPrefHeight(42);

        colorField = new TextField();
        colorField.setPromptText(
            LanguageManager.get("report.colorPrompt")
        );
        styleField(colorField);

        brandField = new TextField();
        brandField.setPromptText(
            LanguageManager.get("report.brandPrompt")
        );
        styleField(brandField);

        datePicker = new DatePicker();
        datePicker.setPromptText(
            LanguageManager.get("report.datePrompt")
        );
        datePicker.getStyleClass().add("form-date-picker");
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setPrefHeight(42);

        locationField = new TextField();
        locationField.setPromptText(
            LanguageManager.get("report.locationPrompt")
        );
        styleField(locationField);

        Button chooseLocationButton = new Button(
            LanguageManager.get("report.selectOnMap")
        );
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

        mapSelectionLabel = new Label(
            LanguageManager.get("report.noMapLocation")
        );
        mapSelectionLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #78877F;"
        );

        VBox locationContainer = new VBox(7, locationInput, mapSelectionLabel);

        descriptionArea = new TextArea();
        descriptionArea.setPromptText(
            LanguageManager.get("report.descriptionPrompt")
        );
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setWrapText(true);
        styleTextArea(descriptionArea);

        featuresArea = new TextArea();
        featuresArea.setPromptText(
            LanguageManager.get("report.featuresPrompt")
        );
        featuresArea.setPrefRowCount(3);
        featuresArea.setWrapText(true);
        styleTextArea(featuresArea);

        descriptionArea.getStyleClass().add("form-text-area");
        featuresArea.getStyleClass().add("form-text-area");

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

        grid.add(
            createFormField(
                LanguageManager.get("report.titleField"),
                titleField
            ),
            0, 0
        );

        grid.add(
            createFormField(
                LanguageManager.get("report.category"),
                categoryBox
            ),
            1, 0
        );

        grid.add(
            createFormField(
                LanguageManager.get("report.color"),
                colorField
            ),
            0, 1
        );

        grid.add(
            createFormField(
                LanguageManager.get("report.brand"),
                brandField
            ),
            1, 1
        );

        grid.add(
            createFormField(
                LanguageManager.get("report.date"),
                datePicker
            ),
            0, 2
        );

        grid.add(
            createFormField(
                LanguageManager.get("report.location"),
                locationContainer
            ),
            1, 2
        );

        grid.add(
            createFormField(
                LanguageManager.get("report.description"),
                descriptionArea
            ),
            0, 3, 2, 1
        );

        grid.add(
            createFormField(
                LanguageManager.get("report.features"),
                featuresArea
            ),
            0, 4, 2, 1
        );

        // Photo selection
        photoPreview = new ImageView();
        photoPreview.setFitWidth(100);
        photoPreview.setFitHeight(100);
        photoPreview.setPreserveRatio(true);

        Label photoPlaceholder = new Label(
            LanguageManager.get("report.noPhoto")
        );

        photoPlaceholder.setStyle(
            "-fx-text-fill: #78877F;" +
            "-fx-font-size: 12px;"
        );

        photoNameLabel = photoPlaceholder;

        Button choosePhotoButton = new Button(
            LanguageManager.get("report.choosePhoto")
        );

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
            createFormField(
                LanguageManager.get("report.photo"),
                photoBox
            ),
            0, 5, 2, 1
        );

        // Buttons
        submitButton = new Button(
            LanguageManager.get("report.submit")
        );

        submitButton.setPrefSize(145, 42);
        submitButton.setStyle(
            "-fx-background-color: #183D32;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        Button clearButton = new Button(
            LanguageManager.get("report.clear")
        );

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

        HBox buttons = new HBox(
            12,
            clearButton,
            submitButton
        );

        buttons.setAlignment(Pos.CENTER_RIGHT);

        formCard.getChildren().addAll(
            typeLabel,
            reportTypeBox,
            grid,
            buttons
        );

        content.getChildren().addAll(header, formCard);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.getStyleClass().add("app-scroll-pane");
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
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
                    .map(category -> translateCategoryName(category.getName()))
                    .toList()
            );
        });

        task.setOnFailed(e -> {
            Throwable error = task.getException();

            showMessage(
                LanguageManager.get("report.databaseError"),
                LanguageManager.get("report.categoryLoadError") +
                    (error == null ? "" : "\n" + error.getMessage())
            );
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private String translateCategoryName(String categoryName) {

        if (categoryName == null) {
            return "";
        }

        return switch (categoryName) {
            case "Electronics" ->
                LanguageManager.get("found.electronics");
            case "Personal Belongings" ->
                LanguageManager.get("found.personalBelongings");
            case "Documents & Accessories" ->
                LanguageManager.get("found.documentsAccessories");
            default -> categoryName;
        };
    }

    private String getOriginalCategoryName(String displayedName) {

        if (displayedName == null) {
            return null;
        }

        if (displayedName.equals(LanguageManager.get("found.electronics"))) {
            return "Electronics";
        }

        if (displayedName.equals(
                LanguageManager.get("found.personalBelongings"))) {
            return "Personal Belongings";
        }

        if (displayedName.equals(
                LanguageManager.get("found.documentsAccessories"))) {
            return "Documents & Accessories";
        }

        return displayedName;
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

        dialog.setTitle(
            LanguageManager.get("report.mapDialogTitle")
        );

        dialog.setHeaderText(
            LanguageManager.get("report.mapDialogHeader")
        );

        ButtonType useLocationButton = new ButtonType(
            LanguageManager.get("report.useLocation"),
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

        useButton.setDisable(!picker.hasSelection());

        picker.selectionAvailableProperty().addListener(
            (observable, oldValue, newValue) ->
                useButton.setDisable(!newValue)
        );

        dialog.showAndWait().ifPresent(result -> {

            if (result == useLocationButton && picker.hasSelection()) {

                selectedLatitude = picker.getLatitude();
                selectedLongitude = picker.getLongitude();

                mapSelectionLabel.setText(
                    String.format(
                        Locale.US,
                        LanguageManager.get("report.mapLocationSelected"),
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

        fileChooser.setTitle(
            LanguageManager.get("report.choosePhotoTitle")
        );

        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                LanguageManager.get("report.imageFiles"),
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
                    showMessage(
                        LanguageManager.get("report.invalidImage"),
                        LanguageManager.get("report.invalidImageMessage")
                    );
                    return;
                }

                selectedPhoto = file;
                photoPreview.setImage(image);
                photoNameLabel.setText(file.getName());

            } catch (Exception e) {

                showMessage(
                    LanguageManager.get("report.error"),
                    LanguageManager.get("report.imageLoadError")
                );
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
                LanguageManager.get("report.missingInfo"),
                LanguageManager.get("report.missingInfoMessage")
            );

            return;
        }

        // Make sure a user is logged in
        User currentUser = AppSession.getCurrentUser();

        if (currentUser == null) {
            showMessage(
                LanguageManager.get("report.sessionError"),
                LanguageManager.get("report.loginRequired")
            );
            return;
        }

        boolean isLostReport = reportTypeBox.getValue().equals(
            LanguageManager.get("report.lostRadio")
        );

        // Capture form values before starting the background task.
        String title = titleField.getText().trim();
        String categoryName = getOriginalCategoryName(categoryBox.getValue());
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
        submitButton.setText(
            LanguageManager.get("report.submitting")
        );

        // First check for similar reports. No report is saved at this stage.
        Task<ReportSubmissionCheck> checkTask = new Task<>() {

            @Override
            protected ReportSubmissionCheck call() throws Exception {

                Category category = categoryService.findByName(categoryName)
                    .orElseThrow(() ->
                        new IllegalArgumentException(
                            LanguageManager.get("report.categoryMissing")
                        )
                    );

                ItemReport report;

                if (isLostReport) {
                    report = new LostReport();
                } else {
                    report = new FoundReport();
                }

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

                List<ItemReportService.DuplicateMatch> duplicates =
                    itemReportService.findPotentialDuplicates(report);

                return new ReportSubmissionCheck(report, duplicates);
            }
        };

        checkTask.setOnSucceeded(e -> {

            ReportSubmissionCheck result = checkTask.getValue();

            if (result == null || result.getDuplicates().isEmpty()) {
                saveReport(result == null ? null : result.getReport(),
                        currentUser, isLostReport);
                return;
            }

            if (confirmDuplicateSubmission(result.getDuplicates())) {
                saveReport(result.getReport(), currentUser, isLostReport);
            } else {
                resetSubmittingState();
            }
        });

        checkTask.setOnFailed(e -> {

            Throwable error = checkTask.getException();
            resetSubmittingState();

            showMessage(
                LanguageManager.get("report.failed"),
                error == null
                    ? LanguageManager.get("report.unexpectedError")
                    : error.getMessage()
            );
        });

        Thread thread = new Thread(checkTask);
        thread.setDaemon(true);
        thread.start();
    }

    private boolean confirmDuplicateSubmission(
            List<ItemReportService.DuplicateMatch> duplicates) {

        StringBuilder details = new StringBuilder();

        for (int i = 0; i < duplicates.size(); i++) {

            ItemReportService.DuplicateMatch match = duplicates.get(i);
            ItemReport existing = match.getReport();

            String reportType = existing.getReportType()
                    == com.smartlostfound.model.enums.ReportType.LOST
                    ? LanguageManager.get("report.lostRadio")
                    : LanguageManager.get("report.foundRadio");

            String category = existing.getCategory() == null
                    ? ""
                    : translateCategoryName(existing.getCategory().getName());

            String date = existing.getItemDate() == null
                    ? ""
                    : existing.getItemDate().toString();

            String line = MessageFormat.format(
                LanguageManager.get("report.duplicateMatchLine"),
                match.getSimilarity(),
                existing.getTitle(),
                reportType,
                category,
                date,
                existing.getLocation()
            );

            details.append(i + 1)
                   .append(". ")
                   .append(line)
                   .append("\n\n");
        }

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(LanguageManager.get("report.duplicateWarning"));
        dialog.setResizable(true);

        DialogPane pane = dialog.getDialogPane();

        pane.setStyle(
            "-fx-background-color: #F5F3EC;" +
            "-fx-border-color: #DCE4DD;" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 18;"
        );

        pane.setNodeOrientation(
            LanguageManager.isArabic()
                ? NodeOrientation.RIGHT_TO_LEFT
                : NodeOrientation.LEFT_TO_RIGHT
        );

        Label header = new Label(
            LanguageManager.get("report.duplicateHeader")
        );
        header.setWrapText(true);
        header.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        Label introduction = new Label(
            LanguageManager.get("report.duplicateMessage")
        );
        introduction.setWrapText(true);
        introduction.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #34483E;"
        );

        TextArea duplicateDetails = new TextArea(details.toString().trim());
        duplicateDetails.setEditable(false);
        duplicateDetails.setWrapText(true);
        duplicateDetails.setFocusTraversable(false);
        duplicateDetails.setPrefColumnCount(58);
        duplicateDetails.setPrefRowCount(
            Math.min(Math.max(duplicates.size() * 3, 5), 12)
        );
        duplicateDetails.setMaxWidth(Double.MAX_VALUE);
        duplicateDetails.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #34483E;" +
            "-fx-control-inner-background: #FFFFFF;" +
            "-fx-border-color: #DCE4DD;" +
            "-fx-border-radius: 7;" +
            "-fx-background-radius: 7;"
        );

        Label confirmation = new Label(
            LanguageManager.get("report.duplicateContinue")
        );
        confirmation.setWrapText(true);
        confirmation.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #183D32;"
        );

        VBox content = new VBox(
            12,
            header,
            introduction,
            duplicateDetails,
            confirmation
        );
        content.setPadding(new Insets(8, 4, 4, 4));
        content.setPrefWidth(560);

        pane.setContent(content);
        pane.setPrefWidth(620);

        ButtonType cancelButton = new ButtonType(
            LanguageManager.get("report.duplicateCancel"),
            ButtonBar.ButtonData.CANCEL_CLOSE
        );

        ButtonType continueButton = new ButtonType(
            LanguageManager.get("report.duplicateSubmitAnyway"),
            ButtonBar.ButtonData.OK_DONE
        );

        pane.getButtonTypes().setAll(
            cancelButton,
            continueButton
        );

        Button cancel = (Button) pane.lookupButton(cancelButton);
        cancel.setStyle(
            "-fx-background-color: #E8EAE4;" +
            "-fx-text-fill: #34483E;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 9 18;"
        );

        Button submit = (Button) pane.lookupButton(continueButton);
        submit.setStyle(
            "-fx-background-color: #183D32;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 9 18;"
        );

        submit.setDefaultButton(true);
        cancel.setCancelButton(true);

        return dialog.showAndWait().orElse(cancelButton) == continueButton;
    }

    private void saveReport(
            ItemReport report,
            User currentUser,
            boolean isLostReport) {

        if (report == null) {
            resetSubmittingState();
            showMessage(
                LanguageManager.get("report.failed"),
                LanguageManager.get("report.unexpectedError")
            );
            return;
        }

        Task<Void> saveTask = new Task<>() {

            @Override
            protected Void call() throws Exception {
                itemReportService.createReport(report, currentUser);
                return null;
            }
        };

        saveTask.setOnSucceeded(e -> {

            resetSubmittingState();

            showMessage(
                LanguageManager.get("report.submitted"),
                LanguageManager.get(
                    isLostReport
                        ? "report.lostSuccess"
                        : "report.foundSuccess"
                )
            );

            if (isLostReport) {
                LostItemsScreen screen = new LostItemsScreen(stage);
                stage.getScene().setRoot(screen.getView());
            } else {
                FoundItemsScreen screen = new FoundItemsScreen(stage);
                stage.getScene().setRoot(screen.getView());
            }
        });

        saveTask.setOnFailed(e -> {

            Throwable error = saveTask.getException();
            resetSubmittingState();

            showMessage(
                LanguageManager.get("report.failed"),
                error == null
                    ? LanguageManager.get("report.unexpectedError")
                    : error.getMessage()
            );
        });

        Thread thread = new Thread(saveTask);
        thread.setDaemon(true);
        thread.start();
    }

    private void resetSubmittingState() {

        submitting.set(false);
        submitButton.setText(
            LanguageManager.get("report.submit")
        );
    }

    private static final class ReportSubmissionCheck {

        private final ItemReport report;
        private final List<ItemReportService.DuplicateMatch> duplicates;

        private ReportSubmissionCheck(
                ItemReport report,
                List<ItemReportService.DuplicateMatch> duplicates) {
            this.report = report;
            this.duplicates = duplicates;
        }

        private ItemReport getReport() {
            return report;
        }

        private List<ItemReportService.DuplicateMatch> getDuplicates() {
            return duplicates;
        }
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
        mapSelectionLabel.setText(
            LanguageManager.get("report.noMapLocation")
        );
        mapSelectionLabel.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #78877F;"
        );
        descriptionArea.clear();
        featuresArea.clear();

        reportTypeBox.setValue(
            LanguageManager.get("report.lostRadio")
        );

        selectedPhoto = null;
        photoPreview.setImage(null);

        photoNameLabel.setText(
            LanguageManager.get("report.noPhoto")
        );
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
                    LanguageManager.get("report.navigation"),
                    page + " " +
                        LanguageManager.get("report.screenComingSoon")
                );
        }
    }

    private void showMessage(String title, String message) {
        AppDialog.showInfo(title, message);
    }

    public BorderPane getView() {
        return root;
    }
}
