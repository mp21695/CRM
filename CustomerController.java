package com.crm.controller;

import com.crm.dao.CustomerDAO;
import com.crm.model.Customer;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class CustomerController {
    
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField companyField;
    @FXML private TextField addressField;
    @FXML private TextField cityField;
    @FXML private TextField stateField;
    @FXML private TextField zipCodeField;
    @FXML private TextField countryField;
    @FXML private ComboBox<String> statusCombo;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    
    private Customer customer;
    private MainController mainController;
    private final CustomerDAO customerDAO = new CustomerDAO();
    private boolean isEditMode = false;
    
    @FXML
    public void initialize() {
        statusCombo.setItems(FXCollections.observableArrayList("ACTIVE", "INACTIVE", "LEAD", "PROSPECT"));
        statusCombo.setValue("ACTIVE");
    }
    
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }
    
    public void setCustomer(Customer customer) {
        this.customer = customer;
        this.isEditMode = true;
        populateFields();
    }
    
    private void populateFields() {
        if (customer != null) {
            firstNameField.setText(customer.getFirstName());
            lastNameField.setText(customer.getLastName());
            emailField.setText(customer.getEmail());
            phoneField.setText(customer.getPhone());
            companyField.setText(customer.getCompany());
            addressField.setText(customer.getAddress());
            cityField.setText(customer.getCity());
            stateField.setText(customer.getState());
            zipCodeField.setText(customer.getZipCode());
            countryField.setText(customer.getCountry());
            statusCombo.setValue(customer.getStatus());
        }
    }
    
    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }
        
        try {
            if (isEditMode) {
                updateCustomer();
            } else {
                createCustomer();
            }
            closeWindow();
        } catch (Exception e) {
            showError("Error", "Could not save customer: " + e.getMessage());
        }
    }
    
    private void createCustomer() {
        Customer newCustomer = new Customer();
        setCustomerData(newCustomer);
        customerDAO.saveCustomer(newCustomer);
        showInfo("Success", "Customer created successfully!");
    }
    
    private void updateCustomer() {
        setCustomerData(customer);
        customerDAO.updateCustomer(customer);
        showInfo("Success", "Customer updated successfully!");
    }
    
    private void setCustomerData(Customer cust) {
        cust.setFirstName(firstNameField.getText().trim());
        cust.setLastName(lastNameField.getText().trim());
        cust.setEmail(emailField.getText().trim());
        cust.setPhone(phoneField.getText().trim());
        cust.setCompany(companyField.getText().trim());
        cust.setAddress(addressField.getText().trim());
        cust.setCity(cityField.getText().trim());
        cust.setState(stateField.getText().trim());
        cust.setZipCode(zipCodeField.getText().trim());
        cust.setCountry(countryField.getText().trim());
        cust.setStatus(statusCombo.getValue());
    }
    
    private boolean validateInput() {
        StringBuilder errors = new StringBuilder();
        
        if (firstNameField.getText().trim().isEmpty()) {
            errors.append("- First name is required\n");
        }
        if (lastNameField.getText().trim().isEmpty()) {
            errors.append("- Last name is required\n");
        }
        if (emailField.getText().trim().isEmpty()) {
            errors.append("- Email is required\n");
        } else if (!isValidEmail(emailField.getText().trim())) {
            errors.append("- Invalid email format\n");
        } else {
            // Check if email already exists
            Long excludeId = isEditMode ? customer.getCustomerId() : null;
            if (customerDAO.emailExists(emailField.getText().trim(), excludeId)) {
                errors.append("- Email already exists\n");
            }
        }
        
        if (errors.length() > 0) {
            showError("Validation Error", "Please fix the following errors:\n\n" + errors.toString());
            return false;
        }
        
        return true;
    }
    
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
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
}