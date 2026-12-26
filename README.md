# Women Safety & Emergency Contact Manager

A Java Swing desktop application for managing emergency contacts, medical information, and emergency incident logs using Java Object Serialization.

## Features
1. **Emergency Contacts** (`EmergencyContactForm`): Add, update, delete, and search emergency contacts with `PriorityLevel` radio buttons, `CustomDate` date picker, and `JTable`. Saved to `data/contacts.ser`.
2. **Medical Information** (`MedicalInfoForm`): Manage blood group (`BloodGroup` enum), allergies, medical conditions, medications, doctor contact, `CustomDate` date picker, and `JTable`. Saved to `data/medical_info.ser`.
3. **Emergency Incident Log** (`IncidentLogForm`): Link an `EmergencyContact` and a `MedicalInfo` record with `IncidentSeverity` radio buttons, `CustomDate` date picker, status, and `JTable`. Saved to `data/incidents.ser`.

All forms can be opened from the top menu bar (`File`, `Records`, `Help`) or from the main dashboard.

## Project Files
- `src/model/` — `CustomDate`, `PriorityLevel`, `BloodGroup`, `IncidentSeverity`, `EmergencyContact`, `MedicalInfo`, `EmergencyIncident`
- `src/storage/` — `FileStorage`, `DataManager`
- `src/ui/` — `MainFrame`, `Theme`, `DatePickerPanel`, `EmergencyContactForm`, `MedicalInfoForm`, `IncidentLogForm`
- `run.bat` — Compile and run on Windows

## How to Run
Double-click `run.bat`, or run in terminal:
```bash
javac -encoding UTF-8 -d bin src/model/*.java src/storage/*.java src/ui/*.java
java -cp bin ui.MainFrame
```
