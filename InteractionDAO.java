package com.crm.dao;

import com.crm.model.Interaction;
import com.crm.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.Collections;
import java.util.List;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class InteractionDAO {

    /**
     * Saves a new interaction to the database.
     * @param interaction The interaction entity to save.
     */
    public void saveInteraction(Interaction interaction) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            // ✅ FIX: Use merge instead of persist to handle detached customer entities
            session.merge(interaction);

            transaction.commit();
            System.out.println("Interaction saved successfully");
        } catch (Exception e) {
            // Robust rollback handling
            if (transaction != null && transaction.isActive()) {
                try {
                    transaction.rollback();
                } catch (Exception rollbackException) {
                    System.err.println("Error during transaction rollback: " + rollbackException.getMessage());
                }
            }
            e.printStackTrace();
            throw new RuntimeException("Error saving interaction: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves all interactions, eagerly fetching customer data, ordered by date descending.
     * @return A list of all interactions.
     */
    public List<Interaction> getAllInteractions() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Interaction i JOIN FETCH i.customer ORDER BY i.interactionDate DESC",
                    Interaction.class
            ).list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    /**
     * Retrieves a limited number of the most recent interactions for the dashboard.
     * @param limit The maximum number of results to return.
     * @return A list of recent interactions.
     */
    public List<Interaction> getRecentInteractions(int limit) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Interaction> query = session.createQuery(
                    "FROM Interaction i JOIN FETCH i.customer ORDER BY i.interactionDate DESC",
                    Interaction.class
            );
            query.setMaxResults(limit);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    /**
     * Updates an existing interaction in the database.
     * @param interaction The interaction entity to update.
     */
    public void updateInteraction(Interaction interaction) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(interaction);
            transaction.commit();
            System.out.println("Interaction updated successfully");
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                try {
                    transaction.rollback();
                } catch (Exception rollbackException) {
                    System.err.println("Error during transaction rollback: " + rollbackException.getMessage());
                }
            }
            e.printStackTrace();
            throw new RuntimeException("Error updating interaction: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves the count of interactions associated with a specific customer ID.
     * @param customerId The ID of the customer.
     * @return The count of interactions.
     */
    public long getInteractionCountByCustomer(Long customerId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery(
                    "SELECT COUNT(i) FROM Interaction i WHERE i.customer.customerId = :customerId",
                    Long.class
            );
            query.setParameter("customerId", customerId);
            Long result = query.uniqueResult();
            return result != null ? result : 0;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * Converts a string name to an InteractionType enum constant.
     * @param name The string representation of the enum.
     * @return The corresponding InteractionType or null if not found.
     */
    public com.crm.model.InteractionType getInteractionTypeByName(String name) {
        try {
            return com.crm.model.InteractionType.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid InteractionType name encountered: " + name);
            return null;
        }
    }


    public void deleteInteraction(Interaction interaction) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            System.out.println("Attempting to delete interaction ID: " + interaction.getInteractionId());

            // Get the persistent instance first to avoid detached entity issues
            Interaction persistentInteraction = session.get(Interaction.class, interaction.getInteractionId());

            if (persistentInteraction != null) {
                session.remove(persistentInteraction);
                transaction.commit();
                System.out.println("Interaction deleted successfully: " + interaction.getInteractionId());
            } else {
                System.err.println("Interaction not found in database: " + interaction.getInteractionId());
                throw new RuntimeException("Interaction not found");
            }

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                try {
                    transaction.rollback();
                    System.err.println("Transaction rolled back");
                } catch (Exception rollbackException) {
                    System.err.println("Error during transaction rollback: " + rollbackException.getMessage());
                }
            }
            e.printStackTrace();
            throw new RuntimeException("Error deleting interaction: " + e.getMessage(), e);
        }
    }

    public List<Interaction> getInteractionsByDateRange(LocalDate start, LocalDate end) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            String hql = "FROM Interaction i " +
                    "WHERE i.interactionDate >= :startDate " +
                    "AND i.interactionDate <= :endDate " +
                    "ORDER BY i.interactionDate DESC";

            LocalDateTime startDateTime = start.atStartOfDay();
            LocalDateTime endDateTime = end.atTime(23, 59, 59);

            return session.createQuery(hql, Interaction.class)
                    .setParameter("startDate", startDateTime)
                    .setParameter("endDate", endDateTime)
                    .list();

        } finally {
            session.close();
        }
    }

    /**
     * Alternative delete method using interaction ID directly
     * @param interactionId The ID of the interaction to delete
     */
    public void deleteInteractionById(Long interactionId) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            System.out.println("Attempting to delete interaction by ID: " + interactionId);

            // Use HQL for direct deletion
            String hql = "DELETE FROM Interaction i WHERE i.interactionId = :id";
            int result = session.createQuery(hql)
                    .setParameter("id", interactionId)
                    .executeUpdate();

            transaction.commit();

            if (result > 0) {
                System.out.println("Interaction deleted successfully: " + interactionId);
            } else {
                System.err.println("No interaction found with ID: " + interactionId);
            }

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                try {
                    transaction.rollback();
                } catch (Exception rollbackException) {
                    System.err.println("Error during transaction rollback: " + rollbackException.getMessage());
                }
            }
            e.printStackTrace();
            throw new RuntimeException("Error deleting interaction: " + e.getMessage(), e);
        }
    }
}