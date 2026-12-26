package ui;

import model.CustomDate;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Custom Swing Date Picker component using a popup calendar dialog.
 * Works with our custom model.CustomDate class without external JAR dependencies.
 */
public class DatePickerPanel extends JPanel {
    private final JTextField dateField;
    private final JButton pickButton;
    private CustomDate selectedDate;

    public DatePickerPanel() {
        this(new CustomDate());
    }

    public DatePickerPanel(CustomDate initialDate) {
        super(new BorderLayout(4, 0));
        setOpaque(false);
        this.selectedDate = initialDate != null ? initialDate : new CustomDate();

        dateField = new JTextField(this.selectedDate.toString(), 11);
        dateField.setEditable(false);
        dateField.setBackground(Color.WHITE);
        Theme.styleTextField(dateField);

        pickButton = new JButton("Pick");
        pickButton.setFont(new Font("SansSerif", Font.BOLD, 11));
        pickButton.setBackground(Theme.PRIMARY);
        pickButton.setForeground(Color.WHITE);
        pickButton.setFocusPainted(false);
        pickButton.setBorderPainted(false);
        pickButton.setOpaque(true);
        pickButton.setPreferredSize(new Dimension(56, Theme.INPUT_HEIGHT));
        pickButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        pickButton.addActionListener(e -> openCalendarDialog());

        add(dateField, BorderLayout.CENTER);
        add(pickButton, BorderLayout.EAST);
    }

    public CustomDate getDate() {
        return selectedDate;
    }

    public void setDate(CustomDate date) {
        this.selectedDate = date != null ? date : new CustomDate();
        dateField.setText(this.selectedDate.toString());
    }

    private void openCalendarDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Select Date", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout(8, 8));
        ((JPanel) dialog.getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        final int[] currentYear = {selectedDate.getYear()};
        final int[] currentMonth = {selectedDate.getMonth()};

        String[] monthNames = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        };

        JComboBox<String> monthBox = new JComboBox<>(monthNames);
        monthBox.setSelectedIndex(currentMonth[0] - 1);

        SpinnerNumberModel yearModel = new SpinnerNumberModel(currentYear[0], 1900, 2100, 1);
        JSpinner yearSpinner = new JSpinner(yearModel);
        yearSpinner.setEditor(new JSpinner.NumberEditor(yearSpinner, "#"));

        JButton prevBtn = new JButton("<");
        JButton nextBtn = new JButton(">");

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        navPanel.add(prevBtn);
        navPanel.add(monthBox);
        navPanel.add(yearSpinner);
        navPanel.add(nextBtn);

        JPanel gridPanel = new JPanel(new GridLayout(0, 7, 3, 3));

        Runnable refreshCalendar = () -> {
            gridPanel.removeAll();
            String[] days = {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"};
            for (String d : days) {
                JLabel lbl = new JLabel(d, SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                lbl.setForeground(Theme.PRIMARY);
                gridPanel.add(lbl);
            }

            YearMonth ym = YearMonth.of(currentYear[0], currentMonth[0]);
            LocalDate firstDay = ym.atDay(1);
            int offset = firstDay.getDayOfWeek().getValue() % 7; // Sunday = 0
            for (int i = 0; i < offset; i++) {
                gridPanel.add(new JLabel(""));
            }

            int daysInMonth = ym.lengthOfMonth();
            for (int day = 1; day <= daysInMonth; day++) {
                final int d = day;
                JButton dayBtn = new JButton(String.valueOf(d));
                dayBtn.setMargin(new Insets(3, 3, 3, 3));
                dayBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                dayBtn.setFocusPainted(false);

                boolean isSelected = (d == selectedDate.getDay()
                    && currentMonth[0] == selectedDate.getMonth()
                    && currentYear[0] == selectedDate.getYear());
                if (isSelected) {
                    dayBtn.setBackground(Theme.ACCENT);
                    dayBtn.setForeground(Color.WHITE);
                    dayBtn.setOpaque(true);
                    dayBtn.setBorderPainted(false);
                } else {
                    dayBtn.setBackground(Color.WHITE);
                }

                dayBtn.addActionListener(ev -> {
                    setDate(new CustomDate(d, currentMonth[0], currentYear[0]));
                    dialog.dispose();
                });
                gridPanel.add(dayBtn);
            }

            gridPanel.revalidate();
            gridPanel.repaint();
        };

        monthBox.addActionListener(e -> {
            currentMonth[0] = monthBox.getSelectedIndex() + 1;
            refreshCalendar.run();
        });
        yearSpinner.addChangeListener(e -> {
            currentYear[0] = (Integer) yearSpinner.getValue();
            refreshCalendar.run();
        });
        prevBtn.addActionListener(e -> {
            currentMonth[0]--;
            if (currentMonth[0] < 1) {
                currentMonth[0] = 12;
                currentYear[0]--;
            }
            monthBox.setSelectedIndex(currentMonth[0] - 1);
            yearSpinner.setValue(currentYear[0]);
            refreshCalendar.run();
        });
        nextBtn.addActionListener(e -> {
            currentMonth[0]++;
            if (currentMonth[0] > 12) {
                currentMonth[0] = 1;
                currentYear[0]++;
            }
            monthBox.setSelectedIndex(currentMonth[0] - 1);
            yearSpinner.setValue(currentYear[0]);
            refreshCalendar.run();
        });

        JButton todayBtn = new JButton("Today");
        todayBtn.addActionListener(e -> {
            setDate(new CustomDate());
            dialog.dispose();
        });
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(todayBtn);

        refreshCalendar.run();

        dialog.add(navPanel, BorderLayout.NORTH);
        dialog.add(gridPanel, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setSize(340, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
