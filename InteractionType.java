package com.crm.model;

/**
 * Defines the possible types of interactions a customer can have.
 */
public enum InteractionType {
    CALL,
    EMAIL,
    MEETING,
    DEMO,
    PRESENTATION,
    OTHER;

    /**
     * Allows MainController to display the name properly.
     * Formats names like CALL to "Call" for better display.
     */
    public String getTypeName() {
        return this.name().charAt(0) + this.name().substring(1).toLowerCase();
    }
}