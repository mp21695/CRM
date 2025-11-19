package com.crm.controller;

import com.crm.dao.CustomerDAO;
import com.crm.dao.InteractionDAO;
import com.crm.model.Customer;
import com.crm.model.Interaction;
import com.crm.model.InteractionType;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import java.io.File;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import javafx.stage.FileChooser;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

public class InteractionController {


    @FXML private ComboBox<Customer> customerCombo;
    @FXML private ComboBox<InteractionType> typeCombo;
    @FXML private DatePicker interactionDatePicker;
    @FXML private TextField interactionTimeField;
    @FXML private TextField subjectField; // May be null if not in FXML
    @FXML private TextField outcomeField;
    @FXML private TextField createdByField;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private Interaction interaction;
    private MainController mainController;
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final InteractionDAO interactionDAO = new InteractionDAO();
    private boolean isEditMode = false;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");


    private void exportInteractionsToCSV(List<Interaction> list, File file) {
        try (PrintWriter pw = new PrintWriter(file, "UTF-8")) {
            pw.println("ID,Customer,Type,Date,Outcome");

            for (Interaction i : list) {
                pw.println(
                        i.getInteractionId() + "," +
                                "\"" + i.getCustomer().getFullName() + "\"," +
                                "\"" + i.getInteractionType().toString() + "\"," +
                                i.getInteractionDate().toString() + "," +
                                "\"" + i.getOutcome() + "\""
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
            showError("Error", "Could not save file: " + e.getMessage());
        }
    }

    @FXML
    public void initialize() {
        System.out.println("InteractionController initialized"); // Debug
        loadCustomers();

        // Setup interaction type combo
        typeCombo.setItems(FXCollections.observableArrayList(InteractionType.values()));
        typeCombo.setValue(InteractionType.CALL);

        // Set default date and time
        interactionDatePicker.setValue(LocalDate.now());
        interactionTimeField.setText(LocalTime.now().format(TIME_FORMATTER));
        interactionTimeField.setPromptText("HH:mm (24-hour format)");
        createdByField.setText("System User"); // Default user

        // Check if subjectField exists in FXML
        if (subjectField == null) {
            System.out.println("WARNING: subjectField not found in FXML!");
        }
    }

    private void loadCustomers() {
        List<Customer> customers = customerDAO.getAllCustomers();
        customerCombo.setItems(FXCollections.observableArrayList(customers));

        // Custom display for customer combo
        customerCombo.setCellFactory(lv -> new ListCell<Customer>() {
            @Override
            protected void updateItem(Customer customer, boolean empty) {
                super.updateItem(customer, empty);
                if (empty || customer == null) {
                    setText(null);
                } else {
                    setText(customer.getFullName() + " (" + customer.getCompany() + ")");
                }
            }
        });

        customerCombo.setButtonCell(new ListCell<Customer>() {
            @Override
            protected void updateItem(Customer customer, boolean empty) {
                super.updateItem(customer, empty);
                if (empty || customer == null) {
                    setText(null);
                } else {
                    setText(customer.getFullName() + " (" + customer.getCompany() + ")");
                }
            }
        });
    }

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    public void setInteraction(Interaction interaction) {
        this.interaction = interaction;
        this.isEditMode = true;
        populateFields();
    }

    private void populateFields() {
        if (interaction != null) {
            customerCombo.setValue(interaction.getCustomer());
            typeCombo.setValue(interaction.getInteractionType());

            // Only set subject if field exists
            if (subjectField != null && interaction.getSubject() != null) {
                subjectField.setText(interaction.getSubject());
            }

            outcomeField.setText(interaction.getOutcome());
            createdByField.setText(interaction.getCreatedBy());

            LocalDateTime dt = interaction.getInteractionDate();
            interactionDatePicker.setValue(dt.toLocalDate());
            interactionTimeField.setText(dt.toLocalTime().format(TIME_FORMATTER));

            customerCombo.setDisable(true);
            saveButton.setText("Update Interaction");
        }
    }

    @FXML
    private void handleSave() {
        System.out.println("handleSave called!"); // Debug

        if (validateInput()) {
            try {
                if (interaction == null) {
                    interaction = new Interaction();
                }

                // Build the LocalDateTime
                LocalDate date = interactionDatePicker.getValue();
                LocalTime time = LocalTime.parse(interactionTimeField.getText().trim(), TIME_FORMATTER);
                LocalDateTime interactionDateTime = LocalDateTime.of(date, time);

                interaction.setCustomer(customerCombo.getValue());
                interaction.setInteractionType(typeCombo.getValue());
                interaction.setInteractionDate(interactionDateTime);

                // CRITICAL FIX: Handle subject field
                if (subjectField != null && !subjectField.getText().trim().isEmpty()) {
                    interaction.setSubject(subjectField.getText().trim());
                } else {
                    // Generate a default subject if field is missing
                    String defaultSubject = typeCombo.getValue().toString() + " with " +
                            customerCombo.getValue().getFullName();
                    interaction.setSubject(defaultSubject);
                    System.out.println("Using default subject: " + defaultSubject);
                }

                interaction.setNotes("");
                interaction.setOutcome(outcomeField.getText().trim());
                interaction.setCreatedBy(createdByField.getText().trim());

                System.out.println("Attempting to save interaction..."); // Debug

                if (isEditMode) {
                    interactionDAO.updateInteraction(interaction);
                    showInfo("Success", "Interaction updated successfully.");
                } else {
                    interactionDAO.saveInteraction(interaction);
                    showInfo("Success", "Interaction saved successfully.");
                }

                if (mainController != null) {
                    mainController.loadInteractions();
                    mainController.loadDashboardData();
                }

                closeWindow();
            } catch (Exception e) {
                e.printStackTrace();
                System.err.println("Error saving interaction: " + e.getMessage());
                showError("Database Error", "Failed to save/update interaction: " + e.getMessage());
            }
        } else {
            System.out.println("Validation failed!"); // Debug
        }
    }

    private boolean validateInput() {
        StringBuilder errors = new StringBuilder();

        if (customerCombo.getValue() == null) {
            errors.append("- Customer must be selected\n");
        }
        if (typeCombo.getValue() == null) {
            errors.append("- Interaction Type must be selected\n");
        }
        if (interactionDatePicker.getValue() == null) {
            errors.append("- Date must be selected\n");
        }

        // Validate time format
        String timeText = interactionTimeField.getText().trim();
        if (timeText.isEmpty()) {
            errors.append("- Time is required\n");
        } else {
            try {
                LocalTime.parse(timeText, TIME_FORMATTER);
            } catch (Exception e) {
                errors.append("- Invalid time format (use HH:mm, e.g., 14:30)\n");
            }
        }

        // Only validate subject if the field exists in FXML
        if (subjectField != null && subjectField.getText().trim().isEmpty()) {
            errors.append("- Subject is required\n");
        }

        if (errors.length() > 0) {
            showError("Validation Error", "Please fix the following errors:\n\n" + errors.toString());
            return false;
        }

        return true;
    }

    @FXML
    private void handleCancel() {
        System.out.println("handleCancel called!"); // Debug
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleGenerateInteractionReport() {
        // choose dates
        DatePicker startPicker = new DatePicker();
        DatePicker endPicker = new DatePicker();

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Generate Interaction Report");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Start Date:"), 0, 0);
        grid.add(startPicker, 1, 0);

        grid.add(new Label("End Date:"), 0, 1);
        grid.add(endPicker, 1, 1);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (!result.isPresent() || result.get() != ButtonType.OK) return;

        LocalDate start = startPicker.getValue();
        LocalDate end = endPicker.getValue();

        if (start == null || end == null) {
            showError("Error", "Both dates are required.");
            return;
        }

        if (end.isBefore(start)) {
            showError("Error", "End date must be after start date.");
            return;
        }

        List<Interaction> data = interactionDAO.getInteractionsByDateRange(start, end);

        if (data.isEmpty()) {
            showInfo("No Data", "No interactions found for the selected range.");
            return;
        }

        // export file
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = fc.showSaveDialog(null);

        if (file == null) return;

        exportInteractionsToCSV(data, file);
        showInfo("Success", "Report saved successfully.");
    }
}