package com.crm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;
import java.time.temporal.ChronoUnit;

/**
 * Entity representing a follow-up interaction or note.
 * CRITICAL FIX: Added constructor for HQL projection and fixed cascading/fetch issues
 */
@Entity
@Table(name = "FOLLOW_UPS")
public class FollowUp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "FOLLOWUP_ID")
    private Long id;

    @Column(name = "SUBJECT", nullable = false)
    private String title;

    @Column(name = "DESCRIPTION", columnDefinition = "CLOB")
    private String description;

    @Column(name = "FOLLOWUP_TYPE")
    private String followUpType;

    @Column(name = "SCHEDULED_DATE")
    private LocalDateTime scheduledDate;

    @Column(name = "COMPLETED_DATE")
    private LocalDateTime completedDate;

    @Column(name = "STATUS")
    private String status;

    @Column(name = "PRIORITY")
    private String priority;

    @Column(name = "ASSIGNED_TO")
    private String assignedTo;

    @Column(name = "CREATED_DATE", updatable = false)
    private LocalDateTime createdDate;

    // CRITICAL FIX: Changed to EAGER fetch to avoid LazyInitializationException
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "CUSTOMER_ID", nullable = false)
    private Customer customer;

    // --- Constructors ---

    public FollowUp() {
    }

    // CRITICAL FIX: Constructor for HQL Projection used in FollowUpDAO
    public FollowUp(Long id, Customer customer, String title, String description,
                    LocalDateTime scheduledDate, String priority, String status,
                    LocalDateTime createdDate, LocalDateTime completedDate) {
        this.id = id;
        this.customer = customer;
        this.title = title;
        this.description = description;
        this.scheduledDate = scheduledDate;
        this.priority = priority;
        this.status = status;
        this.createdDate = createdDate;
        this.completedDate = completedDate;
    }

    // CRITICAL FIX: Add PrePersist to set createdDate automatically
    @PrePersist
    protected void onCreate() {
        if (createdDate == null) {
            createdDate = LocalDateTime.now();
        }
        // CRITICAL: Ensure all NOT NULL columns have default values
        if (status == null || status.trim().isEmpty()) {
            status = "PENDING";
        }
        if (priority == null || priority.trim().isEmpty()) {
            priority = "MEDIUM";
        }
        // CRITICAL FIX for ORA-01400: FOLLOWUP_TYPE is NOT NULL in database
        if (followUpType == null || followUpType.trim().isEmpty()) {
            followUpType = "GENERAL";
        }
    }

    // --- Getters and Setters ---

    public Long getFollowUpId() {
        return id;
    }

    public void setFollowUpId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFollowUpType() {
        return followUpType;
    }

    public void setFollowUpType(String followUpType) {
        this.followUpType = followUpType;
    }

    public LocalDateTime getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDateTime scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public LocalDateTime getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(LocalDateTime completedDate) {
        this.completedDate = completedDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public boolean isOverdue() {
        if (scheduledDate == null) {
            return false;
        }

        boolean isOverdue = "PENDING".equalsIgnoreCase(status) &&
                scheduledDate.isBefore(LocalDateTime.now());

        // Debug output
        System.out.println("FollowUp ID: " + id + ", Status: " + status +
                ", Scheduled: " + scheduledDate +
                ", Now: " + LocalDateTime.now() +
                ", IsOverdue: " + isOverdue);

        return isOverdue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FollowUp followUp = (FollowUp) o;
        return Objects.equals(id, followUp.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "FollowUp{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", scheduledDate=" + scheduledDate +
                ", status='" + status + '\'' +
                '}';
    }
}