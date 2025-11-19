package com.crm.dao;

import com.crm.model.FollowUp;
import com.crm.model.Customer;
import com.crm.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * Data Access Object for FollowUp entities.
 * FIXED VERSION: Simplified query without constructor projection
 */
public class FollowUpDAO {

    /**
     * CRITICAL FIX: Use simple query instead of constructor projection
     * This ensures all data loads properly with Hibernate lazy loading
     */
    public List<FollowUp> getAllFollowUps() {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();

            // FIXED: Simple query with JOIN FETCH to load customer eagerly
            String hql = "FROM FollowUp f JOIN FETCH f.customer ORDER BY f.scheduledDate DESC";
            List<FollowUp> followUps = session.createQuery(hql, FollowUp.class).list();

            System.out.println("=== DEBUG: getAllFollowUps ===");
            System.out.println("Number of follow-ups found: " + followUps.size());

            // Print each follow-up for debugging
            for (FollowUp f : followUps) {
                System.out.println("ID: " + f.getFollowUpId() +
                        ", Title: " + f.getTitle() +
                        ", Customer: " + (f.getCustomer() != null ? f.getCustomer().getFullName() : "NULL"));
            }

            return followUps;
        } catch (Exception e) {
            System.err.println("ERROR in getAllFollowUps: " + e.getMessage());
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    public void saveFollowUp(FollowUp followUp) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();

            // CRITICAL: Merge/refresh the Customer entity within this session
            if (followUp.getCustomer() != null) {
                Customer managedCustomer = session.get(Customer.class, followUp.getCustomer().getCustomerId());
                if (managedCustomer != null) {
                    followUp.setCustomer(managedCustomer);
                } else {
                    throw new RuntimeException("Customer not found with ID: " + followUp.getCustomer().getCustomerId());
                }
            }

            if (followUp.getFollowUpId() == null) {
                // New follow-up
                session.persist(followUp);
                System.out.println("FollowUp saved successfully: " + followUp.getTitle());
            } else {
                // Existing follow-up
                beforeUpdateProcedure(session, followUp);
                session.merge(followUp);
                System.out.println("FollowUp updated successfully: " + followUp.getTitle());
            }

            transaction.commit();

            // DEBUG: Verify it was saved
            System.out.println("Transaction committed. Follow-up ID: " + followUp.getFollowUpId());

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("ERROR in saveFollowUp: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error saving/updating follow-up: " + e.getMessage(), e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    public void updateFollowUp(FollowUp followUp) {
        saveFollowUp(followUp);
    }

    public void deleteFollowUp(Long followUpId) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();

            FollowUp followUp = session.get(FollowUp.class, followUpId);
            if (followUp != null) {
                session.remove(followUp);
                System.out.println("FollowUp deleted: ID " + followUpId);
            }

            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
            throw new RuntimeException("Error deleting follow-up: " + e.getMessage(), e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    public FollowUp getFollowUpById(Long id) {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            return session.createQuery(
                            "FROM FollowUp f JOIN FETCH f.customer WHERE f.followUpId = :id", FollowUp.class)
                    .setParameter("id", id)
                    .uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    public List<FollowUp> getFollowUpsByCustomer(Long customerId) {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            return session.createQuery(
                            "FROM FollowUp f JOIN FETCH f.customer WHERE f.customer.customerId = :customerId ORDER BY f.scheduledDate DESC", FollowUp.class)
                    .setParameter("customerId", customerId)
                    .list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    public List<FollowUp> getOverdueFollowUps() {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            Query<FollowUp> query = session.createQuery(
                    "FROM FollowUp f JOIN FETCH f.customer WHERE f.status = 'PENDING' AND f.scheduledDate < :now ORDER BY f.scheduledDate ASC", FollowUp.class);
            query.setParameter("now", LocalDateTime.now());
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    public List<FollowUp> getPendingFollowUps() {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            return session.createQuery(
                            "FROM FollowUp f JOIN FETCH f.customer WHERE f.status = 'PENDING' ORDER BY f.scheduledDate ASC", FollowUp.class)
                    .list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    public long getPendingFollowUpCount() {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            Query<Long> query = session.createQuery(
                    "SELECT COUNT(f) FROM FollowUp f WHERE f.status = 'PENDING'", Long.class);
            return query.uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    public List<FollowUp> getFollowUpsByStatus(String status) {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            return session.createQuery(
                            "FROM FollowUp f JOIN FETCH f.customer WHERE f.status = :status ORDER BY f.scheduledDate ASC", FollowUp.class)
                    .setParameter("status", status)
                    .list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    public List<FollowUp> getFollowUpsByPriority(String priority) {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            return session.createQuery(
                            "FROM FollowUp f JOIN FETCH f.customer WHERE f.status = 'PENDING' AND f.priority = :priority ORDER BY f.scheduledDate ASC", FollowUp.class)
                    .setParameter("priority", priority)
                    .list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    public List<FollowUp> getUpcomingFollowUps(int days) {
        LocalDateTime futureDate = LocalDateTime.now().plusDays(days);
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            Query<FollowUp> query = session.createQuery(
                    "FROM FollowUp f JOIN FETCH f.customer WHERE f.status = 'PENDING' AND f.scheduledDate >= :now AND f.scheduledDate <= :futureDate ORDER BY f.scheduledDate ASC", FollowUp.class);
            query.setParameter("now", LocalDateTime.now());
            query.setParameter("futureDate", futureDate);
            return query.list();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    public long getFollowUpCountByCustomer(Long customerId) {
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            Query<Long> query = session.createQuery(
                    "SELECT COUNT(f) FROM FollowUp f WHERE f.customer.customerId = :customerId", Long.class);
            query.setParameter("customerId", customerId);
            return query.uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    private void beforeUpdateProcedure(Session session, FollowUp fu) {
        if (fu.getStatus().equals("COMPLETED") && fu.getCompletedDate() == null) {
            fu.setCompletedDate(LocalDateTime.now());
        }

        // Enforce mandatory follow-up type
        if (fu.getFollowUpType() == null || fu.getFollowUpType().trim().isEmpty()) {
            fu.setFollowUpType("GENERAL");
        }
    }

    public void markAsCompleted(Long followUpId) {
        Transaction transaction = null;
        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            FollowUp followUp = session.get(FollowUp.class, followUpId);
            if (followUp != null) {
                followUp.setStatus("COMPLETED");
                followUp.setCompletedDate(LocalDateTime.now());
                session.merge(followUp);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
            throw new RuntimeException("Error marking follow-up as completed: " + e.getMessage(), e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
}