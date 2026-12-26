package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Shared colors, fonts, and alignment helpers for a clean desktop look.
 */
public final class Theme {
    public static final Color PRIMARY = new Color(30, 58, 95);       // Clean slate blue
    public static final Color ACCENT = new Color(15, 118, 110);      // Muted teal
    public static final Color DANGER = new Color(185, 28, 28);       // Clean red
    public static final Color BG = new Color(243, 244, 246);         // Soft neutral gray
    public static final Color CARD = Color.WHITE;
    public static final Color ALT_ROW = new Color(248, 250, 252);    // Subtle table zebra
    public static final Color BORDER = new Color(209, 213, 219);     // Hairline border
    public static final Color TEXT_DARK = new Color(17, 24, 39);
    public static final Color TEXT_MUTED = new Color(75, 85, 99);
    public static final Color READONLY_BG = new Color(241, 245, 249);

    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 19);
    public static final Font SECTION_FONT = new Font("SansSerif", Font.BOLD, 13);
    public static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 12);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 12);

    public static final int INPUT_HEIGHT = 28;

    private Theme() {}

    public static void styleTextField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, INPUT_HEIGHT));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(3, 8, 3, 8)
        ));
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(BODY_FONT);
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, INPUT_HEIGHT));
        combo.setBackground(CARD);
    }

    public static JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(7, 16, 7, 16));
        return btn;
    }

    public static JButton createOutlineButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(CARD);
        btn.setForeground(TEXT_DARK);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(6, 14, 6, 14)
        ));
        return btn;
    }

    public static JPanel createBackHeader(String title, Runnable onBack) {
        JPanel wrap = new JPanel(new BorderLayout(0, 8));
        wrap.setBackground(BG);

        JPanel bar = new JPanel(new BorderLayout(14, 0));
        bar.setOpaque(false);

        if (onBack != null) {
            JButton backBtn = createOutlineButton("Back");
            backBtn.addActionListener(e -> onBack.run());
            JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            btnWrap.setOpaque(false);
            btnWrap.add(backBtn);
            bar.add(btnWrap, BorderLayout.WEST);
        }

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(TITLE_FONT);
        titleLbl.setForeground(TEXT_DARK);
        bar.add(titleLbl, BorderLayout.CENTER);

        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER);

        wrap.add(bar, BorderLayout.CENTER);
        wrap.add(sep, BorderLayout.SOUTH);
        return wrap;
    }

    public static void addAlignedField(JPanel panel, GridBagConstraints g,
                                       int colPair, int row, String labelText, Component comp) {
        int baseCol = colPair * 2;
        g.gridwidth = 1;
        g.gridx = baseCol;
        g.gridy = row;
        g.weightx = 0.0;
        g.fill = GridBagConstraints.NONE;
        g.anchor = GridBagConstraints.EAST;
        g.insets = new Insets(6, colPair == 0 ? 4 : 20, 6, 8);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(LABEL_FONT);
        lbl.setForeground(TEXT_DARK);
        panel.add(lbl, g);

        g.gridx = baseCol + 1;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(6, 0, 6, 4);
        panel.add(comp, g);
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setRowHeight(27);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_DARK);
        table.setGridColor(new Color(226, 232, 240));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setFillsViewportHeight(true);

        // Zebra row striping with padding
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? CARD : ALT_ROW);
                    c.setForeground(TEXT_DARK);
                }
                if (c instanceof JLabel) {
                    ((JLabel) c).setBorder(new EmptyBorder(0, 8, 0, 8));
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(new Color(229, 231, 235));
        header.setForeground(TEXT_DARK);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 30));
    }

    public static JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            new EmptyBorder(14, 16, 14, 16)
        ));
        return card;
    }

    public static JPanel createActionBar(JButton... buttons) {
        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setOpaque(false);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(229, 231, 235));
        wrap.add(sep, BorderLayout.NORTH);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        row.setOpaque(false);
        for (JButton btn : buttons) {
            row.add(btn);
        }
        wrap.add(row, BorderLayout.CENTER);
        return wrap;
    }
}
