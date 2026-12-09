package com.it_chhean.ecommerce.identity.domain.model;

public class UserProfile {

    private Long id;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String avatarUrl;

    // Private constructor enforcing domain layer encapsulation
    private UserProfile(Long id, String firstName, String lastName, String phoneNumber, String avatarUrl) {
        this.id = id;
        this.updateName(firstName, lastName);
        this.updatePhoneNumber(phoneNumber);
        this.updateAvatar(avatarUrl);
    }

    /**
     * Domain Factory Methods
     */
    public static UserProfile create(String firstName, String lastName, String phoneNumber) {
        return  new UserProfile(
                null,
                firstName,
                lastName,
                phoneNumber,
                null
        );
    }

    // Factory method used by data mappers when rebuilding state from database
    public static UserProfile reconstitute(Long id, String firstName, String lastName, String phoneNumber, String avatarUrl) {
        return new UserProfile(id, firstName, lastName, phoneNumber, avatarUrl);
    }

    /**
     * Core Domain Methods 
     */

    public void rename(String newFirstName, String newLastName) {
        this.updateName(newFirstName, newLastName);
    }

    public void changePhoneNumber(String newPhoneNumber) {
        this.updatePhoneNumber(newPhoneNumber);
    }

    public void changeAvatar(String newAvatarUrl) {
        this.updateAvatar(newAvatarUrl);
    }

    /**
     * Internal Domain Integrity Validations 
     */

    private void updateName(String firstName, String lastName) {
        this.firstName = normalizeName(firstName);
        this.lastName = normalizeName(lastName);
    }

    private static String normalizeName(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void updatePhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    private void updateAvatar(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    /**
     * Getters 
     */
    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getAvatarUrl() { return avatarUrl; }

    /**
     * Identity Equality Protocols
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof UserProfile profile)) {
            return false;
        }

        return id != null && id.equals(profile.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
