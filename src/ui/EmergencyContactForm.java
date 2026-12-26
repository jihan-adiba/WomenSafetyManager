package ui;

import model.CustomDate;
import model.EmergencyContact;
import model.PriorityLevel;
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
 * Form 1: Emergency Contacts management with aligned grid, radio buttons, date picker, and JTable.
 */
public class EmergencyContactForm extends JPanel {
    private final DataManager dataManager;
    private final Runnable onDataChanged;

    private JTextField idField;
    private JTextField nameField;
    private JTextField phoneField;
    private JTextField relationField;
    private JTextField emailField;
    private DatePickerPanel datePicker;
    private final Map<PriorityLevel, JRadioButton> priorityButtons = new EnumMap<>(PriorityLevel.class);

    private DefaultTableModel tableModel;
    private JTable table;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;

    public EmergencyContactForm(DataManager dataManager, Runnable onDataChanged, Runnable onBack) {
        this.dataManager = dataManager;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(16, 20, 18, 20));

        add(Theme.createBackHeader("Emergency Contacts", onBack), BorderLayout.NORTH);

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

        nameField = new JTextField(18);
        phoneField = new JTextField(14);
        relationField = new JTextField(14);
        emailField = new JTextField(18);
        Theme.styleTextField(nameField);
        Theme.styleTextField(phoneField);
        Theme.styleTextField(relationField);
        Theme.styleTextField(emailField);

        datePicker = new DatePickerPanel();

        Theme.addAlignedField(fields, g, 0, 0, "Contact ID:", idField);
        Theme.addAlignedField(fields, g, 1, 0, "Full Name *:", nameField);
        Theme.addAlignedField(fields, g, 0, 1, "Phone *:", phoneField);
        Theme.addAlignedField(fields, g, 1, 1, "Relationship *:", relationField);
        Theme.addAlignedField(fields, g, 0, 2, "Email:", emailField);
        Theme.addAlignedField(fields, g, 1, 2, "Added Date:", datePicker);

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        radioPanel.setOpaque(false);
        ButtonGroup priorityGroup = new ButtonGroup();
        for (PriorityLevel level : PriorityLevel.values()) {
            JRadioButton rb = new JRadioButton(level.getLabel());
            rb.setFont(Theme.BODY_FONT);
            rb.setOpaque(false);
            priorityButtons.put(level, rb);
            priorityGroup.add(rb);
            radioPanel.add(rb);
        }
        priorityButtons.get(PriorityLevel.HIGH).setSelected(true);

        g.gridwidth = 1;
        g.gridx = 0;
        g.gridy = 3;
        g.weightx = 0.0;
        g.fill = GridBagConstraints.NONE;
        g.anchor = GridBagConstraints.EAST;
        g.insets = new Insets(6, 4, 4, 8);
        JLabel pLbl = new JLabel("Priority:");
        pLbl.setFont(Theme.LABEL_FONT);
        pLbl.setForeground(Theme.TEXT_DARK);
        fields.add(pLbl, g);

        g.gridx = 1;
        g.gridwidth = 3;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(6, 0, 4, 4);
        fields.add(radioPanel, g);

        JButton clearBtn = Theme.createOutlineButton("Clear");
        JButton deleteBtn = Theme.createButton("Delete", Theme.DANGER);
        JButton updateBtn = Theme.createButton("Update", Theme.ACCENT);
        JButton addBtn = Theme.createButton("Add Contact", Theme.PRIMARY);

        clearBtn.addActionListener(e -> clearForm());
        deleteBtn.addActionListener(e -> deleteContact());
        updateBtn.addActionListener(e -> updateContact());
        addBtn.addActionListener(e -> addContact());

        card.add(fields, BorderLayout.CENTER);
        card.add(Theme.createActionBar(clearBtn, deleteBtn, updateBtn, addBtn), BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = Theme.createCardPanel();
        card.setLayout(new BorderLayout(0, 10));

        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        topBar.setOpaque(false);
        JLabel lbl = new JLabel("Saved Contacts");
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

        String[] columns = {"ID", "Name", "Phone", "Relationship", "Priority", "Email", "Added Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(75);
        table.getColumnModel().getColumn(1).setPreferredWidth(145);
        table.getColumnModel().getColumn(2).setPreferredWidth(115);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(165);
        table.getColumnModel().getColumn(6).setPreferredWidth(95);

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
                populateForm(dataManager.getContacts().get(modelRow));
            }
        });

        card.add(topBar, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private PriorityLevel getSelectedPriority() {
        for (Map.Entry<PriorityLevel, JRadioButton> entry : priorityButtons.entrySet()) {
            if (entry.getValue().isSelected()) return entry.getKey();
        }
        return PriorityLevel.MEDIUM;
    }

    private void populateForm(EmergencyContact c) {
        idField.setText(c.getContactId());
        nameField.setText(c.getName());
        phoneField.setText(c.getPhone());
        relationField.setText(c.getRelationship());
        emailField.setText(c.getEmail());
        datePicker.setDate(c.getAddedDate());
        priorityButtons.get(c.getPriority()).setSelected(true);
    }

    private void clearForm() {
        idField.setText(dataManager.nextContactId());
        nameField.setText("");
        phoneField.setText("");
        relationField.setText("");
        emailField.setText("");
        datePicker.setDate(new CustomDate());
        priorityButtons.get(PriorityLevel.HIGH).setSelected(true);
        if (table != null) table.clearSelection();
    }

    private boolean validateInput() {
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (phoneField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Phone Number is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (relationField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Relationship is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void addContact() {
        if (!validateInput()) return;
        EmergencyContact c = new EmergencyContact(
            dataManager.nextContactId(),
            nameField.getText().trim(),
            phoneField.getText().trim(),
            relationField.getText().trim(),
            getSelectedPriority(),
            emailField.getText().trim(),
            datePicker.getDate()
        );
        dataManager.addContact(c);
        refreshTable();
        clearForm();
        onDataChanged.run();
        JOptionPane.showMessageDialog(this, "Contact saved.");
    }

    private void updateContact() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a row to update.");
            return;
        }
        if (!validateInput()) return;
        int modelRow = table.convertRowIndexToModel(viewRow);
        EmergencyContact updated = new EmergencyContact(
            idField.getText().trim(),
            nameField.getText().trim(),
            phoneField.getText().trim(),
            relationField.getText().trim(),
            getSelectedPriority(),
            emailField.getText().trim(),
            datePicker.getDate()
        );
        dataManager.updateContact(modelRow, updated);
        refreshTable();
        onDataChanged.run();
        JOptionPane.showMessageDialog(this, "Contact updated.");
    }

    private void deleteContact() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a row to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete the selected contact?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        int modelRow = table.convertRowIndexToModel(viewRow);
        if (!dataManager.deleteContact(modelRow)) {
            JOptionPane.showMessageDialog(this,
                "Cannot delete this contact because it is linked to an incident log.",
                "Record In Use", JOptionPane.ERROR_MESSAGE);
            return;
        }
        refreshTable();
        clearForm();
        onDataChanged.run();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        List<EmergencyContact> list = dataManager.getContacts();
        for (EmergencyContact c : list) {
            tableModel.addRow(new Object[]{
                c.getContactId(), c.getName(), c.getPhone(),
                c.getRelationship(), c.getPriority().getLabel(),
                c.getEmail(), c.getAddedDate().toString()
            });
        }
    }
}
