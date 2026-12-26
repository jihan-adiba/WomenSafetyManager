package ui;

import model.*;
import storage.DataManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Form 3 (Link Entity): Emergency Incident Log with aligned grid, severity radio buttons, date picker, and JTable.
 */
public class IncidentLogForm extends JPanel {
    private final DataManager dataManager;
    private final Runnable onDataChanged;

    private JTextField idField;
    private JTextField titleField;
    private JTextField locationField;
    private DatePickerPanel datePicker;
    private JComboBox<String> statusBox;
    private JComboBox<EmergencyContact> contactCombo;
    private JComboBox<MedicalInfo> medicalCombo;
    private JTextArea descriptionArea;
    private final Map<IncidentSeverity, JRadioButton> severityButtons = new EnumMap<>(IncidentSeverity.class);

    private DefaultTableModel tableModel;
    private JTable table;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;

    public IncidentLogForm(DataManager dataManager, Runnable onDataChanged, Runnable onBack) {
        this.dataManager = dataManager;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(16, 20, 18, 20));

        add(Theme.createBackHeader("Emergency Incident Log", onBack), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(buildFormCard(), BorderLayout.NORTH);
        center.add(buildTableCard(), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        refreshDropdowns();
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
        titleField = new JTextField(18);
        locationField = new JTextField(18);
        datePicker = new DatePickerPanel();
        statusBox = new JComboBox<>(new String[]{"Reported", "Escalated", "Under Review", "Resolved"});
        contactCombo = new JComboBox<>();
        medicalCombo = new JComboBox<>();

        Theme.styleTextField(idField);
        Theme.styleTextField(titleField);
        Theme.styleTextField(locationField);
        Theme.styleComboBox(statusBox);
        Theme.styleComboBox(contactCombo);
        Theme.styleComboBox(medicalCombo);

        descriptionArea = new JTextArea(2, 24);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(Theme.BODY_FONT);
        descriptionArea.setBorder(new EmptyBorder(4, 6, 4, 6));
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));

        Theme.addAlignedField(fields, g, 0, 0, "Incident ID:", idField);
        Theme.addAlignedField(fields, g, 1, 0, "Title *:", titleField);
        Theme.addAlignedField(fields, g, 0, 1, "Location *:", locationField);
        Theme.addAlignedField(fields, g, 1, 1, "Date:", datePicker);
        Theme.addAlignedField(fields, g, 0, 2, "Contact *:", contactCombo);
        Theme.addAlignedField(fields, g, 1, 2, "Medical Info *:", medicalCombo);
        Theme.addAlignedField(fields, g, 0, 3, "Status:", statusBox);

        JPanel sevPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        sevPanel.setOpaque(false);
        ButtonGroup sevGroup = new ButtonGroup();
        for (IncidentSeverity sev : IncidentSeverity.values()) {
            JRadioButton rb = new JRadioButton(sev.getLabel());
            rb.setToolTipText(sev.getDescription());
            rb.setFont(Theme.BODY_FONT);
            rb.setOpaque(false);
            severityButtons.put(sev, rb);
            sevGroup.add(rb);
            sevPanel.add(rb);
        }
        severityButtons.get(IncidentSeverity.MEDIUM).setSelected(true);
        Theme.addAlignedField(fields, g, 1, 3, "Severity:", sevPanel);

        g.gridwidth = 1;
        g.gridx = 0;
        g.gridy = 4;
        g.weightx = 0.0;
        g.fill = GridBagConstraints.NONE;
        g.anchor = GridBagConstraints.NORTHEAST;
        g.insets = new Insets(8, 4, 4, 8);
        JLabel dLbl = new JLabel("Description:");
        dLbl.setFont(Theme.LABEL_FONT);
        dLbl.setForeground(Theme.TEXT_DARK);
        fields.add(dLbl, g);

        g.gridx = 1;
        g.gridwidth = 3;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(6, 0, 4, 4);
        fields.add(descScroll, g);

        JButton clearBtn = Theme.createOutlineButton("Clear");
        JButton deleteBtn = Theme.createButton("Delete", Theme.DANGER);
        JButton updateBtn = Theme.createButton("Update", Theme.ACCENT);
        JButton addBtn = Theme.createButton("Log Incident", Theme.PRIMARY);

        clearBtn.addActionListener(e -> clearForm());
        deleteBtn.addActionListener(e -> deleteIncident());
        updateBtn.addActionListener(e -> updateIncident());
        addBtn.addActionListener(e -> addIncident());

        card.add(fields, BorderLayout.CENTER);
        card.add(Theme.createActionBar(clearBtn, deleteBtn, updateBtn, addBtn), BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = Theme.createCardPanel();
        card.setLayout(new BorderLayout(0, 10));

        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setOpaque(false);
        JLabel lbl = new JLabel("Logged Incidents");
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

        String[] columns = {"ID", "Title", "Location", "Date", "Severity", "Status", "Contact", "Medical Info", "Description"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(65);
        table.getColumnModel().getColumn(1).setPreferredWidth(135);
        table.getColumnModel().getColumn(2).setPreferredWidth(125);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
        table.getColumnModel().getColumn(5).setPreferredWidth(75);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);
        table.getColumnModel().getColumn(7).setPreferredWidth(115);
        table.getColumnModel().getColumn(8).setPreferredWidth(170);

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
                populateForm(dataManager.getIncidents().get(modelRow));
            }
        });

        card.add(topBar, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    public void refreshDropdowns() {
        contactCombo.removeAllItems();
        for (EmergencyContact c : dataManager.getContacts()) {
            contactCombo.addItem(c);
        }
        medicalCombo.removeAllItems();
        for (MedicalInfo m : dataManager.getMedicalRecords()) {
            medicalCombo.addItem(m);
        }
    }

    private IncidentSeverity getSelectedSeverity() {
        for (Map.Entry<IncidentSeverity, JRadioButton> entry : severityButtons.entrySet()) {
            if (entry.getValue().isSelected()) return entry.getKey();
        }
        return IncidentSeverity.MEDIUM;
    }

    private void populateForm(EmergencyIncident inc) {
        idField.setText(inc.getIncidentId());
        titleField.setText(inc.getTitle());
        locationField.setText(inc.getLocation());
        datePicker.setDate(inc.getIncidentDate());
        statusBox.setSelectedItem(inc.getStatus());
        descriptionArea.setText(inc.getDescription());
        severityButtons.get(inc.getSeverity()).setSelected(true);

        EmergencyContact c = dataManager.findContactById(inc.getContactId());
        if (c != null) contactCombo.setSelectedItem(c);
        MedicalInfo m = dataManager.findMedicalById(inc.getMedicalId());
        if (m != null) medicalCombo.setSelectedItem(m);
    }

    private void clearForm() {
        idField.setText(dataManager.nextIncidentId());
        titleField.setText("");
        locationField.setText("");
        datePicker.setDate(new CustomDate());
        statusBox.setSelectedItem("Reported");
        descriptionArea.setText("");
        severityButtons.get(IncidentSeverity.MEDIUM).setSelected(true);
        if (contactCombo.getItemCount() > 0) contactCombo.setSelectedIndex(0);
        if (medicalCombo.getItemCount() > 0) medicalCombo.setSelectedIndex(0);
        if (table != null) table.clearSelection();
    }

    private boolean validateInput() {
        if (titleField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (locationField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Location is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (contactCombo.getSelectedItem() == null || medicalCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                "Add at least one Contact and one Medical record first.",
                "Missing Linked Record", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void addIncident() {
        if (!validateInput()) return;
        EmergencyContact c = (EmergencyContact) contactCombo.getSelectedItem();
        MedicalInfo m = (MedicalInfo) medicalCombo.getSelectedItem();

        EmergencyIncident inc = new EmergencyIncident(
            dataManager.nextIncidentId(),
            titleField.getText().trim(),
            locationField.getText().trim(),
            datePicker.getDate(),
            getSelectedSeverity(),
            (String) statusBox.getSelectedItem(),
            descriptionArea.getText().trim(),
            c.getContactId(),
            m.getMedicalId()
        );
        dataManager.addIncident(inc);
        refreshTable();
        clearForm();
        onDataChanged.run();
        JOptionPane.showMessageDialog(this, "Incident logged.");
    }

    private void updateIncident() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a row to update.");
            return;
        }
        if (!validateInput()) return;
        int modelRow = table.convertRowIndexToModel(viewRow);
        EmergencyContact c = (EmergencyContact) contactCombo.getSelectedItem();
        MedicalInfo m = (MedicalInfo) medicalCombo.getSelectedItem();

        EmergencyIncident updated = new EmergencyIncident(
            idField.getText().trim(),
            titleField.getText().trim(),
            locationField.getText().trim(),
            datePicker.getDate(),
            getSelectedSeverity(),
            (String) statusBox.getSelectedItem(),
            descriptionArea.getText().trim(),
            c.getContactId(),
            m.getMedicalId()
        );
        dataManager.updateIncident(modelRow, updated);
        refreshTable();
        onDataChanged.run();
        JOptionPane.showMessageDialog(this, "Incident updated.");
    }

    private void deleteIncident() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a row to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete the selected incident?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        int modelRow = table.convertRowIndexToModel(viewRow);
        dataManager.deleteIncident(modelRow);
        refreshTable();
        clearForm();
        onDataChanged.run();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        List<EmergencyIncident> list = dataManager.getIncidents();
        for (EmergencyIncident inc : list) {
            EmergencyContact c = dataManager.findContactById(inc.getContactId());
            MedicalInfo m = dataManager.findMedicalById(inc.getMedicalId());
            String cDisplay = c != null ? c.getName() : inc.getContactId();
            String mDisplay = m != null ? m.getPersonName() : inc.getMedicalId();
            tableModel.addRow(new Object[]{
                inc.getIncidentId(), inc.getTitle(), inc.getLocation(),
                inc.getIncidentDate().toString(), inc.getSeverity().getLabel(),
                inc.getStatus(), cDisplay, mDisplay, inc.getDescription()
            });
        }
    }
}
