import model.CustomDate;
import storage.DataManager;

/**
 * Simple headless smoke test verifying:
 * 1. Three separate serialized files are created and reloaded.
 * 2. CustomDate validation works.
 * 3. Referential integrity prevents deleting linked records.
 */
public class SmokeTest {
    public static void main(String[] args) {
        DataManager dm = new DataManager();
        assertTrue(dm.getContacts().size() >= 3, "Expected sample contacts");
        assertTrue(dm.getMedicalRecords().size() >= 2, "Expected sample medical records");
        assertTrue(dm.getIncidents().size() >= 2, "Expected sample incidents");

        // Reload from disk to confirm Object Serialization round-trip
        DataManager dm2 = new DataManager();
        assertTrue(dm2.getContacts().size() == dm.getContacts().size(), "Contacts round-trip mismatch");
        assertTrue(dm2.getMedicalRecords().size() == dm.getMedicalRecords().size(), "Medical round-trip mismatch");
        assertTrue(dm2.getIncidents().size() == dm.getIncidents().size(), "Incidents round-trip mismatch");

        // Verify CustomDate validation
        assertTrue(CustomDate.isValid(29, 2, 2024), "Leap year date should be valid");
        assertTrue(!CustomDate.isValid(29, 2, 2025), "Non-leap year date should be invalid");

        // Verify referential integrity
        assertTrue(!dm2.deleteContact(0), "Referenced contact CON-001 must not be deleted");
        assertTrue(!dm2.deleteMedicalInfo(0), "Referenced medical MED-001 must not be deleted");

        System.out.println("SMOKE TEST PASSED: All 3 .ser files serialized/deserialized & verified!");
        System.out.println("  contacts=" + dm2.getContacts().size()
            + ", medical=" + dm2.getMedicalRecords().size()
            + ", incidents=" + dm2.getIncidents().size());
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError("FAILED: " + msg);
        }
    }
}
