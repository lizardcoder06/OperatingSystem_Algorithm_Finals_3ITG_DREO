package ui;

import cpu.CPUGanttBlock;
import cpu.CPUScheduleResult;
import cpu.CPUScheduler;
import cpu.Process;
import cpu.RoundRobin;
import cpu.SJFNonPreemptive;
import java.util.HashSet;
import java.util.Set;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

/**
 * UI View Panel for CPU Scheduling Algorithms.
 * Provides controls for configuring processes, algorithm selection,
 * visual Gantt chart representation, and performance metric tables.
 *
 *
 *
 * Student guide:
 * The bridge between the CPU input screen and the CPU algorithms.
 * How the code works: 
 * Builds controls, commits edits, validates unique PIDs and numeric values, constructs Process inputs,
 * runs SJF or Round Robin, and displays chart blocks, result rows, and summary metrics.
 * File connections: 
 * MainFrame hosts this panel. Calls SJFNonPreemptive or RoundRobin through CPUScheduler; reads
 * CPUScheduleResult and converts CPUGanttBlock intervals for GanttChartPanel.
 */
public class CPUSchedulingPanel extends JPanel {

    // Algorithm options
    public static final String[] ALGORITHMS = {
            "Shortest Job First (SJF Non-preemptive)",
            "Round Robin (RR)"
    };

    private JComboBox<String> algorithmComboBox;
    private JSpinner quantumSpinner;
    private JLabel quantumLabel;

    private JTable processTable;
    private DefaultTableModel processTableModel;

    private GanttChartPanel ganttChartPanel;
    private JTable resultsTable;
    private DefaultTableModel resultsTableModel;

    private JLabel lblAvgTurnaround;
    private JLabel lblAvgWaiting;
    private JLabel lblAvgResponse;
    private JLabel lblCpuUtilization;
    private JLabel lblThroughput;

    public CPUSchedulingPanel() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        initComponents();
        setupEvents();
        loadSampleData();
    }

    private void initComponents() {
        // TOP: Configuration Bar
        JPanel topPanel = createConfigPanel();

        // CENTER: Split into Input / Setup (Left) and Results / Visualizations (Right)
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

        JLabel algoLabel = new JLabel("CPU Algorithm:");
        algoLabel.setFont(UITheme.FONT_BOLD);
        algoLabel.setForeground(UITheme.TEXT_PRIMARY);

        algorithmComboBox = new JComboBox<>(ALGORITHMS);
        algorithmComboBox.setFont(UITheme.FONT_REGULAR);
        algorithmComboBox.setBackground(UITheme.BG_INPUT);
        algorithmComboBox.setPreferredSize(new Dimension(280, 30));

        quantumLabel = new JLabel("Time Quantum:");
        quantumLabel.setFont(UITheme.FONT_BOLD);
        quantumLabel.setForeground(UITheme.TEXT_PRIMARY);

        quantumSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 100, 1));
        quantumSpinner.setFont(UITheme.FONT_REGULAR);
        quantumSpinner.setPreferredSize(new Dimension(65, 30));

        panel.add(algoLabel);
        panel.add(algorithmComboBox);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(quantumLabel);
        panel.add(quantumSpinner);

        return panel;
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(UITheme.createCardBorder());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.BG_CARD);
        JLabel title = new JLabel("Process Queue Table");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.TEXT_PRIMARY);
        headerPanel.add(title, BorderLayout.WEST);

        // Process Table
        String[] columns = {"PID", "Arrival Time", "Burst Time", "Priority"};
        processTableModel = new DefaultTableModel(columns, 0);
        processTable = new JTable(processTableModel);
        UITheme.styleTable(processTable);

        JScrollPane scrollPane = new JScrollPane(processTable);
        scrollPane.getViewport().setBackground(UITheme.BG_CARD);
        scrollPane.setBorder(new LineBorder(UITheme.BORDER_LIGHT, 1));

        // Action Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonPanel.setBackground(UITheme.BG_CARD);
        buttonPanel.setBorder(new EmptyBorder(8, 0, 0, 0));

        JButton btnAdd = UITheme.createSecondaryButton("+ Add Process");
        JButton btnRemove = UITheme.createSecondaryButton("- Remove Selected");
        JButton btnLoadSample = UITheme.createSecondaryButton("Load Sample Data");
        JButton btnClear = UITheme.createSecondaryButton("Reset / Clear");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnRemove);
        buttonPanel.add(btnLoadSample);
        buttonPanel.add(btnClear);

        // Run Button
        JButton btnRun = UITheme.createPrimaryButton("Run CPU Simulation");
        btnRun.setPreferredSize(new Dimension(0, 38));

        JPanel bottomContainer = new JPanel(new BorderLayout(0, 8));
        bottomContainer.setBackground(UITheme.BG_CARD);
        bottomContainer.add(buttonPanel, BorderLayout.CENTER);
        bottomContainer.add(btnRun, BorderLayout.SOUTH);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(bottomContainer, BorderLayout.SOUTH);

        // Actions
        btnAdd.addActionListener(e -> addProcessRow());
        btnRemove.addActionListener(e -> removeSelectedProcessRow());
        btnLoadSample.addActionListener(e -> loadSampleData());
        btnClear.addActionListener(e -> resetInputs());
        btnRun.addActionListener(e -> handleRunSimulation());

        return panel;
    }

    private JPanel createOutputPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_MAIN);

        // 1. Gantt Chart Container
        JPanel ganttContainer = new JPanel(new BorderLayout(8, 8));
        ganttContainer.setBackground(UITheme.BG_CARD);
        ganttContainer.setBorder(UITheme.createCardBorder());

        JLabel ganttTitle = new JLabel("Gantt Chart (Visual Execution Timeline)");
        ganttTitle.setFont(UITheme.FONT_HEADER);
        ganttTitle.setForeground(UITheme.TEXT_PRIMARY);

        ganttChartPanel = new GanttChartPanel();

        ganttContainer.add(ganttTitle, BorderLayout.NORTH);
        ganttContainer.add(ganttChartPanel, BorderLayout.CENTER);

        // 2. Results Table Container
        JPanel resultsContainer = new JPanel(new BorderLayout(8, 8));
        resultsContainer.setBackground(UITheme.BG_CARD);
        resultsContainer.setBorder(UITheme.createCardBorder());

        JLabel resultsTitle = new JLabel("Execution Metrics & Time Table");
        resultsTitle.setFont(UITheme.FONT_HEADER);
        resultsTitle.setForeground(UITheme.TEXT_PRIMARY);

        String[] resCols = {"PID", "Arrival", "Burst", "Priority", "Completion", "Turnaround", "Waiting", "Response"};
        resultsTableModel = new DefaultTableModel(resCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultsTable = new JTable(resultsTableModel);
        UITheme.styleTable(resultsTable);

        JScrollPane resScrollPane = new JScrollPane(resultsTable);
        resScrollPane.getViewport().setBackground(UITheme.BG_CARD);
        resScrollPane.setBorder(new LineBorder(UITheme.BORDER_LIGHT, 1));
        resScrollPane.setPreferredSize(new Dimension(500, 160));

        resultsContainer.add(resultsTitle, BorderLayout.NORTH);
        resultsContainer.add(resScrollPane, BorderLayout.CENTER);

        // 3. Performance Summary Cards
        JPanel metricsPanel = createMetricsPanel();

        // Layout Right Panel
        JPanel centerPanel = new JPanel(new BorderLayout(12, 12));
        centerPanel.setBackground(UITheme.BG_MAIN);
        centerPanel.add(ganttContainer, BorderLayout.NORTH);
        centerPanel.add(resultsContainer, BorderLayout.CENTER);

        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(metricsPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createMetricsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 5, 10, 0));
        panel.setBackground(UITheme.BG_MAIN);

        lblAvgTurnaround = new JLabel("-", SwingConstants.CENTER);
        lblAvgWaiting = new JLabel("-", SwingConstants.CENTER);
        lblAvgResponse = new JLabel("-", SwingConstants.CENTER);
        lblCpuUtilization = new JLabel("-", SwingConstants.CENTER);
        lblThroughput = new JLabel("-", SwingConstants.CENTER);

        panel.add(createMetricCard("Avg Turnaround", lblAvgTurnaround, "time units"));
        panel.add(createMetricCard("Avg Waiting", lblAvgWaiting, "time units"));
        panel.add(createMetricCard("Avg Response", lblAvgResponse, "time units"));
        panel.add(createMetricCard("CPU Utilization", lblCpuUtilization, "%"));
        panel.add(createMetricCard("Throughput", lblThroughput, "proc / unit"));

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
            updateAlgorithmFields();
            loadSampleData();
        });
        updateAlgorithmFields();
    }

    private void updateAlgorithmFields() {
        String selected = (String) algorithmComboBox.getSelectedItem();
        boolean isRR = selected != null && selected.contains("Round Robin");
        boolean isPriority = selected != null && selected.contains("Priority");

        quantumLabel.setVisible(isRR);
        quantumSpinner.setVisible(isRR);
    }

    private void addProcessRow() {
        int nextId = processTableModel.getRowCount() + 1;
        processTableModel.addRow(new Object[]{"P" + nextId, 0, 1, 1});
    }

    private void removeSelectedProcessRow() {
        int selected = processTable.getSelectedRow();
        if (selected != -1) {
            processTableModel.removeRow(selected);
        } else if (processTableModel.getRowCount() > 0) {
            processTableModel.removeRow(processTableModel.getRowCount() - 1);
        }
    }

    public void loadSampleData() {
        if (processTable.isEditing()) {
            processTable.getCellEditor().cancelCellEditing();
        }
        processTableModel.setRowCount(0);

        // Each row: PID, Arrival Time, Burst Time, Priority.
        if (algorithmComboBox.getSelectedIndex() == 0) {
            // SJF sample data.
            processTableModel.addRow(new Object[]{"P1", 0, 7, 0});
            processTableModel.addRow(new Object[]{"P2", 1, 4, 0});
            processTableModel.addRow(new Object[]{"P3", 2, 8, 0});
        } else {
            // Round Robin sample data.
            processTableModel.addRow(new Object[]{"P0", 0, 5, 0});
            processTableModel.addRow(new Object[]{"P1", 1, 3, 0});
            processTableModel.addRow(new Object[]{"P2", 2, 1, 0});
            processTableModel.addRow(new Object[]{"P3", 3, 2, 0});
            processTableModel.addRow(new Object[]{"P4", 4, 3, 0});
            quantumSpinner.setValue(2);
        }
    }

    public void resetInputs() {
        processTableModel.setRowCount(0);
        resultsTableModel.setRowCount(0);
        ganttChartPanel.clear();

        lblAvgTurnaround.setText("-");
        lblAvgWaiting.setText("-");
        lblAvgResponse.setText("-");
        lblCpuUtilization.setText("-");
        lblThroughput.setText("-");
    }

    private void handleRunSimulation() {
        // Commit the cell currently being edited before reading the input table.
        if (processTable.isEditing() && !processTable.getCellEditor().stopCellEditing()) return;
        List<Process> processes = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        long totalBurst = 0;
        int latestArrival = 0;
        // Input validation
        if (processTableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Please add at least one process to the queue.",
                    "Input Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validate table entries
        for (int i = 0; i < processTableModel.getRowCount(); i++) {
            try {
                Object atObj = processTableModel.getValueAt(i, 1);
                Object btObj = processTableModel.getValueAt(i, 2);
                Object prioObj = processTableModel.getValueAt(i, 3);

                int at = Integer.parseInt(atObj.toString().trim());
                int bt = Integer.parseInt(btObj.toString().trim());
                int prio = Integer.parseInt(prioObj.toString().trim());
                String pid = String.valueOf(processTableModel.getValueAt(i, 0)).trim();
                if (!pid.matches("P[0-9]+") || Integer.parseInt(pid.substring(1)) < 1 || !ids.add(pid)) {
                    throw new IllegalArgumentException("Use unique positive PIDs such as P1.");
                }

                if (at < 0 || bt <= 0 || prio < 0) {
                    JOptionPane.showMessageDialog(this,
                            "Process at row " + (i + 1) + " has invalid values.\nArrival time >= 0, Burst time > 0, Priority >= 0.",
                            "Validation Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }
                processes.add(new Process(pid, at, bt, prio));
                totalBurst += bt;
                latestArrival = Math.max(latestArrival, at);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Invalid input at row " + (i + 1) + ". Use valid integers and a unique PID such as P1.",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        try {
            if (totalBurst + latestArrival > Integer.MAX_VALUE) {
                throw new IllegalArgumentException("Simulation time is too large.");
            }
            // Both algorithms share this interface, so the display code is identical.
            CPUScheduler scheduler = new SJFNonPreemptive();
            if (algorithmComboBox.getSelectedIndex() == 1) {
                quantumSpinner.commitEdit();
                int quantum = ((Number) quantumSpinner.getValue()).intValue();
                if (quantum < 1 || quantum > 100) {
                    throw new IllegalArgumentException("Quantum must be from 1 to 100.");
                }
                scheduler = new RoundRobin(quantum);
            }
            CPUScheduleResult result = scheduler.schedule(processes);
            // Convert the algorithm's timeline to the chart's drawing model.
            List<GanttChartPanel.GanttBlock> blocks = new ArrayList<>();
            for (CPUGanttBlock block : result.getTimeline()) {
                blocks.add(new GanttChartPanel.GanttBlock(block.getProcessId(), block.getStartTime(),
                        block.getEndTime(), block.isIdle()));
            }
            ganttChartPanel.setTimeline(blocks);
            resultsTableModel.setRowCount(0);
            for (Process p : result.getCompletedProcesses()) {
                resultsTableModel.addRow(new Object[]{p.getPid(), p.getArrivalTime(), p.getBurstTime(),
                        p.getPriority(), p.getCompletionTime(), p.getTurnaroundTime(), p.getWaitingTime(), p.getResponseTime()});
            }
            lblAvgTurnaround.setText(String.format("%.2f", result.getAverageTurnaroundTime()));
            lblAvgWaiting.setText(String.format("%.2f", result.getAverageWaitingTime()));
            lblAvgResponse.setText(String.format("%.2f", result.getAverageResponseTime()));
            lblCpuUtilization.setText(String.format("%.2f", result.getCpuUtilization()));
            lblThroughput.setText(String.format("%.2f", result.getThroughput()));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Simulation Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
