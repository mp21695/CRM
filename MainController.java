package com.crm.controller;

import com.crm.dao.CustomerDAO;
import com.crm.dao.FollowUpDAO;
import com.crm.dao.InteractionDAO;
import com.crm.model.Customer;
import com.crm.model.FollowUp;
import com.crm.model.Interaction;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import java.io.PrintWriter;

import java.io.File;

public class MainController {

    // Dashboard Labels
    @FXML private Label totalCustomersLabel;
    @FXML private Label pendingFollowUpsLabel;
    @FXML private Label overdueFollowUpsLabel;
    @FXML private Label recentInteractionsLabel;

    // Customer Tab
    @FXML private TextField customerSearchField;
    @FXML private TableView<Customer> customerTable;
    @FXML private TableColumn<Customer, Long> customerIdColumn;
    @FXML private TableColumn<Customer, String> customerNameColumn;
    @FXML private TableColumn<Customer, String> customerEmailColumn;
    @FXML private TableColumn<Customer, String> customerPhoneColumn;
    @FXML private TableColumn<Customer, String> customerCompanyColumn;
    @FXML private TableColumn<Customer, String> customerStatusColumn;

    // Interaction Tab
    @FXML private TableView<Interaction> interactionTable;
    @FXML private TableColumn<Interaction, Long> interactionIdColumn;
    @FXML private TableColumn<Interaction, String> interactionCustomerColumn;
    @FXML private TableColumn<Interaction, String> interactionTypeColumn;
    @FXML private TableColumn<Interaction, String> interactionDateColumn;
    @FXML private TableColumn<Interaction, String> interactionOutcomeColumn;

    // Follow-up Tab
    //@FXML private ComboBox<String> followUpFilterCombo;
    @FXML private TableView<FollowUp> followUpTable;
    @FXML private TableColumn<FollowUp, Long> followUpIdColumn;
    @FXML private TableColumn<FollowUp, String> followUpCustomerColumn;
    @FXML private TableColumn<FollowUp, String> followUpTitleColumn;
    @FXML private TableColumn<FollowUp, String> followUpDateColumn;
    @FXML private TableColumn<FollowUp, String> followUpPriorityColumn;
    @FXML private TableColumn<FollowUp, String> followUpStatusColumn;

    // DAOs
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final InteractionDAO interactionDAO = new InteractionDAO();
    private final FollowUpDAO followUpDAO = new FollowUpDAO();

    // Observable Lists
    private ObservableList<Customer> customerList = FXCollections.observableArrayList();
    private ObservableList<Interaction> interactionList = FXCollections.observableArrayList();
    private ObservableList<FollowUp> followUpList = FXCollections.observableArrayList();

    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");

    @FXML
    public void initialize() {
        setupCustomerTable();
        setupInteractionTable();
        setupFollowUpTable();

        loadDashboardData();
        loadCustomers();
        loadInteractions();
        loadFollowUps();

        // Add search listener
        customerSearchField.textProperty().addListener((observable, oldValue, newValue) -> searchCustomers());
    }

    private void setupCustomerTable() {
        customerIdColumn.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        customerNameColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getFullName()));
        customerEmailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        customerPhoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        customerCompanyColumn.setCellValueFactory(new PropertyValueFactory<>("company"));
        customerStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        customerTable.setItems(customerList);
    }

    private void setupInteractionTable() {
        interactionIdColumn.setCellValueFactory(new PropertyValueFactory<>("interactionId"));
        interactionCustomerColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getCustomer().getFullName()));

        // CORRECTED: Properly display InteractionType enum
        interactionTypeColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getInteractionType().getTypeName()));

        interactionDateColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getInteractionDate().format(dateFormatter)));
        interactionOutcomeColumn.setCellValueFactory(new PropertyValueFactory<>("outcome"));

        interactionTable.setItems(interactionList);
    }

    private void setupFollowUpTable() {
        // FIXED: Changed "id" to "followUpId" to match FollowUp model property
        followUpIdColumn.setCellValueFactory(new PropertyValueFactory<>("followUpId"));
        followUpCustomerColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getCustomer().getFullName()));
        followUpTitleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        followUpDateColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getScheduledDate().format(dateFormatter)));
        followUpPriorityColumn.setCellValueFactory(new PropertyValueFactory<>("priority"));
        followUpStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Add row coloring for overdue follow-ups
        followUpTable.setRowFactory(tv -> new TableRow<FollowUp>() {
            @Override
            protected void updateItem(FollowUp item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (item.isOverdue()) {
                    setStyle("-fx-background-color: #ffcccc;");
                } else if (item.getStatus().equals("COMPLETED")) {
                    setStyle("-fx-background-color: #ccffcc;");
                } else {
                    setStyle("");
                }
            }
        });

        followUpTable.setItems(followUpList);
    }
    /*
    private void setupFollowUpFilter() {
        followUpFilterCombo.setItems(FXCollections.observableArrayList(
                "All", "Pending", "Completed", "Overdue", "High Priority", "Upcoming (7 days)"
        ));
        followUpFilterCombo.setValue("All");
        followUpFilterCombo.setOnAction(e -> filterFollowUps());
    } */

    public void loadDashboardData() {
        long totalCustomers = customerDAO.getCustomerCount();
        long pendingFollowUps = followUpDAO.getPendingFollowUpCount();
        long overdueFollowUps = followUpDAO.getOverdueFollowUps().size();
        long recentInteractions = interactionDAO.getRecentInteractions(10).size();

        totalCustomersLabel.setText(String.valueOf(totalCustomers));
        pendingFollowUpsLabel.setText(String.valueOf(pendingFollowUps));
        overdueFollowUpsLabel.setText(String.valueOf(overdueFollowUps));
        recentInteractionsLabel.setText(String.valueOf(recentInteractions));
    }

    public void loadCustomers() {
        List<Customer> customers = customerDAO.getAllCustomers();
        customerList.clear();
        customerList.addAll(customers);
    }

    public void loadInteractions() {
        List<Interaction> interactions = interactionDAO.getAllInteractions();
        interactionList.clear();
        interactionList.addAll(interactions);
    }

    public void loadFollowUps() {
        List<FollowUp> followUps = followUpDAO.getAllFollowUps();
        followUpList.clear();
        followUpList.addAll(followUps);
    }

    private void searchCustomers() {
        String searchTerm = customerSearchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadCustomers();
        } else {
            List<Customer> results = customerDAO.searchCustomers(searchTerm);
            customerList.clear();
            customerList.addAll(results);
        }
    }

    private void exportInteractionsToCSV(List<Interaction> list, File file) {
        try (PrintWriter pw = new PrintWriter(file, "UTF-8")) {

            pw.println("ID,Customer,Type,Date,Outcome");

            for (Interaction i : list) {
                pw.println(
                        i.getInteractionId() + "," +
                                "\"" + i.getCustomer().getFullName() + "\"," +
                                "\"" + i.getInteractionType().toString() + "\"," +
                                "\"" + i.getInteractionDate().toString() + "\"," +
                                "\"" + (i.getOutcome() != null ? i.getOutcome() : "") + "\""
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
            showError("Error", "Could not save file: " + e.getMessage());
        }
    }
    /*
    private void filterFollowUps() {
        String filter = followUpFilterCombo.getValue();
        List<FollowUp> followUps;

        switch (filter) {
            case "Pending":
                followUps = followUpDAO.getPendingFollowUps();
                break;
            case "Completed":
                followUps = followUpDAO.getFollowUpsByStatus("COMPLETED");
                break;
            case "Overdue":
                followUps = followUpDAO.getOverdueFollowUps();
                break;
            case "High Priority":
                followUps = followUpDAO.getFollowUpsByPriority("HIGH");
                break;
            case "Upcoming (7 days)":
                followUps = followUpDAO.getUpcomingFollowUps(7);
                break;
            default:
                followUps = followUpDAO.getAllFollowUps();
        }

        followUpList.clear();
        followUpList.addAll(followUps);
    } */

    @FXML
    private void handleExit() {
        Platform.exit();
        System.exit(0);
    }

    public void handleGenerateReport() {

        try {
            InteractionDAO dao = new InteractionDAO();
            List<Interaction> list = dao.getAllInteractions();

            PrintWriter writer = new PrintWriter("interaction_report.csv");

            writer.println("ID,Customer,Type,DateTime,Outcome");

            for (Interaction i : list) {
                writer.println(
                        i.getInteractionId() + "," +
                                i.getCustomer().getFirstName() + " " + i.getCustomer().getLastName() + "," +
                                i.getInteractionType() + "," +
                                i.getInteractionDate() + "," +
                                i.getOutcome()
                );
            }

            writer.close();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Report Generated");
            alert.setContentText("File saved: interaction_report.csv");
            alert.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Customer Actions
    @FXML
    private void handleAddCustomer() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/customer.fxml"));
            Parent root = loader.load();

            CustomerController controller = loader.getController();
            controller.setMainController(this);

            Stage stage = new Stage();
            stage.setTitle("Add New Customer");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadCustomers();
            loadDashboardData();
        } catch (Exception e) {
            showError("Error", "Could not open customer form: " + e.getMessage());
        }
    }

    @FXML
    private void handleEditCustomer() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("No Selection", "Please select a customer to edit.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/customer.fxml"));
            Parent root = loader.load();

            CustomerController controller = loader.getController();
            controller.setMainController(this);
            controller.setCustomer(selected);

            Stage stage = new Stage();
            stage.setTitle("Edit Customer");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadCustomers();
            loadDashboardData();
        } catch (Exception e) {
            showError("Error", "Could not open customer form: " + e.getMessage());
        }
    }

    @FXML
    private void handleDeleteCustomer() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("No Selection", "Please select a customer to delete.");
            return;
        }

        Optional<ButtonType> result = showConfirmation(
                "Confirm Deletion",
                "Are you sure you want to delete " + selected.getFullName() + "?\n" +
                        "This will also delete all associated interactions and follow-ups."
        );

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                customerDAO.deleteCustomer(selected.getCustomerId());
                loadCustomers();
                loadInteractions();
                loadFollowUps();
                loadDashboardData();
                showInfo("Success", "Customer deleted successfully.");
            } catch (Exception e) {
                showError("Error", "Could not delete customer: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleViewCustomerDetails() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("No Selection", "Please select a customer to view.");
            return;
        }

        // Show customer details with interactions and follow-ups
        StringBuilder details = new StringBuilder();
        details.append("Customer ID: ").append(selected.getCustomerId()).append("\n");
        details.append("Name: ").append(selected.getFullName()).append("\n");
        details.append("Email: ").append(selected.getEmail()).append("\n");
        details.append("Phone: ").append(selected.getPhone() != null ? selected.getPhone() : "N/A").append("\n");
        details.append("Company: ").append(selected.getCompany() != null ? selected.getCompany() : "N/A").append("\n");
        details.append("Status: ").append(selected.getStatus()).append("\n\n");

        long interactionCount = interactionDAO.getInteractionCountByCustomer(selected.getCustomerId());
        long followUpCount = followUpDAO.getFollowUpCountByCustomer(selected.getCustomerId());

        details.append("Total Interactions: ").append(interactionCount).append("\n");
        details.append("Total Follow-ups: ").append(followUpCount).append("\n");

        showInfo("Customer Details", details.toString());
    }

    // Interaction Actions
    @FXML
    private void handleAddInteraction() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/interaction.fxml"));
            Parent root = loader.load();

            InteractionController controller = loader.getController();
            controller.setMainController(this);

            Stage stage = new Stage();
            stage.setTitle("Add New Interaction");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadInteractions();
            loadDashboardData();
        } catch (Exception e) {
            showError("Error", "Could not open interaction form: " + e.getMessage());
        }
    }

    // Replace your handleDeleteInteraction method in MainController.java with this:

    @FXML
    private void handleDeleteInteraction() {
        System.out.println("=== handleDeleteInteraction called ===");

        Interaction selected = interactionTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            System.out.println("No interaction selected");
            showWarning("No Selection", "Please select an interaction to delete.");
            return;
        }

        System.out.println("Selected interaction ID: " + selected.getInteractionId());
        System.out.println("Customer: " + (selected.getCustomer() != null ? selected.getCustomer().getFullName() : "NULL"));

        Optional<ButtonType> result = showConfirmation(
                "Confirm Deletion",
                "Are you sure you want to delete this interaction?\n\n" +
                        "ID: " + selected.getInteractionId() + "\n" +
                        "Type: " + selected.getInteractionType() + "\n" +
                        "Customer: " + (selected.getCustomer() != null ? selected.getCustomer().getFullName() : "Unknown")
        );

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                System.out.println("User confirmed deletion, calling DAO...");

                interactionDAO.deleteInteraction(selected);

                System.out.println("DAO delete completed, refreshing UI...");

                loadInteractions();
                loadDashboardData();

                showInfo("Success", "Interaction deleted successfully.");

                System.out.println("Delete operation completed successfully");

            } catch (Exception e) {
                System.err.println("ERROR in handleDeleteInteraction: " + e.getMessage());
                e.printStackTrace();
                showError("Error", "Could not delete interaction: " + e.getMessage());
            }
        } else {
            System.out.println("User cancelled deletion");
        }
    }

    // Follow-up Actions
    @FXML
    private void handleAddFollowUp() {
        try {
            // FIXED: Changed "followup.fxml" to "followUP.fxml" to match actual filename
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/followUP.fxml"));
            Parent root = loader.load();

            FollowUpController controller = loader.getController();
            controller.setMainController(this);

            Stage stage = new Stage();
            stage.setTitle("Schedule Follow-up");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            // These will now execute properly after the dialog closes
            loadFollowUps();
            loadDashboardData();
        } catch (Exception e) {
            e.printStackTrace(); // Added for debugging
            showError("Error", "Could not open follow-up form: " + e.getMessage());
        }
    }
    /*
    @FXML
    private void handleEditFollowUp() {
        FollowUp selected = followUpTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("No Selection", "Please select a follow-up to edit.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/followup.fxml"));
            Parent root = loader.load();

            FollowUpController controller = loader.getController();
            controller.setMainController(this);
            controller.setFollowUp(selected);

            Stage stage = new Stage();
            stage.setTitle("Edit Follow-up");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadFollowUps();
            loadDashboardData();
        } catch (Exception e) {
            showError("Error", "Could not open follow-up form: " + e.getMessage());
        }
    }]

    @FXML
    private void handleMarkCompleted() {
        FollowUp selected = followUpTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("No Selection", "Please select a follow-up to mark as completed.");
            return;
        }

        try {
            followUpDAO.markAsCompleted(selected.getFollowUpId());
            loadFollowUps();
            loadDashboardData();
            showInfo("Success", "Follow-up marked as completed.");
        } catch (Exception e) {
            showError("Error", "Could not update follow-up: " + e.getMessage());
        }
    }
    */
    @FXML
    private void handleDeleteFollowUp() {
        FollowUp selected = followUpTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("No Selection", "Please select a follow-up to delete.");
            return;
        }

        Optional<ButtonType> result = showConfirmation(
                "Confirm Deletion",
                "Are you sure you want to delete this follow-up?"
        );

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                followUpDAO.deleteFollowUp(selected.getFollowUpId());
                loadFollowUps();
                loadDashboardData();
                showInfo("Success", "Follow-up deleted successfully.");
            } catch (Exception e) {
                showError("Error", "Could not delete follow-up: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleRefresh() {
        loadCustomers();
        loadInteractions();
        loadFollowUps();
        loadDashboardData();
        showInfo("Refreshed", "Data refreshed successfully.");
    }

    // Utility Methods
    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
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

    private Optional<ButtonType> showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait();
    }

    @FXML
    private void handleEditFollowUp() {
        FollowUp selected = followUpTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("No Selection", "Please select a follow-up to edit.");
            return;
        }

        try {
            // MUST MATCH THE EXACT NAME THAT Add Follow-up USES
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/followUP.fxml"));
            Parent root = loader.load();

            FollowUpController controller = loader.getController();
            controller.setMainController(this);
            controller.setFollowUp(selected);  // load existing data into form

            Stage stage = new Stage();
            stage.setTitle("Edit Follow-up");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadFollowUps();
            loadDashboardData();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Error", "Could not open follow-up form: " + e.getMessage());
        }
    }
}