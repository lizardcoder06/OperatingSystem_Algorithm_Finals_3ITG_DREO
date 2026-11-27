package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * About Dialog displaying project background, course information,
 * group metadata, and team member roles.
 *
 *
 *
 * Student guide:
 * Displays course, project, and team information in a popup window.
 * How the code works: 
 * The constructor creates a modal dialog, meaning the parent window waits until it closes.
 * initComponents() builds the content; addInfoRow() and addMemberItem() avoid repeating layout code.
 * The Close button calls dispose() to close this dialog.
 * File connections: 
 * MainFrame opens it and passes itself as the parent. UITheme supplies its styles. It has no
 * scheduling responsibilities; some member labels are still placeholders.
 */
public class AboutDialog extends JDialog {

    public AboutDialog(Frame parent) {
        super(parent, "About - CPU & Disk Scheduling Simulator", true);
        setSize(520, 420);
        setLocationRelativeTo(parent);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG_MAIN);

        initComponents();
    }

    private void initComponents() {
        JPanel contentPanel = new JPanel(new BorderLayout(16, 16));
        contentPanel.setBackground(UITheme.BG_MAIN);
        contentPanel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Header Panel
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        headerPanel.setBackground(UITheme.BG_MAIN);

        JLabel titleLabel = new JLabel("CPU & Disk Scheduling Simulator", SwingConstants.CENTER);
        titleLabel.setFont(UITheme.FONT_TITLE);
        titleLabel.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subLabel = new JLabel("ICS26012 Operating Systems - Alternative Assessment", SwingConstants.CENTER);
        subLabel.setFont(UITheme.FONT_SUBHEADER);
        subLabel.setForeground(UITheme.TEXT_SECONDARY);

        headerPanel.add(titleLabel);
        headerPanel.add(subLabel);

        // Body Info Card
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(UITheme.BG_CARD);
        cardPanel.setBorder(UITheme.createCardBorder());

        addInfoRow(cardPanel, "Course / Section:", "ICS26012 - 3ITG");
        addInfoRow(cardPanel, "Term:", "1st Semester, AY 2026 - 2027");
        addInfoRow(cardPanel, "Facilitator:", "Asst. Prof. Bernard G. Sanidad, DIT, DBA");
        addInfoRow(cardPanel, "Group Name:", "DREO (3ITG)");

        cardPanel.add(Box.createVerticalStrut(12));
        JLabel memberHeader = new JLabel("Project Team Members & Roles:");
        memberHeader.setFont(UITheme.FONT_BOLD);
        memberHeader.setForeground(UITheme.TEXT_PRIMARY);
        memberHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardPanel.add(memberHeader);
        cardPanel.add(Box.createVerticalStrut(6));

        addMemberItem(cardPanel, "- Austin Dreo", "Team Leader / Integration");
        addMemberItem(cardPanel, "- Group Member 2", "Documentation Lead");
        addMemberItem(cardPanel, "- Group Member 3", "Video Lead");
        addMemberItem(cardPanel, "- Group Member 4", "Testing Lead");

        // Bottom Close Button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomPanel.setBackground(UITheme.BG_MAIN);

        JButton btnClose = UITheme.createPrimaryButton("Close");
        btnClose.addActionListener(e -> dispose());
        bottomPanel.add(btnClose);

        contentPanel.add(headerPanel, BorderLayout.NORTH);
        contentPanel.add(cardPanel, BorderLayout.CENTER);
        contentPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(contentPanel);
    }

    private void addInfoRow(JPanel container, String labelText, String valueText) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(UITheme.BG_CARD);
        row.setMaximumSize(new Dimension(500, 22));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(UITheme.FONT_BOLD);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        lbl.setPreferredSize(new Dimension(130, 20));

        JLabel val = new JLabel(valueText);
        val.setFont(UITheme.FONT_REGULAR);
        val.setForeground(UITheme.TEXT_SECONDARY);

        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.CENTER);
        container.add(row);
        container.add(Box.createVerticalStrut(4));
    }

    private void addMemberItem(JPanel container, String name, String role) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(UITheme.BG_CARD);
        row.setMaximumSize(new Dimension(500, 20));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblName = new JLabel(name);
        lblName.setFont(UITheme.FONT_REGULAR);
        lblName.setForeground(UITheme.TEXT_PRIMARY);
        lblName.setPreferredSize(new Dimension(160, 18));

        JLabel lblRole = new JLabel("(" + role + ")");
        lblRole.setFont(UITheme.FONT_SMALL);
        lblRole.setForeground(UITheme.TEXT_MUTED);

        row.add(lblName, BorderLayout.WEST);
        row.add(lblRole, BorderLayout.CENTER);
        container.add(row);
        container.add(Box.createVerticalStrut(2));
    }
}
