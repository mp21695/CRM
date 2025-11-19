package com.crm.controller;

import com.crm.dao.CustomerDAO;
import com.crm.dao.FollowUpDAO;
import com.crm.model.Customer;
import com.crm.model.FollowUp;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.util.List;

public class FollowUpController {

    @FXML private ComboBox<Customer> customerCombo;
    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private DatePicker scheduledDatePicker;
    @FXML private TextField scheduledTimeField;
    @FXML private ComboBox<String> priorityCombo;
    @FXML private ComboBox<String> statusCombo;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    private FollowUp followUp;
    private MainController mainController;
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final FollowUpDAO followUpDAO = new FollowUpDAO();
    private boolean isEditMode = false;

    @FXML
    public void initialize() {
        loadCustomers();

        // Setup priority combo
        priorityCombo.setItems(FXCollections.observableArrayList("LOW", "MEDIUM", "HIGH", "URGENT"));
        priorityCombo.setValue("MEDIUM");

        // Setup status combo
        statusCombo.setItems(FXCollections.observableArrayList("PENDING", "COMPLETED", "CANCELLED"));
        statusCombo.setValue("PENDING");

        // Set default date to tomorrow
        scheduledDatePicker.setValue(java.time.LocalDate.now().plusDays(1));

        // Set default time
        scheduledTimeField.setText("10:00");
        scheduledTimeField.setPromptText("HH:mm (24-hour)");
    }

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    public void setFollowUp(FollowUp followUp) {
        this.followUp = followUp;
        this.isEditMode = true;
        populateFields();
    }

    private void loadCustomers() {
        List<Customer> customers = customerDAO.getAllCustomers();
        customerCombo.setItems(FXCollections.observableArrayList(customers));

        // Custom display for customer combo
        customerCombo.setCellFactory(lv -> new ListCell<Customer>() {
            @Override
            protected void updateItem(Customer customer, boolean empty) {
                super.updateItem(customer, empty);
                setText(empty || customer == null ? null : customer.getFullName());
            }
        });

        customerCombo.setButtonCell(new ListCell<Customer>() {
            @Override
            protected void updateItem(Customer customer, boolean empty) {
                super.updateItem(customer, empty);
                setText(empty || customer == null ? null : customer.getFullName());
            }
        });
    }

    private void populateFields() {
        if (followUp != null) {
            // Find and set customer
            for (Customer c : customerCombo.getItems()) {
                if (c.getCustomerId().equals(followUp.getCustomer().getCustomerId())) {
                    customerCombo.setValue(c);
                    break;
                }
            }

            titleField.setText(followUp.getTitle());
            descriptionArea.setText(
                    followUp.getDescription() != null ? followUp.getDescription() : ""
            );

            LocalDateTime scheduled = followUp.getScheduledDate();
            scheduledDatePicker.setValue(scheduled.toLocalDate());
            scheduledTimeField.setText(String.format("%02d:%02d", scheduled.getHour(), scheduled.getMinute()));

            priorityCombo.setValue(followUp.getPriority());
            statusCombo.setValue(followUp.getStatus());
        }
    }

    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }

        try {
            if (isEditMode) {
                updateFollowUp();
            } else {
                createFollowUp();
            }

            // Refresh main controller if available
            if (mainController != null) {
                mainController.loadFollowUps();
            }

            closeWindow();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Error", "Could not save follow-up: " + e.getMessage());
        }
    }

    private void createFollowUp() {
        FollowUp newFollowUp = new FollowUp();
        setFollowUpData(newFollowUp);
        followUpDAO.saveFollowUp(newFollowUp);
        showInfo("Success", "Follow-up scheduled successfully!");
    }

    private void updateFollowUp() {
        FollowUp oldData = new FollowUp();
        oldData.setFollowUpId(followUp.getFollowUpId());
        oldData.setStatus(followUp.getStatus());
        oldData.setScheduledDate(followUp.getScheduledDate());

        setFollowUpData(followUp);

        fireBeforeUpdateTrigger(oldData, followUp);

        followUpDAO.updateFollowUp(followUp);
        showInfo("Success", "Follow-up updated successfully!");
    }

    private void setFollowUpData(FollowUp fu) {
        fu.setCustomer(customerCombo.getValue());
        fu.setTitle(titleField.getText().trim());
        String desc = descriptionArea.getText();
        fu.setDescription(desc != null ? desc.trim() : "");
        fu.setScheduledDate(parseDateTime());
        fu.setPriority(priorityCombo.getValue());
        fu.setStatus(statusCombo.getValue());

        // CRITICAL FIX: Set followUpType (NOT NULL in database)
        if (fu.getFollowUpType() == null || fu.getFollowUpType().trim().isEmpty()) {
            fu.setFollowUpType("GENERAL");
        }

        // Set completed date if status is COMPLETED
        if (statusCombo.getValue().equals("COMPLETED") && fu.getCompletedDate() == null) {
            fu.setCompletedDate(LocalDateTime.now());
        }

        // CRITICAL FIX: Set createdDate for new records
        if (fu.getCreatedDate() == null) {
            fu.setCreatedDate(LocalDateTime.now());
        }
    }

    private LocalDateTime parseDateTime() {
        java.time.LocalDate date = scheduledDatePicker.getValue();
        String timeStr = scheduledTimeField.getText().trim();

        try {
            String[] parts = timeStr.split(":");
            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);

            return LocalDateTime.of(date.getYear(), date.getMonth(), date.getDayOfMonth(), hour, minute);
        } catch (Exception e) {
            return LocalDateTime.of(date.getYear(), date.getMonth(), date.getDayOfMonth(), 10, 0);
        }
    }

    private boolean validateInput() {
        StringBuilder errors = new StringBuilder();

        if (customerCombo.getValue() == null) {
            errors.append("- Customer is required\n");
        }
        if (titleField.getText().trim().isEmpty()) {
            errors.append("- Title is required\n");
        }
        if (scheduledDatePicker.getValue() == null) {
            errors.append("- Scheduled date is required\n");
        }
        if (scheduledTimeField.getText().trim().isEmpty()) {
            errors.append("- Scheduled time is required\n");
        } else if (!isValidTime(scheduledTimeField.getText().trim())) {
            errors.append("- Invalid time format (use HH:mm)\n");
        }

        if (errors.length() > 0) {
            showError("Validation Error", "Please fix the following errors:\n\n" + errors.toString());
            return false;
        }

        return true;
    }

    private boolean isValidTime(String time) {
        try {
            String[] parts = time.split(":");
            if (parts.length != 2) return false;

            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);

            return hour >= 0 && hour < 24 && minute >= 0 && minute < 60;
        } catch (Exception e) {
            return false;
        }
    }

    @FXML
    private void handleCancel() {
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

    private void fireBeforeUpdateTrigger(FollowUp oldData, FollowUp newData) {
        // Simulate trigger: FOR EACH ROW BEFORE UPDATE
        if (!oldData.getStatus().equals(newData.getStatus()) &&
                newData.getStatus().equals("COMPLETED")) {

            newData.setCompletedDate(LocalDateTime.now());
        }

        // Prevent invalid date modifications
        if (newData.getScheduledDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Cannot schedule a follow-up in the past!");
        }
    }
}