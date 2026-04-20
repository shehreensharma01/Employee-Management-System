package ui;

import dao.EmployeeDAO;
import dao.LeaveDAO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class DashboardFrame extends JFrame {
    private String adminUsername;
    private int adminId;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JButton activeButton = null;

    static final Color PRIMARY = new Color(41, 128, 185);
    static final Color PRIMARY_DARK = new Color(31, 97, 141);
    static final Color SIDEBAR_BG = new Color(44, 62, 80);
    static final Color SIDEBAR_HOVER = new Color(52, 73, 94);
    static final Color SIDEBAR_ACTIVE = new Color(41, 128, 185);
    static final Color BG_COLOR = new Color(236, 240, 241);
    static final Color CARD_BG = Color.WHITE;
    static final Color TEXT_PRIMARY = new Color(44, 62, 80);
    static final Color TEXT_SECONDARY = new Color(127, 140, 141);
    static final Color SUCCESS = new Color(39, 174, 96);
    static final Color WARNING = new Color(243, 156, 18);
    static final Color DANGER = new Color(231, 76, 60);
    static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 20);
    static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 12);
    static final Font TABLE_HEADER_FONT = new Font("Segoe UI", Font.BOLD, 12);
    static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 12);

    public DashboardFrame(String adminUsername, int adminId) {
        this.adminUsername = adminUsername;
        this.adminId = adminId;

        setTitle("Employee Management System - Dashboard");
        setSize(1200, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 650));

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Top bar
        JPanel topBar = createTopBar();
        mainPanel.add(topBar, BorderLayout.NORTH);

        // Sidebar
        JPanel sidebar = createSidebar();
        mainPanel.add(sidebar, BorderLayout.WEST);

        // Content area with CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_COLOR);

        contentPanel.add(createHomePanel(), "HOME");
        contentPanel.add(new EmployeePanel(this), "EMPLOYEES");
        contentPanel.add(new LeavePanel(this), "LEAVES");
        contentPanel.add(new SalaryPanel(this), "SALARY");

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    public int getAdminId() { return adminId; }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(PRIMARY);
        topBar.setPreferredSize(new Dimension(0, 55));
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JLabel logo = new JLabel("  EMS - HR Dashboard");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(Color.WHITE);
        topBar.add(logo, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        rightPanel.setOpaque(false);

        JLabel adminLabel = new JLabel("Welcome, " + adminUsername + "  |");
        adminLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        adminLabel.setForeground(Color.WHITE);
        rightPanel.add(adminLabel);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBackground(DANGER);
        logoutBtn.setOpaque(true);
        logoutBtn.setContentAreaFilled(true);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to logout?", "Confirm Logout",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
        rightPanel.add(logoutBtn);
        topBar.add(rightPanel, BorderLayout.EAST);

        return topBar;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        JButton homeBtn = createSidebarButton("  Dashboard", "HOME");
        JButton empBtn = createSidebarButton("  Employees", "EMPLOYEES");
        JButton leaveBtn = createSidebarButton("  Leave Mgmt", "LEAVES");
        JButton salaryBtn = createSidebarButton("  Salary Mgmt", "SALARY");

        sidebar.add(homeBtn);
        sidebar.add(empBtn);
        sidebar.add(leaveBtn);
        sidebar.add(salaryBtn);
        sidebar.add(Box.createVerticalGlue());

        // Set home as active on start
        homeBtn.setBackground(SIDEBAR_ACTIVE);
        activeButton = homeBtn;

        return sidebar;
    }

    private JButton createSidebarButton(String text, String cardName) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(SIDEBAR_BG);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(210, 45));
        button.setPreferredSize(new Dimension(210, 45));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (button != activeButton) button.setBackground(SIDEBAR_HOVER);
            }
            public void mouseExited(MouseEvent e) {
                if (button != activeButton) button.setBackground(SIDEBAR_BG);
            }
        });

        button.addActionListener(e -> {
            if (activeButton != null) activeButton.setBackground(SIDEBAR_BG);
            button.setBackground(SIDEBAR_ACTIVE);
            activeButton = button;
            cardLayout.show(contentPanel, cardName);
        });

        return button;
    }

    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(HEADER_FONT);
        title.setForeground(TEXT_PRIMARY);
        panel.add(title, BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(25, 0, 25, 0));

        EmployeeDAO empDAO = new EmployeeDAO();
        LeaveDAO leaveDAO = new LeaveDAO();

        int empCount = empDAO.getEmployeeCount();
        int pendingLeaves = leaveDAO.getPendingLeaveCount();

        cardsPanel.add(createStatCard("Total Employees", String.valueOf(empCount), PRIMARY));
        cardsPanel.add(createStatCard("Pending Leaves", String.valueOf(pendingLeaves), WARNING));
        cardsPanel.add(createStatCard("Departments", "5", SUCCESS));
        cardsPanel.add(createStatCard("System Status", "Active", new Color(142, 68, 173)));

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.add(cardsPanel, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(CARD_BG);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)));

        JLabel infoTitle = new JLabel("Quick Guide");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        infoTitle.setForeground(TEXT_PRIMARY);
        infoPanel.add(infoTitle, BorderLayout.NORTH);

        JTextArea infoText = new JTextArea();
        infoText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        infoText.setForeground(TEXT_SECONDARY);
        infoText.setEditable(false);
        infoText.setLineWrap(true);
        infoText.setWrapStyleWord(true);
        infoText.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        infoText.setText(
            "Welcome to the Employee Management System!\n\n" +
            "  \u2022  Employees: Add, view, update, and remove employee records\n" +
            "  \u2022  Leave Management: Apply for leaves, approve or reject requests, track balances\n" +
            "  \u2022  Salary Management: Process payroll, view salary breakdowns, manage payments\n\n" +
            "Use the sidebar to navigate between different modules."
        );
        infoPanel.add(infoText, BorderLayout.CENTER);
        centerWrapper.add(infoPanel, BorderLayout.CENTER);

        panel.add(centerWrapper, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatCard(String label, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JPanel colorStrip = new JPanel();
        colorStrip.setBackground(color);
        colorStrip.setPreferredSize(new Dimension(0, 5));
        card.add(colorStrip, BorderLayout.NORTH);

        JPanel inner = new JPanel();
        inner.setBackground(CARD_BG);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(color);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(valueLabel);

        inner.add(Box.createVerticalStrut(5));

        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        labelComp.setForeground(TEXT_SECONDARY);
        labelComp.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(labelComp);

        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    static JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(BUTTON_FONT);
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 35));

        Color hoverColor = bgColor.darker();
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hoverColor); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bgColor); }
        });
        return btn;
    }
}
