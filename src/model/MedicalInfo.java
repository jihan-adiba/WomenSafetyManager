package model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Entity 2: MedicalInfo
 * Stores essential emergency medical details for a user or family member.
 * Persisted via Object Serialization to data/medical_info.ser.
 */
public class MedicalInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String medicalId;
    private String personName;
    private BloodGroup bloodGroup;
    private String allergies;
    private String conditions;
    private String medications;
    private String doctorPhone;
    private CustomDate lastUpdated;

    public MedicalInfo(String medicalId, String personName, BloodGroup bloodGroup,
                       String allergies, String conditions, String medications,
                       String doctorPhone, CustomDate lastUpdated) {
        this.medicalId = medicalId;
        this.personName = personName;
        this.bloodGroup = bloodGroup != null ? bloodGroup : BloodGroup.O_POS;
        this.allergies = allergies != null ? allergies : "None";
        this.conditions = conditions != null ? conditions : "None";
        this.medications = medications != null ? medications : "None";
        this.doctorPhone = doctorPhone != null ? doctorPhone : "";
        this.lastUpdated = lastUpdated != null ? lastUpdated : new CustomDate();
    }

    public String getMedicalId() { return medicalId; }
    public void setMedicalId(String medicalId) { this.medicalId = medicalId; }

    public String getPersonName() { return personName; }
    public void setPersonName(String personName) { this.personName = personName; }

    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }

    public String getAllergies() { return allergies; }
    public void setAllergies(String allergies) { this.allergies = allergies; }

    public String getConditions() { return conditions; }
    public void setConditions(String conditions) { this.conditions = conditions; }

    public String getMedications() { return medications; }
    public void setMedications(String medications) { this.medications = medications; }

    public String getDoctorPhone() { return doctorPhone; }
    public void setDoctorPhone(String doctorPhone) { this.doctorPhone = doctorPhone; }

    public CustomDate getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(CustomDate lastUpdated) { this.lastUpdated = lastUpdated; }

    @Override
    public String toString() {
        return medicalId + " - " + personName + " (" + bloodGroup + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MedicalInfo)) return false;
        MedicalInfo that = (MedicalInfo) o;
        return Objects.equals(medicalId, that.medicalId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(medicalId);
    }
}
