package com.crm.util;

import com.crm.dao.CustomerDAO;
import com.crm.dao.FollowUpDAO;
import com.crm.dao.InteractionDAO;
import com.crm.model.Customer;
import com.crm.model.FollowUp;
import com.crm.model.Interaction;
import com.crm.model.InteractionType;

import java.time.LocalDateTime;

/**
 * Utility class to populate the database with test data
 * Run this once to create sample customers, interactions, and follow-ups
 */
public class TestDataInitializer {

    private static final CustomerDAO customerDAO = new CustomerDAO();
    private static final InteractionDAO interactionDAO = new InteractionDAO();
    private static final FollowUpDAO followUpDAO = new FollowUpDAO();

    public static void main(String[] args) {
        try {
            System.out.println("Starting test data initialization...");

            // Create sample customers
            Customer customer1 = createCustomer(
                    "John", "Doe", "john.doe@email.com",
                    "+1-555-0101", "Acme Corporation", "ACTIVE"
            );

            Customer customer2 = createCustomer(
                    "Jane", "Smith", "jane.smith@techcorp.com",
                    "+1-555-0102", "Tech Corp", "ACTIVE"
            );

            Customer customer3 = createCustomer(
                    "Robert", "Johnson", "robert.j@globalinc.com",
                    "+1-555-0103", "Global Inc", "LEAD"
            );

            Customer customer4 = createCustomer(
                    "Emily", "Brown", "emily.brown@startup.io",
                    "+1-555-0104", "Startup.io", "PROSPECT"
            );

            Customer customer5 = createCustomer(
                    "Michael", "Davis", "m.davis@enterprise.com",
                    "+1-555-0105", "Enterprise Solutions", "ACTIVE"
            );

            System.out.println("Created 5 sample customers");

            // Create sample interactions using ENUM values
            createInteraction(customer1, InteractionType.EMAIL,
                    "Discussed product requirements and pricing options. Customer interested in Enterprise plan.",
                    "Positive - Requested proposal");

            createInteraction(customer1, InteractionType.CALL,
                    "Follow-up call regarding proposal. Answered technical questions.",
                    "Positive - Moving forward");

            createInteraction(customer2, InteractionType.MEETING,
                    "Initial discovery meeting. Discussed pain points and current solutions.",
                    "Positive - Scheduled demo");

            createInteraction(customer3, InteractionType.EMAIL,
                    "Sent introduction email with company overview and case studies.",
                    "Awaiting response");

            createInteraction(customer4, InteractionType.CALL,
                    "Cold call - Spoke with decision maker. Expressed interest in learning more.",
                    "Positive - Scheduled call");

            createInteraction(customer5, InteractionType.MEETING,
                    "Quarterly business review. Discussed satisfaction and future needs.",
                    "Positive - Upsell opportunity");

            System.out.println("Created 6 sample interactions");

            // Create sample follow-ups
            createFollowUp(customer1, "Send Enterprise Proposal",
                    "Email detailed proposal with pricing for Enterprise plan",
                    LocalDateTime.now().plusDays(1), "HIGH", "PENDING");

            createFollowUp(customer2, "Product Demo",
                    "Schedule and conduct product demonstration",
                    LocalDateTime.now().plusDays(3), "HIGH", "PENDING");

            createFollowUp(customer3, "Follow-up Email",
                    "Send follow-up email to check if they reviewed materials",
                    LocalDateTime.now().plusDays(5), "MEDIUM", "PENDING");

            createFollowUp(customer4, "Discovery Call",
                    "Conduct discovery call to understand requirements",
                    LocalDateTime.now().plusDays(2), "MEDIUM", "PENDING");

            createFollowUp(customer5, "Upsell Discussion",
                    "Discuss additional modules and advanced features",
                    LocalDateTime.now().plusDays(7), "LOW", "PENDING");

            // Create an overdue follow-up for testing
            createFollowUp(customer1, "Contract Review",
                    "Review and finalize contract terms",
                    LocalDateTime.now().minusDays(2), "URGENT", "PENDING");

            System.out.println("Created 6 sample follow-ups");

            System.out.println("\n✓ Test data initialization completed successfully!");
            System.out.println("You can now run the CRM application and see sample data.");

            // Shutdown Hibernate
            HibernateUtil.shutdown();

        } catch (Exception e) {
            System.err.println("Error initializing test data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Customer createCustomer(String firstName, String lastName,
                                           String email, String phone,
                                           String company, String status) {
        Customer customer = new Customer();
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setEmail(email);
        customer.setPhone(phone);
        customer.setCompany(company);
        customer.setStatus(status);
        customer.setCity("New York");
        customer.setState("NY");
        customer.setCountry("USA");

        customerDAO.saveCustomer(customer);
        return customer;
    }

    private static void createInteraction(Customer customer, InteractionType type,
                                          String notes, String outcome) {
        Interaction interaction = new Interaction();
        interaction.setCustomer(customer);
        interaction.setInteractionType(type);  // CORRECTED: Direct enum usage
        interaction.setNotes(notes);
        interaction.setOutcome(outcome);
        interaction.setCreatedBy("System Admin");
        interaction.setInteractionDate(LocalDateTime.now().minusDays((long)(Math.random() * 10)));

        interactionDAO.saveInteraction(interaction);
    }

    private static void createFollowUp(Customer customer, String title,
                                       String description, LocalDateTime scheduledDate,
                                       String priority, String status) {
        FollowUp followUp = new FollowUp();
        followUp.setCustomer(customer);
        followUp.setTitle(title);
        followUp.setDescription(description);
        followUp.setScheduledDate(scheduledDate);
        followUp.setPriority(priority);
        followUp.setStatus(status);

        followUpDAO.saveFollowUp(followUp);
    }
}