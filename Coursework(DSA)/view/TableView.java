package view;

import model.DiningZone;
import model.TableRecord;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Queue;

/**
 * View component built with Java Swing, featuring a sleek hospitality palette,
 * CardLayout navigation, KPI cards, Queue strip, and CRUD forms.
 */
public class TableView extends JFrame {
    // Theme Palette (Warm Slate & Amber/Emerald)
    private static final Color SIDEBAR_BG = new Color(28, 37, 44);
    private static final Color SIDEBAR_BTN = new Color(43, 56, 67);
    private static final Color ACCENT_GREEN = new Color(39, 174, 96);
    private static final Color ACCENT_BLUE = new Color(41, 128, 185);
    private static final Color ACCENT_AMBER = new Color(211, 138, 18);
    private static final Color ACCENT_RED = new Color(192, 57, 43);
    private static final Color MAIN_BG = new Color(245, 247, 250);
    private static final Color CARD_BG = Color.WHITE;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    // KPI Labels
    private final JLabel lblHomeTotal = new JLabel("0");
    private final JLabel lblHomeAvailable = new JLabel("0");
    private final JLabel lblHomeActive = new JLabel("0");
    private final JLabel lblDashSeats = new JLabel("0");
    private final JLabel lblDashActive = new JLabel("0");
    private final JLabel lblDashRevenue = new JLabel("NPR 0.00");

    // Queue Panel
    private final JPanel recentQueuePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));

    // CRUD Form Inputs
    public JTextField txtId = new JTextField();
    public JTextField txtTableNo = new JTextField();
    public JComboBox<DiningZone> cmbZone = new JComboBox<>();
    public JTextField txtCapacity = new JTextField();
    public JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Available", "Occupied", "Reserved"});
    public JTextField txtGuestName = new JTextField();
    public JTextField txtDate = new JTextField("2026-12-27");
    public JTextField txtBill = new JTextField("0.00");

    // CRUD Buttons
    public JButton btnAdd = createStyledButton("+ Add Table", ACCENT_GREEN);
    public JButton btnUpdate = createStyledButton("Update Table", ACCENT_BLUE);
    public JButton btnDelete = createStyledButton("Delete Table", ACCENT_RED);
    public JButton btnUndo = createStyledButton("Undo Delete", ACCENT_AMBER);
    public JButton btnClear = createStyledButton("Clear Form", new Color(127, 140, 141));

    // Zone Form
    public JTextField txtZoneName = new JTextField();
    public JTextField txtZoneDesc = new JTextField();
    public JButton btnAddZone = createStyledButton("Add Zone", ACCENT_GREEN);
    private final DefaultTableModel zoneTableModel = new DefaultTableModel(new String[]{"Zone Name", "Description"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    // Tables
    private final String[] columns = {"ID", "Table No", "Zone", "Seats", "Status", "Guest Name", "Date", "Est. Bill (NPR)"};
    public DefaultTableModel manageTableModel = new DefaultTableModel(columns, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    public JTable manageTable = new JTable(manageTableModel);

    public DefaultTableModel dashboardTableModel = new DefaultTableModel(columns, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    public JTable dashboardTable = new JTable(dashboardTableModel);

    public TableView() {
        setTitle("TableFlow — Restaurant Table Management System (Milestone 1)");
        setSize(1140, 700);
        setMinimumSize(new Dimension(980, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(MAIN_BG);
        contentPanel.add(buildHomeScreen(), "HOME");
        contentPanel.add(buildDashboardScreen(), "DASHBOARD");
        contentPanel.add(buildManageScreen(), "MANAGE");
        contentPanel.add(buildZoneScreen(), "ZONES");

        add(contentPanel, BorderLayout.CENTER);
        txtId.setEditable(false);
        txtId.setBackground(new Color(235, 238, 242));
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(225, getHeight()));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 16, 25, 16));

        JLabel logo = new JLabel("TableFlow");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("SansSerif", Font.BOLD, 24));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Dining & Floor Manager");
        sub.setForeground(new Color(175, 190, 200));
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(sub);
        sidebar.add(Box.createVerticalStrut(35));

        sidebar.add(createNavBtn("Home Overview", "HOME"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createNavBtn("Admin Dashboard", "DASHBOARD"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createNavBtn("Manage Tables (CRUD)", "MANAGE"));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createNavBtn("Dining Zones", "ZONES"));
        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("CS5003NI • Milestone 1");
        footer.setForeground(new Color(130, 145, 160));
        footer.setFont(new Font("SansSerif", Font.ITALIC, 11));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(footer);

        return sidebar;
    }

    private JButton createNavBtn(String text, String card) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setBackground(SIDEBAR_BTN);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 14, 10, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> cardLayout.show(contentPanel, card));
        return btn;
    }

    private JPanel buildHomeScreen() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(MAIN_BG);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));
        header.setOpaque(false);
        JLabel title = new JLabel("Welcome to TableFlow");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(SIDEBAR_BG);
        JLabel subtitle = new JLabel("Monitor dining zones, table availability, and guest reservations in real time.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(new Color(95, 108, 123));
        header.add(title);
        header.add(subtitle);

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 20, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(createKpiCard("TOTAL TABLES", lblHomeTotal, ACCENT_BLUE));
        kpiRow.add(createKpiCard("AVAILABLE NOW", lblHomeAvailable, ACCENT_GREEN));
        kpiRow.add(createKpiCard("OCCUPIED / RESERVED", lblHomeActive, ACCENT_AMBER));

        JPanel queueCard = new JPanel(new BorderLayout(10, 10));
        queueCard.setBackground(CARD_BG);
        queueCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 232)),
                new EmptyBorder(18, 18, 18, 18)
        ));
        JLabel qTitle = new JLabel("Recently Added Tables (Queue — FIFO)");
        qTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        qTitle.setForeground(SIDEBAR_BG);
        recentQueuePanel.setBackground(CARD_BG);
        queueCard.add(qTitle, BorderLayout.NORTH);
        queueCard.add(recentQueuePanel, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 25));
        center.setOpaque(false);
        center.add(kpiRow, BorderLayout.NORTH);
        center.add(queueCard, BorderLayout.CENTER);

        panel.add(header, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildDashboardScreen() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(MAIN_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("Admin Dashboard — Live Floor Analytics");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(SIDEBAR_BG);

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 20, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(createKpiCard("TOTAL SEAT CAPACITY", lblDashSeats, ACCENT_BLUE));
        kpiRow.add(createKpiCard("ACTIVE TABLES", lblDashActive, ACCENT_AMBER));
        kpiRow.add(createKpiCard("ESTIMATED REVENUE", lblDashRevenue, ACCENT_GREEN));

        styleTable(dashboardTable);
        JScrollPane scroll = new JScrollPane(dashboardTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Preloaded & Live Table Records"));

        JPanel top = new JPanel(new BorderLayout(0, 15));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(kpiRow, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildManageScreen() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(MAIN_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Manage Tables (Create / Read / Update / Delete)");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(SIDEBAR_BG);

        JPanel formCard = new JPanel(new BorderLayout(15, 12));
        formCard.setBackground(CARD_BG);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 232)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JPanel fields = new JPanel(new GridLayout(4, 4, 12, 10));
        fields.setOpaque(false);
        fields.add(new JLabel("Record ID (Auto):")); fields.add(txtId);
        fields.add(new JLabel("Table Number *:")); fields.add(txtTableNo);
        fields.add(new JLabel("Dining Zone *:")); fields.add(cmbZone);
        fields.add(new JLabel("Seat Capacity *:")); fields.add(txtCapacity);
        fields.add(new JLabel("Status *:")); fields.add(cmbStatus);
        fields.add(new JLabel("Guest Name:")); fields.add(txtGuestName);
        fields.add(new JLabel("Date (YYYY-MM-DD) *:")); fields.add(txtDate);
        fields.add(new JLabel("Est. Bill (NPR) *:")); fields.add(txtBill);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnUndo);
        buttons.add(btnClear);

        formCard.add(fields, BorderLayout.CENTER);
        formCard.add(buttons, BorderLayout.SOUTH);

        styleTable(manageTable);
        JScrollPane scroll = new JScrollPane(manageTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Click any row to populate the form for Update or Delete"));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(formCard, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildZoneScreen() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(MAIN_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("Manage Dining Zones (Duplicate Prevention Enabled)");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(SIDEBAR_BG);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        form.setBackground(CARD_BG);
        form.setBorder(BorderFactory.createLineBorder(new Color(220, 226, 232)));
        txtZoneName.setPreferredSize(new Dimension(180, 30));
        txtZoneDesc.setPreferredSize(new Dimension(260, 30));
        form.add(new JLabel("Zone Name:")); form.add(txtZoneName);
        form.add(new JLabel("Description:")); form.add(txtZoneDesc);
        form.add(btnAddZone);

        JTable zTable = new JTable(zoneTableModel);
        styleTable(zTable);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(zTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createKpiCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accent),
                new EmptyBorder(16, 18, 16, 18)
        ));
        JLabel title = new JLabel(label);
        title.setFont(new Font("SansSerif", Font.BOLD, 12));
        title.setForeground(new Color(110, 122, 136));
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        valueLabel.setForeground(SIDEBAR_BG);
        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private static JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setBackground(SIDEBAR_BG);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    // --- UI Refresh Methods ---
    public void refreshTables(List<TableRecord> tables) {
        manageTableModel.setRowCount(0);
        dashboardTableModel.setRowCount(0);
        for (TableRecord t : tables) {
            Object[] row = {
                t.getId(), t.getTableNumber(), t.getZone().getName(),
                t.getCapacity(), t.getStatus(), t.getGuestName(),
                t.getReservationDate().toString(), String.format("%.2f", t.getEstimatedBill())
            };
            manageTableModel.addRow(row);
            dashboardTableModel.addRow(row);
        }
    }

    public void refreshZones(List<DiningZone> zones) {
        cmbZone.removeAllItems();
        zoneTableModel.setRowCount(0);
        for (DiningZone z : zones) {
            cmbZone.addItem(z);
            zoneTableModel.addRow(new Object[]{z.getName(), z.getDescription()});
        }
    }

    public void refreshKpis(int total, int available, int active, int seats, double revenue) {
        lblHomeTotal.setText(String.valueOf(total));
        lblHomeAvailable.setText(String.valueOf(available));
        lblHomeActive.setText(String.valueOf(active));
        lblDashSeats.setText(seats + " Seats");
        lblDashActive.setText(String.valueOf(active));
        lblDashRevenue.setText(String.format("NPR %.2f", revenue));
    }

    public void refreshRecentQueue(Queue<TableRecord> recent) {
        recentQueuePanel.removeAll();
        for (TableRecord t : recent) {
            JPanel chip = new JPanel(new GridLayout(2, 1));
            chip.setBackground(new Color(235, 245, 251));
            chip.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT_BLUE),
                    new EmptyBorder(8, 12, 8, 12)
            ));
            JLabel name = new JLabel(t.getTableNumber() + " (" + t.getStatus() + ")");
            name.setFont(new Font("SansSerif", Font.BOLD, 13));
            JLabel meta = new JLabel(t.getZone().getName() + " • " + t.getCapacity() + " Seats");
            meta.setFont(new Font("SansSerif", Font.PLAIN, 11));
            chip.add(name);
            chip.add(meta);
            recentQueuePanel.add(chip);
        }
        recentQueuePanel.revalidate();
        recentQueuePanel.repaint();
    }

    public void clearForm() {
        txtId.setText("");
        txtTableNo.setText("");
        txtCapacity.setText("");
        txtGuestName.setText("");
        txtDate.setText("2026-12-27");
        txtBill.setText("0.00");
        if (cmbZone.getItemCount() > 0) cmbZone.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        manageTable.clearSelection();
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    public void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}