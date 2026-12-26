package model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entity 1: EmergencyContact
 * Stores trusted contact information for emergency situations.
 * Persisted via Object Serialization to data/contacts.ser.
 */
public class EmergencyContact implements Serializable {
    private static final long serialVersionUID = 1L;

    private String contactId;
    private String name;
    private String phone;
    private String relationship;
    private PriorityLevel priority;
    private String email;
    private CustomDate addedDate;

    public EmergencyContact(String contactId, String name, String phone,
                            String relationship, PriorityLevel priority,
                            String email, CustomDate addedDate) {
        this.contactId = contactId;
        this.name = name;
        this.phone = phone;
        this.relationship = relationship;
        this.priority = priority != null ? priority : PriorityLevel.MEDIUM;
        this.email = email != null ? email : "";
        this.addedDate = addedDate != null ? addedDate : new CustomDate();
    }

    public String getContactId() { return contactId; }
    public void setContactId(String contactId) { this.contactId = contactId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }

    public PriorityLevel getPriority() { return priority; }
    public void setPriority(PriorityLevel priority) { this.priority = priority; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public CustomDate getAddedDate() { return addedDate; }
    public void setAddedDate(CustomDate addedDate) { this.addedDate = addedDate; }

    @Override
    public String toString() {
        return contactId + " - " + name + " (" + relationship + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EmergencyContact)) return false;
        EmergencyContact that = (EmergencyContact) o;
        return Objects.equals(contactId, that.contactId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(contactId);
    }
}
