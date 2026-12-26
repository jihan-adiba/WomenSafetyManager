package model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Link Entity: EmergencyIncident
 * Connects EmergencyContact (contactId FK) and MedicalInfo (medicalId FK)
 * to record an emergency incident with date, severity, location, and status.
 * Persisted via Object Serialization to data/incidents.ser.
 */
public class EmergencyIncident implements Serializable {
    private static final long serialVersionUID = 1L;

    private String incidentId;
    private String title;
    private String location;
    private CustomDate incidentDate;
    private IncidentSeverity severity;
    private String status;
    private String description;
    private String contactId;  // Foreign Key -> EmergencyContact.contactId
    private String medicalId;  // Foreign Key -> MedicalInfo.medicalId

    public EmergencyIncident(String incidentId, String title, String location,
                             CustomDate incidentDate, IncidentSeverity severity,
                             String status, String description,
                             String contactId, String medicalId) {
        this.incidentId = incidentId;
        this.title = title;
        this.location = location;
        this.incidentDate = incidentDate != null ? incidentDate : new CustomDate();
        this.severity = severity != null ? severity : IncidentSeverity.MEDIUM;
        this.status = status != null ? status : "Reported";
        this.description = description != null ? description : "";
        this.contactId = contactId;
        this.medicalId = medicalId;
    }

    public String getIncidentId() { return incidentId; }
    public void setIncidentId(String incidentId) { this.incidentId = incidentId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public CustomDate getIncidentDate() { return incidentDate; }
    public void setIncidentDate(CustomDate incidentDate) { this.incidentDate = incidentDate; }

    public IncidentSeverity getSeverity() { return severity; }
    public void setSeverity(IncidentSeverity severity) { this.severity = severity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getContactId() { return contactId; }
    public void setContactId(String contactId) { this.contactId = contactId; }

    public String getMedicalId() { return medicalId; }
    public void setMedicalId(String medicalId) { this.medicalId = medicalId; }

    @Override
    public String toString() {
        return incidentId + " - " + title + " [" + severity + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EmergencyIncident)) return false;
        EmergencyIncident that = (EmergencyIncident) o;
        return Objects.equals(incidentId, that.incidentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(incidentId);
    }
}
