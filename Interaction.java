package com.crm.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Represents a customer interaction in the CRM system.
 * This entity has been updated to include a mandatory 'subject' field.
 */
@Entity
@Table(name = "INTERACTIONS")
public class Interaction {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "interaction_seq")
    @SequenceGenerator(name = "interaction_seq", sequenceName = "interaction_seq", allocationSize = 1)
    @Column(name = "INTERACTION_ID")
    private Long interactionId;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE})
    @JoinColumn(name = "CUSTOMER_ID", nullable = false)
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(name = "INTERACTION_TYPE", nullable = false, length = 20)
    private InteractionType interactionType;

    @Column(name = "INTERACTION_DATE", nullable = false)
    private LocalDateTime interactionDate = LocalDateTime.now();

    // CRITICAL FIX: Subject field added, marked as non-nullable
    @Column(name = "SUBJECT", length = 200, nullable = false)
    private String subject;

    @Column(name = "NOTES", columnDefinition = "CLOB")
    private String notes;

    @Column(name = "OUTCOME", length = 255)
    private String outcome;

    @Column(name = "CREATED_BY", length = 50)
    private String createdBy;

    /**
     * Required no-args constructor for JPA.
     */
    public Interaction() {
    }

    // --- Getters and Setters ---

    public Long getInteractionId() {
        return interactionId;
    }

    public void setInteractionId(Long interactionId) {
        this.interactionId = interactionId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public InteractionType getInteractionType() {
        return interactionType;
    }

    public void setInteractionType(InteractionType interactionType) {
        this.interactionType = interactionType;
    }

    public LocalDateTime getInteractionDate() {
        return interactionDate;
    }

    public void setInteractionDate(LocalDateTime interactionDate) {
        this.interactionDate = interactionDate;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getOutcome() {
        return outcome;
    }

    public void setOutcome(String outcome) {
        this.outcome = outcome;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}