package ui;

import disk.CSCAN;
import disk.DiskDirection;
import disk.DiskScheduleResult;
import disk.DiskStep;
import disk.DiskScheduler;
import disk.SSTF;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

/**
 * UI View Panel for Disk Scheduling Algorithms.
 * Provides controls for configuring disk parameters, cylinder requests,
 * visual seek path graph representation, and step-by-step movement tables.
 *
 *
 *
 *
 * Student guide:
 * The bridge between disk input fields and the disk simulation.
 * How the code works: 
 * Parses and validates disk inputs, selects SSTF or C-SCAN, runs the simulation, and fills the graph,
 * step table, and metric labels.
 * File connections: 
 * MainFrame hosts this panel. Calls SSTF or CSCAN through DiskScheduler, reads DiskScheduleResult and
 * DiskStep, and passes the path to SeekPathGraphPanel.
 */
public class DiskSchedulingPanel extends JPanel {

    // Algorithm options
    public static final String[] ALGORITHMS = {
            "Shortest Seek Time First (SSTF)",
            "C-SCAN (Circular SCAN)"
    };

    public static final String[] DIRECTIONS = {
            "High (Ascending / Towards Larger Cylinders)",
            "Low (Descending / Towards Cylinder 0)"
    };

    private JComboBox<String> algorithmComboBox;
    private JComboBox<String> directionComboBox;
    private JLabel directionLabel;

    private JTextField txtDiskSize;
    private JTextField txtInitialHead;
    private JTextField txtRequestQueue;

    private SeekPathGraphPanel seekPathGraphPanel;
    private JTable sequenceTable;
    private DefaultTableModel sequenceTableModel;

    private JLabel lblTotalMovement;
    private JLabel lblAvgSeekDistance;

    public DiskSchedulingPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        initComponents();
        setupEvents();
        loadSampleData();
    }

    private void initComponents() {
        // TOP: Algorithm and Direction Configuration Bar
        JPanel topPanel = createConfigPanel();

        // CENTER: Left (Inputs) and Right (Visual graph + Table + Metrics)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.38);
        splitPane.setDividerSize(6);
        splitPane.setBackground(UITheme.BG_MAIN);
        splitPane.setBorder(null);

        JPanel leftPanel = createInputPanel();
        JPanel rightPanel = createOutputPanel();

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);

        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createConfigPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(UITheme.createCardBorder());

        JLabel algoLabel = new JLabel("Disk Algorithm:");
        algoLabel.setFont(UITheme.FONT_BOLD);
        algoLabel.setForeground(UITheme.TEXT_PRIMARY);

        algorithmComboBox = new JComboBox<>(ALGORITHMS);
        algorithmComboBox.setFont(UITheme.FONT_REGULAR);
        algorithmComboBox.setBackground(UITheme.BG_INPUT);
        algorithmComboBox.setPreferredSize(new Dimension(260, 30));

        directionLabel = new JLabel("Initial Direction:");
        directionLabel.setFont(UITheme.FONT_BOLD);
        directionLabel.setForeground(UITheme.TEXT_PRIMARY);

        directionComboBox = new JComboBox<>(DIRECTIONS);
        directionComboBox.setFont(UITheme.FONT_REGULAR);
        directionComboBox.setBackground(UITheme.BG_INPUT);
        directionComboBox.setPreferredSize(new Dimension(280, 30));

        panel.add(algoLabel);
        panel.add(algorithmComboBox);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(directionLabel);
        panel.add(directionComboBox);

        return panel;
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(UITheme.createCardBorder());

        // Header
        JLabel title = new JLabel("Disk Configuration & Request Queue");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.TEXT_PRIMARY);
        panel.add(title, BorderLayout.NORTH);

        // Form Fields
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UITheme.BG_CARD);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        // Disk Size
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        JLabel lblSize = new JLabel("Total Cylinders (N):");
        lblSize.setFont(UITheme.FONT_BOLD);
        lblSize.setForeground(UITheme.TEXT_PRIMARY);
        formPanel.add(lblSize, gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.65;
        txtDiskSize = new JTextField("200");
        txtDiskSize.setFont(UITheme.FONT_REGULAR);
        txtDiskSize.setPreferredSize(new Dimension(0, 30));
        formPanel.add(txtDiskSize, gbc);

        // Initial Head Position
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.35;
        JLabel lblHead = new JLabel("Initial Head Position:");
        lblHead.setFont(UITheme.FONT_BOLD);
        lblHead.setForeground(UITheme.TEXT_PRIMARY);
        formPanel.add(lblHead, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.65;
        txtInitialHead = new JTextField("53");
        txtInitialHead.setFont(UITheme.FONT_REGULAR);
        txtInitialHead.setPreferredSize(new Dimension(0, 30));
        formPanel.add(txtInitialHead, gbc);

        // Request Queue Text
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weightx = 1.0;
        JLabel lblQueue = new JLabel("Request Queue (comma or space separated cylinder list):");
        lblQueue.setFont(UITheme.FONT_BOLD);
        lblQueue.setForeground(UITheme.TEXT_PRIMARY);
        formPanel.add(lblQueue, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.weightx = 1.0;
        txtRequestQueue = new JTextField("98, 183, 37, 122, 14, 124, 65, 67");
        txtRequestQueue.setFont(UITheme.FONT_MONO);
        txtRequestQueue.setPreferredSize(new Dimension(0, 32));
        formPanel.add(txtRequestQueue, gbc);

        // Helper text
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JLabel lblHelp = new JLabel("Supports 20+ cylinder requests within range [0, N-1].");
        lblHelp.setFont(UITheme.FONT_SMALL);
        lblHelp.setForeground(UITheme.TEXT_MUTED);
        formPanel.add(lblHelp, gbc);

        // Filler
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.weighty = 1.0;
        formPanel.add(Box.createVerticalGlue(), gbc);

        panel.add(formPanel, BorderLayout.CENTER);

        // Action Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 8, 8));
        buttonPanel.setBackground(UITheme.BG_CARD);

        JButton btnLoadSample = UITheme.createSecondaryButton("Load Sample Data");
        JButton btnClear = UITheme.createSecondaryButton("Reset / Clear");

        buttonPanel.add(btnLoadSample);
        buttonPanel.add(btnClear);

        JButton btnRun = UITheme.createPrimaryButton("Run Disk Simulation");
        btnRun.setPreferredSize(new Dimension(0, 38));

        JPanel bottomContainer = new JPanel(new BorderLayout(0, 8));
        bottomContainer.setBackground(UITheme.BG_CARD);
        bottomContainer.add(buttonPanel, BorderLayout.CENTER);
        bottomContainer.add(btnRun, BorderLayout.SOUTH);

        panel.add(bottomContainer, BorderLayout.SOUTH);

        // Events
        btnLoadSample.addActionListener(e -> loadSampleData());
        btnClear.addActionListener(e -> resetInputs());
        btnRun.addActionListener(e -> handleRunSimulation());

        return panel;
    }

    private JPanel createOutputPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_MAIN);

        // 1. Seek Path Graph Container
        JPanel graphContainer = new JPanel(new BorderLayout(8, 8));
        graphContainer.setBackground(UITheme.BG_CARD);
        graphContainer.setBorder(UITheme.createCardBorder());

        JLabel graphTitle = new JLabel("Seek Path Graph (Cylinder Traversal)");
        graphTitle.setFont(UITheme.FONT_HEADER);
        graphTitle.setForeground(UITheme.TEXT_PRIMARY);

        seekPathGraphPanel = new SeekPathGraphPanel();

        graphContainer.add(graphTitle, BorderLayout.NORTH);
        graphContainer.add(seekPathGraphPanel, BorderLayout.CENTER);

        // 2. Seek Sequence Table Container
        JPanel tableContainer = new JPanel(new BorderLayout(8, 8));
        tableContainer.setBackground(UITheme.BG_CARD);
        tableContainer.setBorder(UITheme.createCardBorder());

        JLabel tableTitle = new JLabel("Seek Step-by-Step Traversal Order");
        tableTitle.setFont(UITheme.FONT_HEADER);
        tableTitle.setForeground(UITheme.TEXT_PRIMARY);

        String[] cols = {"Step #", "From Cylinder", "To Cylinder", "Head Movement (Cylinders)", "Action"};
        sequenceTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        sequenceTable = new JTable(sequenceTableModel);
        UITheme.styleTable(sequenceTable);

        JScrollPane tableScroll = new JScrollPane(sequenceTable);
        tableScroll.getViewport().setBackground(UITheme.BG_CARD);
        tableScroll.setBorder(new LineBorder(UITheme.BORDER_LIGHT, 1));
        tableScroll.setPreferredSize(new Dimension(500, 150));

        tableContainer.add(tableTitle, BorderLayout.NORTH);
        tableContainer.add(tableScroll, BorderLayout.CENTER);

        // 3. Performance Summary Cards
        JPanel metricsPanel = createMetricsPanel();

        JPanel centerPanel = new JPanel(new BorderLayout(12, 12));
        centerPanel.setBackground(UITheme.BG_MAIN);
        centerPanel.add(graphContainer, BorderLayout.CENTER);
        centerPanel.add(tableContainer, BorderLayout.SOUTH);

        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(metricsPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createMetricsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 0));
        panel.setBackground(UITheme.BG_MAIN);

        lblTotalMovement = new JLabel("-", SwingConstants.CENTER);
        lblAvgSeekDistance = new JLabel("-", SwingConstants.CENTER);

        panel.add(createMetricCard("Total Head Movement", lblTotalMovement, "cylinders"));
        panel.add(createMetricCard("Average Seek Distance", lblAvgSeekDistance, "cylinders / request"));

        return panel;
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, String unit) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_LIGHT, 1, true),
                new EmptyBorder(8, 8, 8, 8)
        ));

        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(UITheme.FONT_SMALL);
        titleLbl.setForeground(UITheme.TEXT_SECONDARY);

        valueLabel.setFont(UITheme.FONT_TITLE);
        valueLabel.setForeground(UITheme.TEXT_PRIMARY);

        JLabel unitLbl = new JLabel(unit, SwingConstants.CENTER);
        unitLbl.setFont(UITheme.FONT_SMALL);
        unitLbl.setForeground(UITheme.TEXT_MUTED);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(unitLbl, BorderLayout.SOUTH);

        return card;
    }

    private void setupEvents() {
        algorithmComboBox.addActionListener(e -> {
            updateDirectionVisibility();
            loadSampleData();
        });
        updateDirectionVisibility();
    }

    private void updateDirectionVisibility() {
        String selected = (String) algorithmComboBox.getSelectedItem();
        boolean needsDirection = selected != null && (
                selected.contains("SCAN") || selected.contains("LOOK")
        );

        directionLabel.setVisible(needsDirection);
        directionComboBox.setVisible(needsDirection);
    }

    public void loadSampleData() {
        txtDiskSize.setText("200");
        if (algorithmComboBox.getSelectedIndex() == 0) {
            // SSTF sample data.
            txtInitialHead.setText("50");
            txtRequestQueue.setText("82, 170, 43, 140, 24, 16, 190");
        } else {
            // C-SCAN sample data: start towards higher cylinders.
            txtInitialHead.setText("53");
            txtRequestQueue.setText("98, 183, 37, 122, 14, 124, 65, 67");
            directionComboBox.setSelectedIndex(0);
        }
    }

    public void resetInputs() {
        txtDiskSize.setText("200");
        txtInitialHead.setText("0");
        txtRequestQueue.setText("");
        sequenceTableModel.setRowCount(0);
        seekPathGraphPanel.clear();

        lblTotalMovement.setText("-");
        lblAvgSeekDistance.setText("-");
    }

    private void handleRunSimulation() {
        // Validate inputs
        int diskSize;
        int initialHead;
        List<Integer> requests = new ArrayList<>();

        try {
            diskSize = Integer.parseInt(txtDiskSize.getText().trim());
            if (diskSize <= 1) {
                JOptionPane.showMessageDialog(this,
                        "Disk size must be greater than 1.",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid disk size. Please enter a positive integer.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            initialHead = Integer.parseInt(txtInitialHead.getText().trim());
            if (initialHead < 0 || initialHead >= diskSize) {
                JOptionPane.showMessageDialog(this,
                        "Initial head position must be within [0, " + (diskSize - 1) + "].",
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid initial head position. Please enter a valid integer.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String rawQueue = txtRequestQueue.getText().trim();
        if (rawQueue.isEmpty() || rawQueue.replace(",", "").trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter cylinder requests in the queue.",
                    "Input Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] tokens = rawQueue.split("[,\\s]+");
        for (String tok : tokens) {
            if (tok.trim().isEmpty()) continue;
            try {
                int cyl = Integer.parseInt(tok.trim());
                if (cyl < 0 || cyl >= diskSize) {
                    JOptionPane.showMessageDialog(this,
                            "Cylinder request '" + cyl + "' is out of range [0, " + (diskSize - 1) + "].",
                            "Validation Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                requests.add(cyl);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Invalid cylinder value: '" + tok + "'. Must be integers.",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        // The backend stores movement in an int; reject inputs that could overflow it.
        if ((long) (diskSize - 1) * (requests.size() + 2L) > Integer.MAX_VALUE) {
            JOptionPane.showMessageDialog(this, "The potential head movement exceeds the supported integer range.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        DiskDirection direction = directionComboBox.getSelectedIndex() == 0 ? DiskDirection.HIGH : DiskDirection.LOW;
        // The common interface lets either algorithm feed the same graph and table.
        DiskScheduler scheduler = algorithmComboBox.getSelectedIndex() == 1 ? new CSCAN() : new SSTF();
        DiskScheduleResult result = scheduler.schedule(initialHead, requests, diskSize, direction);
        // One result feeds three views: the path graph, movement rows, and summary labels.
        seekPathGraphPanel.setSeekSequence(result.getDiskSize(), result.getSeekSequence());
        sequenceTableModel.setRowCount(0);
        for (DiskStep step : result.getSteps()) {
            sequenceTableModel.addRow(new Object[]{step.getStepNumber(), step.getFromCylinder(),
                    step.getToCylinder(), step.getSeekDistance(), step.getDescription()});
        }
        lblTotalMovement.setText(String.valueOf(result.getTotalHeadMovement()));
        lblAvgSeekDistance.setText(String.format("%.2f", result.getAverageSeekDistance()));
    }
}
