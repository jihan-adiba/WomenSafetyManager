package storage;

import model.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Central DataManager managing three separate serialized files:
 *  - data/contacts.ser      (EmergencyContact records)
 *  - data/medical_info.ser  (MedicalInfo records)
 *  - data/incidents.ser     (EmergencyIncident link records)
 */
public class DataManager {
    public static final String CONTACTS_FILE = "data/contacts.ser";
    public static final String MEDICAL_FILE = "data/medical_info.ser";
    public static final String INCIDENTS_FILE = "data/incidents.ser";

    private final FileStorage<EmergencyContact> contactStorage = new FileStorage<>(CONTACTS_FILE);
    private final FileStorage<MedicalInfo> medicalStorage = new FileStorage<>(MEDICAL_FILE);
    private final FileStorage<EmergencyIncident> incidentStorage = new FileStorage<>(INCIDENTS_FILE);

    private List<EmergencyContact> contacts = new ArrayList<>();
    private List<MedicalInfo> medicalRecords = new ArrayList<>();
    private List<EmergencyIncident> incidents = new ArrayList<>();

    public DataManager() {
        loadAll();
        if (contacts.isEmpty() && medicalRecords.isEmpty() && incidents.isEmpty()) {
            seedSampleData();
            saveAll();
        }
    }

    private void loadAll() {
        try {
            contacts = contactStorage.loadAll();
        } catch (IOException | ClassNotFoundException e) {
            contacts = new ArrayList<>();
        }
        try {
            medicalRecords = medicalStorage.loadAll();
        } catch (IOException | ClassNotFoundException e) {
            medicalRecords = new ArrayList<>();
        }
        try {
            incidents = incidentStorage.loadAll();
        } catch (IOException | ClassNotFoundException e) {
            incidents = new ArrayList<>();
        }
    }

    public void saveAll() {
        saveContacts();
        saveMedicalRecords();
        saveIncidents();
    }

    public void saveContacts() {
        try {
            contactStorage.saveAll(contacts);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save contacts to " + CONTACTS_FILE, e);
        }
    }

    public void saveMedicalRecords() {
        try {
            medicalStorage.saveAll(medicalRecords);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save medical info to " + MEDICAL_FILE, e);
        }
    }

    public void saveIncidents() {
        try {
            incidentStorage.saveAll(incidents);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save incidents to " + INCIDENTS_FILE, e);
        }
    }

    private void seedSampleData() {
        contacts.add(new EmergencyContact(
            "CON-001", "Farhana Rahman", "01711-234567", "Mother",
            PriorityLevel.HIGH, "farhana@example.com", new CustomDate(10, 12, 2026)
        ));
        contacts.add(new EmergencyContact(
            "CON-002", "Nusrat Jahan", "01819-765432", "Sister",
            PriorityLevel.HIGH, "nusrat@example.com", new CustomDate(12, 12, 2026)
        ));
        contacts.add(new EmergencyContact(
            "CON-003", "Tanvir Ahmed", "01912-334455", "Brother",
            PriorityLevel.MEDIUM, "tanvir@example.com", new CustomDate(15, 12, 2026)
        ));

        medicalRecords.add(new MedicalInfo(
            "MED-001", "Adiba Islam", BloodGroup.O_POS,
            "Penicillin", "Mild Asthma", "Salbutamol Inhaler",
            "01715-889900", new CustomDate(18, 12, 2026)
        ));
        medicalRecords.add(new MedicalInfo(
            "MED-002", "Nusrat Jahan", BloodGroup.B_POS,
            "Peanuts", "None", "None",
            "01720-112233", new CustomDate(20, 12, 2026)
        ));

        incidents.add(new EmergencyIncident(
            "INC-001", "Late Night Ride Alert", "Dhanmondi 27, Dhaka",
            new CustomDate(21, 12, 2026), IncidentSeverity.MEDIUM,
            "Resolved", "Driver took an unexpected detour; shared live location and informed Mother.",
            "CON-001", "MED-001"
        ));
        incidents.add(new EmergencyIncident(
            "INC-002", "Harassment Near Bus Stop", "Farmgate Footbridge, Dhaka",
            new CustomDate(22, 12, 2026), IncidentSeverity.HIGH,
            "Reported", "Notified emergency contact immediately and walked into a nearby crowded shop.",
            "CON-002", "MED-001"
        ));
    }

    // --- Contacts CRUD ---
    public List<EmergencyContact> getContacts() {
        return Collections.unmodifiableList(contacts);
    }

    public String nextContactId() {
        return generateNextId("CON-", contacts.stream().map(EmergencyContact::getContactId).toList());
    }

    public void addContact(EmergencyContact contact) {
        contacts.add(contact);
        saveContacts();
    }

    public void updateContact(int index, EmergencyContact contact) {
        contacts.set(index, contact);
        saveContacts();
    }

    public boolean deleteContact(int index) {
        String id = contacts.get(index).getContactId();
        boolean referenced = incidents.stream().anyMatch(i -> id.equals(i.getContactId()));
        if (referenced) {
            return false;
        }
        contacts.remove(index);
        saveContacts();
        return true;
    }

    public EmergencyContact findContactById(String id) {
        for (EmergencyContact c : contacts) {
            if (c.getContactId().equals(id)) return c;
        }
        return null;
    }

    // --- Medical Info CRUD ---
    public List<MedicalInfo> getMedicalRecords() {
        return Collections.unmodifiableList(medicalRecords);
    }

    public String nextMedicalId() {
        return generateNextId("MED-", medicalRecords.stream().map(MedicalInfo::getMedicalId).toList());
    }

    public void addMedicalInfo(MedicalInfo info) {
        medicalRecords.add(info);
        saveMedicalRecords();
    }

    public void updateMedicalInfo(int index, MedicalInfo info) {
        medicalRecords.set(index, info);
        saveMedicalRecords();
    }

    public boolean deleteMedicalInfo(int index) {
        String id = medicalRecords.get(index).getMedicalId();
        boolean referenced = incidents.stream().anyMatch(i -> id.equals(i.getMedicalId()));
        if (referenced) {
            return false;
        }
        medicalRecords.remove(index);
        saveMedicalRecords();
        return true;
    }

    public MedicalInfo findMedicalById(String id) {
        for (MedicalInfo m : medicalRecords) {
            if (m.getMedicalId().equals(id)) return m;
        }
        return null;
    }

    // --- Incidents CRUD ---
    public List<EmergencyIncident> getIncidents() {
        return Collections.unmodifiableList(incidents);
    }

    public String nextIncidentId() {
        return generateNextId("INC-", incidents.stream().map(EmergencyIncident::getIncidentId).toList());
    }

    public void addIncident(EmergencyIncident incident) {
        incidents.add(incident);
        saveIncidents();
    }

    public void updateIncident(int index, EmergencyIncident incident) {
        incidents.set(index, incident);
        saveIncidents();
    }

    public void deleteIncident(int index) {
        incidents.remove(index);
        saveIncidents();
    }

    private String generateNextId(String prefix, List<String> existingIds) {
        int max = 0;
        for (String id : existingIds) {
            if (id != null && id.startsWith(prefix)) {
                try {
                    int n = Integer.parseInt(id.substring(prefix.length()));
                    if (n > max) max = n;
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("%s%03d", prefix, max + 1);
    }
}
