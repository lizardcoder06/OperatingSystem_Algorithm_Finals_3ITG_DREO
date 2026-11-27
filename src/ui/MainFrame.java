package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Main application window for the CPU and Disk Scheduling Simulator.
 * Provides top-level navigation, algorithm module switching, and utility dialogs.
 *
 *
 *
 *
 * Student guide:
 * The starting point and main window of the simulator.
 * How the code works: 
 * main() sets the Swing appearance and uses invokeLater() to create the window on Swing's event
 * thread. initComponents() builds the screen. CardLayout acts like a stack of pages: showCPUView() and
 * showDiskView() choose the visible page.
 * File connections: 
 * Creates CPUSchedulingPanel and DiskSchedulingPanel, opens AboutDialog, and uses UITheme for shared
 * styles. It delegates calculations to the panels rather than calculating schedules itself.
 */
public class MainFrame extends JFrame {

    private static final String CARD_CPU = "CPU_SCHEDULING";
    private static final String CARD_DISK = "DISK_SCHEDULING";

    private CardLayout cardLayout;
    private JPanel mainContentPanel;

    private UITheme.FlatButton btnCpuNav;
    private UITheme.FlatButton btnDiskNav;

    private CPUSchedulingPanel cpuPanel;
    private DiskSchedulingPanel diskPanel;

    public MainFrame() {
        super("ICS26012 Operating Systems - CPU & Disk Scheduling Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 780);
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG_MAIN);

        // 1. TOP HEADER & NAVIGATION BAR
        JPanel topBar = createTopNavigationBar();
        add(topBar, BorderLayout.NORTH);

        // 2. MAIN CENTER CONTENT (CardLayout between CPU & Disk)
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(UITheme.BG_MAIN);

        cpuPanel = new CPUSchedulingPanel();
        diskPanel = new DiskSchedulingPanel();

        mainContentPanel.add(cpuPanel, CARD_CPU);
        mainContentPanel.add(diskPanel, CARD_DISK);

        add(mainContentPanel, BorderLayout.CENTER);

        // Set initial view
        showCPUView();
    }

    private JPanel createTopNavigationBar() {
        JPanel navBar = new JPanel(new BorderLayout(16, 0));
        navBar.setBackground(UITheme.BG_CARD);
        navBar.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_LIGHT, 1),
                new EmptyBorder(10, 20, 10, 20)
        ));

        // Left Branding
        JPanel brandPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        brandPanel.setBackground(UITheme.BG_CARD);

        JLabel titleLabel = new JLabel("CPU & Disk Scheduling Simulator");
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);

        JLabel groupLabel = new JLabel("ICS26012 Operating Systems | Section 3ITG | Group DREO");
        groupLabel.setFont(UITheme.FONT_SMALL);
        groupLabel.setForeground(UITheme.TEXT_SECONDARY);

        brandPanel.add(titleLabel);
        brandPanel.add(groupLabel);

        // Center View Switcher Buttons
        JPanel switchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        switchPanel.setBackground(UITheme.BG_CARD);

        btnCpuNav = UITheme.createNavButton("CPU Scheduling");
        btnDiskNav = UITheme.createNavButton("Disk Scheduling");

        btnCpuNav.addActionListener(e -> showCPUView());
        btnDiskNav.addActionListener(e -> showDiskView());

        switchPanel.add(btnCpuNav);
        switchPanel.add(btnDiskNav);

        // Right Utility Actions
        JPanel utilsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        utilsPanel.setBackground(UITheme.BG_CARD);

        JButton btnAbout = UITheme.createSecondaryButton("About");
        JButton btnExit = UITheme.createSecondaryButton("Exit");

        btnAbout.addActionListener(e -> showAboutDialog());
        btnExit.addActionListener(e -> System.exit(0));

        utilsPanel.add(btnAbout);
        utilsPanel.add(btnExit);

        navBar.add(brandPanel, BorderLayout.WEST);
        navBar.add(switchPanel, BorderLayout.CENTER);
        navBar.add(utilsPanel, BorderLayout.EAST);

        return navBar;
    }

    private void showCPUView() {
        cardLayout.show(mainContentPanel, CARD_CPU);
        highlightNavButton(btnCpuNav, true);
        highlightNavButton(btnDiskNav, false);
    }

    private void showDiskView() {
        cardLayout.show(mainContentPanel, CARD_DISK);
        highlightNavButton(btnCpuNav, false);
        highlightNavButton(btnDiskNav, true);
    }

    private void highlightNavButton(UITheme.FlatButton btn, boolean active) {
        btn.setNavSelected(active);
    }

    private void showAboutDialog() {
        AboutDialog dialog = new AboutDialog(this);
        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        // Set System Look and Feel with Dark Blue button highlights
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("Button.select", UITheme.DARK_BLUE_PRESSED);
            UIManager.put("Button.focus", UITheme.DARK_BLUE_PRIMARY);
            UIManager.put("Button.highlight", UITheme.DARK_BLUE_HOVER);
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            // Swing creates and updates windows on its event dispatch thread.
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
