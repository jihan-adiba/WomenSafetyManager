package ui;

import model.BloodGroup;
import model.CustomDate;
import model.MedicalInfo;
import storage.DataManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

/**
 * Form 2: Medical Information management with aligned grid, blood group enum, date picker, and JTable.
 */
public class MedicalInfoForm extends JPanel {
    private final DataManager dataManager;
    private final Runnable onDataChanged;

    private JTextField idField;
    private JTextField personNameField;
    private JComboBox<BloodGroup> bloodGroupBox;
    private JTextField allergiesField;
    private JTextField conditionsField;
    private JTextField medicationsField;
    private JTextField doctorPhoneField;
    private DatePickerPanel datePicker;

    private DefaultTableModel tableModel;
    private JTable table;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;

    public MedicalInfoForm(DataManager dataManager, Runnable onDataChanged, Runnable onBack) {
        this.dataManager = dataManager;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(16, 20, 18, 20));

        add(Theme.createBackHeader("Medical Information", onBack), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(buildFormCard(), BorderLayout.NORTH);
        center.add(buildTableCard(), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        clearForm();
        refreshTable();
    }

    private JPanel buildFormCard() {
        JPanel card = Theme.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();

        idField = new JTextField(12);
        idField.setEditable(false);
        idField.setBackground(Theme.READONLY_BG);
        Theme.styleTextField(idField);

        personNameField = new JTextField(18);
        bloodGroupBox = new JComboBox<>(BloodGroup.values());
        allergiesField = new JTextField(18);
        conditionsField = new JTextField(18);
        medicationsField = new JTextField(18);
        doctorPhoneField = new JTextField(14);
        datePicker = new DatePickerPanel();

        Theme.styleTextField(personNameField);
        Theme.styleComboBox(bloodGroupBox);
        Theme.styleTextField(allergiesField);
        Theme.styleTextField(conditionsField);
        Theme.styleTextField(medicationsField);
        Theme.styleTextField(doctorPhoneField);

        Theme.addAlignedField(fields, g, 0, 0, "Medical ID:", idField);
        Theme.addAlignedField(fields, g, 1, 0, "Person Name *:", personNameField);
        Theme.addAlignedField(fields, g, 0, 1, "Blood Group:", bloodGroupBox);
        Theme.addAlignedField(fields, g, 1, 1, "Last Updated:", datePicker);
        Theme.addAlignedField(fields, g, 0, 2, "Allergies:", allergiesField);
        Theme.addAlignedField(fields, g, 1, 2, "Conditions:", conditionsField);
        Theme.addAlignedField(fields, g, 0, 3, "Medications:", medicationsField);
        Theme.addAlignedField(fields, g, 1, 3, "Doctor Phone:", doctorPhoneField);

        JButton clearBtn = Theme.createOutlineButton("Clear");
        JButton deleteBtn = Theme.createButton("Delete", Theme.DANGER);
        JButton updateBtn = Theme.createButton("Update", Theme.ACCENT);
        JButton addBtn = Theme.createButton("Add Record", Theme.PRIMARY);

        clearBtn.addActionListener(e -> clearForm());
        deleteBtn.addActionListener(e -> deleteRecord());
        updateBtn.addActionListener(e -> updateRecord());
        addBtn.addActionListener(e -> addRecord());

        card.add(fields, BorderLayout.CENTER);
        card.add(Theme.createActionBar(clearBtn, deleteBtn, updateBtn, addBtn), BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = Theme.createCardPanel();
        card.setLayout(new BorderLayout(0, 10));

        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setOpaque(false);
        JLabel lbl = new JLabel("Saved Medical Records");
        lbl.setFont(Theme.SECTION_FONT);
        lbl.setForeground(Theme.TEXT_DARK);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchPanel.setOpaque(false);
        JLabel sLbl = new JLabel("Search:");
        sLbl.setFont(Theme.BODY_FONT);
        searchField = new JTextField(16);
        Theme.styleTextField(searchField);
        searchPanel.add(sLbl);
        searchPanel.add(searchField);

        topBar.add(lbl, BorderLayout.WEST);
        topBar.add(searchPanel, BorderLayout.EAST);

        String[] columns = {"ID", "Person Name", "Blood", "Allergies", "Conditions", "Medications", "Doctor Phone", "Updated"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(125);
        table.getColumnModel().getColumn(2).setPreferredWidth(55);
        table.getColumnModel().getColumn(3).setPreferredWidth(95);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(125);
        table.getColumnModel().getColumn(6).setPreferredWidth(105);
        table.getColumnModel().getColumn(7).setPreferredWidth(85);

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void filter() {
                String text = searchField.getText().trim();
                sorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + text));
            }
            @Override public void insertUpdate(DocumentEvent e) { filter(); }
            @Override public void removeUpdate(DocumentEvent e) { filter(); }
            @Override public void changedUpdate(DocumentEvent e) { filter(); }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int modelRow = table.convertRowIndexToModel(table.getSelectedRow());
                populateForm(dataManager.getMedicalRecords().get(modelRow));
            }
        });

        card.add(topBar, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private void populateForm(MedicalInfo m) {
        idField.setText(m.getMedicalId());
        personNameField.setText(m.getPersonName());
        bloodGroupBox.setSelectedItem(m.getBloodGroup());
        allergiesField.setText(m.getAllergies());
        conditionsField.setText(m.getConditions());
        medicationsField.setText(m.getMedications());
        doctorPhoneField.setText(m.getDoctorPhone());
        datePicker.setDate(m.getLastUpdated());
    }

    private void clearForm() {
        idField.setText(dataManager.nextMedicalId());
        personNameField.setText("");
        bloodGroupBox.setSelectedItem(BloodGroup.O_POS);
        allergiesField.setText("None");
        conditionsField.setText("None");
        medicationsField.setText("None");
        doctorPhoneField.setText("");
        datePicker.setDate(new CustomDate());
        if (table != null) table.clearSelection();
    }

    private boolean validateInput() {
        if (personNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Person Name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void addRecord() {
        if (!validateInput()) return;
        MedicalInfo info = new MedicalInfo(
            dataManager.nextMedicalId(),
            personNameField.getText().trim(),
            (BloodGroup) bloodGroupBox.getSelectedItem(),
            allergiesField.getText().trim(),
            conditionsField.getText().trim(),
            medicationsField.getText().trim(),
            doctorPhoneField.getText().trim(),
            datePicker.getDate()
        );
        dataManager.addMedicalInfo(info);
        refreshTable();
        clearForm();
        onDataChanged.run();
        JOptionPane.showMessageDialog(this, "Medical record saved.");
    }

    private void updateRecord() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a row to update.");
            return;
        }
        if (!validateInput()) return;
        int modelRow = table.convertRowIndexToModel(viewRow);
        MedicalInfo updated = new MedicalInfo(
            idField.getText().trim(),
            personNameField.getText().trim(),
            (BloodGroup) bloodGroupBox.getSelectedItem(),
            allergiesField.getText().trim(),
            conditionsField.getText().trim(),
            medicationsField.getText().trim(),
            doctorPhoneField.getText().trim(),
            datePicker.getDate()
        );
        dataManager.updateMedicalInfo(modelRow, updated);
        refreshTable();
        onDataChanged.run();
        JOptionPane.showMessageDialog(this, "Medical record updated.");
    }

    private void deleteRecord() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a row to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete the selected medical record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        int modelRow = table.convertRowIndexToModel(viewRow);
        if (!dataManager.deleteMedicalInfo(modelRow)) {
            JOptionPane.showMessageDialog(this,
                "Cannot delete this medical profile because it is linked to an incident log.",
                "Record In Use", JOptionPane.ERROR_MESSAGE);
            return;
        }
        refreshTable();
        clearForm();
        onDataChanged.run();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        List<MedicalInfo> list = dataManager.getMedicalRecords();
        for (MedicalInfo m : list) {
            tableModel.addRow(new Object[]{
                m.getMedicalId(), m.getPersonName(), m.getBloodGroup().getSymbol(),
                m.getAllergies(), m.getConditions(), m.getMedications(),
                m.getDoctorPhone(), m.getLastUpdated().toString()
            });
        }
    }
}
