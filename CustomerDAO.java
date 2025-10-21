package com.crm.dao;

import com.crm.model.Customer;
import com.crm.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class CustomerDAO {

    // Create a new customer
    public void saveCustomer(Customer customer) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(customer);
            transaction.commit();
            System.out.println("Customer saved successfully: " + customer.getFullName());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
            throw new RuntimeException("Error saving customer: " + e.getMessage());
        }
    }

    // Update an existing customer
    public void updateCustomer(Customer customer) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            // Using session.merge() is often the safest bet for updates where the object might be detached.
            session.merge(customer);

            transaction.commit();
            System.out.println("Customer updated successfully: " + customer.getFullName());
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
            throw new RuntimeException("Error updating customer: " + e.getMessage());
        }
    }

    // Get customer by ID
    public Customer getCustomerById(Long customerId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Customer.class, customerId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Get all customers
    public List<Customer> getAllCustomers() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Customer> query = session.createQuery(
                    "FROM Customer ORDER BY lastName, firstName", Customer.class);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    // Search customers by name, email, or company
    public List<Customer> searchCustomers(String searchTerm) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Customer c WHERE " +
                    "LOWER(c.firstName) LIKE LOWER(:term) OR " +
                    "LOWER(c.lastName) LIKE LOWER(:term) OR " +
                    "LOWER(c.email) LIKE LOWER(:term) OR " +
                    "LOWER(c.company) LIKE LOWER(:term) " +
                    "ORDER BY c.lastName, c.firstName";

            Query<Customer> query = session.createQuery(hql, Customer.class);
            query.setParameter("term", "%" + searchTerm + "%");
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    // Get customers by status
    public List<Customer> getCustomersByStatus(String status) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Customer> query = session.createQuery(
                    "FROM Customer c WHERE c.status = :status ORDER BY c.lastName",
                    Customer.class);
            query.setParameter("status", status);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    /**
     * Deletes a customer by ID.
     * FIX: Uses session.get() and session.remove() inside the transaction
     * to ensure the entity is in a managed state and prevent connection management errors.
     * Also provides a helpful error message if a foreign key constraint is violated.
     */
    public void deleteCustomer(Long customerId) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            // 1. Retrieve the customer within the current session/transaction
            Customer customer = session.get(Customer.class, customerId);

            if (customer != null) {
                // 2. Remove the managed object
                session.remove(customer);
                System.out.println("Customer scheduled for deletion: " + customer.getFullName());
            } else {
                System.out.println("Customer with ID " + customerId + " not found.");
            }

            // 3. Commit the transaction, releasing the connection cleanly
            transaction.commit();
            System.out.println("Customer deletion committed.");

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            e.printStackTrace();
            // CRITICAL: Check for common foreign key violation phrases
            String errorMessage = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
            if (errorMessage.contains("foreign key") || errorMessage.contains("constraint") || errorMessage.contains("child record")) {
                throw new RuntimeException("Cannot delete customer. Please ensure all related Interactions and Follow-ups are deleted first.");
            } else {
                // Re-throw the original error if it's not a FK violation
                throw new RuntimeException("Error deleting customer: " + e.getMessage());
            }
        }
    }

    // Get customer count
    public long getCustomerCount() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery(
                    "SELECT COUNT(c) FROM Customer c", Long.class);
            return query.uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    // Check if email exists
    public boolean emailExists(String email, Long excludeCustomerId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COUNT(c) FROM Customer c WHERE c.email = :email";
            if (excludeCustomerId != null) {
                hql += " AND c.customerId != :customerId";
            }

            Query<Long> query = session.createQuery(hql, Long.class);
            query.setParameter("email", email);
            if (excludeCustomerId != null) {
                query.setParameter("customerId", excludeCustomerId);
            }

            return query.uniqueResult() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}