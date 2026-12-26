package ui;

import storage.DataManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Main application window for Women Safety & Emergency Contact Manager.
 */
public class MainFrame extends JFrame {
    public static final String CARD_HOME = "HOME";
    public static final String CARD_CONTACTS = "CONTACTS";
    public static final String CARD_MEDICAL = "MEDICAL";
    public static final String CARD_INCIDENTS = "INCIDENTS";

    private final DataManager dataManager;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final EmergencyContactForm contactForm;
    private final MedicalInfoForm medicalForm;
    private final IncidentLogForm incidentForm;

    private JLabel contactCountLbl;
    private JLabel medicalCountLbl;
    private JLabel incidentCountLbl;
    private JLabel statusFooterLbl;

    public MainFrame() {
        super("Women Safety & Emergency Contact Manager");
        this.dataManager = new DataManager();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 680);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);

        Runnable goHome = () -> showCard(CARD_HOME);
        Runnable onDataChanged = this::handleRelatedDataChanged;

        contactForm = new EmergencyContactForm(dataManager, onDataChanged, goHome);
        medicalForm = new MedicalInfoForm(dataManager, onDataChanged, goHome);
        incidentForm = new IncidentLogForm(dataManager, this::updateDashboardCounts, goHome);

        contentPanel.add(buildHomePanel(), CARD_HOME);
        contentPanel.add(contactForm, CARD_CONTACTS);
        contentPanel.add(medicalForm, CARD_MEDICAL);
        contentPanel.add(incidentForm, CARD_INCIDENTS);

        setJMenuBar(buildMenuBar());
        add(contentPanel, BorderLayout.CENTER);
        updateDashboardCounts();
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem homeItem = new JMenuItem("Home");
        JMenuItem saveItem = new JMenuItem("Save All");
        JMenuItem exitItem = new JMenuItem("Exit");
        homeItem.addActionListener(e -> showCard(CARD_HOME));
        saveItem.addActionListener(e -> {
            dataManager.saveAll();
            JOptionPane.showMessageDialog(this, "All records saved.");
        });
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(homeItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu formsMenu = new JMenu("Records");
        JMenuItem contactsItem = new JMenuItem("Emergency Contacts");
        JMenuItem medicalItem = new JMenuItem("Medical Info");
        JMenuItem incidentsItem = new JMenuItem("Incident Log");
        contactsItem.addActionListener(e -> showCard(CARD_CONTACTS));
        medicalItem.addActionListener(e -> showCard(CARD_MEDICAL));
        incidentsItem.addActionListener(e -> {
            incidentForm.refreshDropdowns();
            incidentForm.refreshTable();
            showCard(CARD_INCIDENTS);
        });
        formsMenu.add(contactsItem);
        formsMenu.add(medicalItem);
        formsMenu.add(incidentsItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Women Safety & Emergency Contact Manager\nJava Swing Desktop Application",
            "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(formsMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    private JPanel buildHomePanel() {
        JPanel home = new JPanel(new BorderLayout(0, 20));
        home.setBackground(Theme.BG);
        home.setBorder(new EmptyBorder(36, 40, 24, 40));

        // Clean Header with thin divider
        JPanel headerWrap = new JPanel(new BorderLayout(0, 12));
        headerWrap.setOpaque(false);

        JPanel headerText = new JPanel(new BorderLayout(0, 4));
        headerText.setOpaque(false);
        JLabel title = new JLabel("Women Safety & Emergency Contact Manager");
        title.setFont(new Font("SansSerif", Font.BOLD, 23));
        title.setForeground(Theme.TEXT_DARK);
        JLabel sub = new JLabel("Choose a record section below or use the Records menu.");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sub.setForeground(Theme.TEXT_MUTED);
        headerText.add(title, BorderLayout.NORTH);
        headerText.add(sub, BorderLayout.SOUTH);

        JSeparator divider = new JSeparator();
        divider.setForeground(Theme.BORDER);
        headerWrap.add(headerText, BorderLayout.CENTER);
        headerWrap.add(divider, BorderLayout.SOUTH);

        // Balanced 3-column card grid
        JPanel grid = new JPanel(new GridLayout(1, 3, 18, 0));
        grid.setOpaque(false);

        contactCountLbl = new JLabel("0 saved");
        medicalCountLbl = new JLabel("0 saved");
        incidentCountLbl = new JLabel("0 saved");

        grid.add(createSectionCard(
            "Emergency Contacts",
            "Trusted phone numbers, relationships, and priority levels.",
            contactCountLbl,
            Theme.PRIMARY,
            CARD_CONTACTS
        ));
        grid.add(createSectionCard(
            "Medical Info",
            "Blood group, allergies, conditions, medications, and doctor phone.",
            medicalCountLbl,
            Theme.ACCENT,
            CARD_MEDICAL
        ));
        grid.add(createSectionCard(
            "Incident Log",
            "Incident date, location, severity, and linked contact/medical info.",
            incidentCountLbl,
            Theme.DANGER,
            CARD_INCIDENTS
        ));

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        GridBagConstraints cg = new GridBagConstraints();
        cg.gridx = 0;
        cg.gridy = 0;
        cg.weightx = 1.0;
        cg.fill = GridBagConstraints.HORIZONTAL;
        cg.anchor = GridBagConstraints.NORTH;
        centerWrap.add(grid, cg);

        // Subtle footer status bar
        statusFooterLbl = new JLabel("");
        statusFooterLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        statusFooterLbl.setForeground(Theme.TEXT_MUTED);
        statusFooterLbl.setHorizontalAlignment(SwingConstants.CENTER);

        home.add(headerWrap, BorderLayout.NORTH);
        home.add(centerWrap, BorderLayout.CENTER);
        home.add(statusFooterLbl, BorderLayout.SOUTH);
        return home;
    }

    private JPanel createSectionCard(String title, String desc, JLabel countLbl,
                                     Color accentColor, String targetCard) {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(Theme.CARD);
        card.setPreferredSize(new Dimension(280, 195));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1),
                BorderFactory.createMatteBorder(3, 0, 0, 0, accentColor)
            ),
            new EmptyBorder(16, 18, 16, 18)
        ));

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        titleLbl.setForeground(Theme.TEXT_DARK);

        JTextArea descArea = new JTextArea(desc);
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setOpaque(false);
        descArea.setFont(Theme.BODY_FONT);
        descArea.setForeground(Theme.TEXT_MUTED);
        top.add(titleLbl, BorderLayout.NORTH);
        top.add(descArea, BorderLayout.CENTER);

        countLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        countLbl.setForeground(accentColor);

        JButton openBtn = Theme.createButton("Open", accentColor);
        openBtn.addActionListener(e -> showCard(targetCard));

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(countLbl, BorderLayout.NORTH);
        bottom.add(openBtn, BorderLayout.SOUTH);

        card.add(top, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void showCard(String cardName) {
        if (CARD_HOME.equals(cardName)) {
            updateDashboardCounts();
        }
        cardLayout.show(contentPanel, cardName);
    }

    private void handleRelatedDataChanged() {
        updateDashboardCounts();
        if (incidentForm != null) {
            incidentForm.refreshDropdowns();
            incidentForm.refreshTable();
        }
    }

    private void updateDashboardCounts() {
        int c = dataManager.getContacts().size();
        int m = dataManager.getMedicalRecords().size();
        int i = dataManager.getIncidents().size();
        contactCountLbl.setText(c + (c == 1 ? " record" : " records"));
        medicalCountLbl.setText(m + (m == 1 ? " record" : " records"));
        incidentCountLbl.setText(i + (i == 1 ? " record" : " records"));
        statusFooterLbl.setText("Total saved records: " + (c + m + i));
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
