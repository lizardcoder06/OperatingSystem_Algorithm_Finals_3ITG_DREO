package ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/**
 * Visual timeline component representing the CPU Gantt Chart.
 * Displays discrete time intervals for executed processes and idle states.
 *
 *
 *
 * Student guide:
 * Draws the CPU execution timeline as bars whose widths represent time.
 * How the code works: 
 * The nested GanttBlock class holds only drawing data. setTimeline() replaces the bars and requests a
 * redraw. clear() removes them. Swing calls paintComponent() to scale start/end times to pixel
 * positions, draw process bars and idle hatching, and label times.
 * File connections: 
 * CPUSchedulingPanel converts algorithm CPUGanttBlock objects into this panel's GanttBlock objects.
 * Uses UITheme colors and fonts. This class displays an existing schedule; it does not decide which
 * process runs.
 */
public class GanttChartPanel extends JPanel {

    public static class GanttBlock {
        private final String processId;
        private final int startTime;
        private final int endTime;
        private final boolean isIdle;

        public GanttBlock(String processId, int startTime, int endTime, boolean isIdle) {
            this.processId = processId;
            this.startTime = startTime;
            this.endTime = endTime;
            this.isIdle = isIdle;
        }

        public String getProcessId() {
            return processId;
        }

        public int getStartTime() {
            return startTime;
        }

        public int getEndTime() {
            return endTime;
        }

        public boolean isIdle() {
            return isIdle;
        }

        public int getDuration() {
            return endTime - startTime;
        }
    }

    private final List<GanttBlock> blocks = new ArrayList<>();

    public GanttChartPanel() {
        setBackground(UITheme.BG_CARD);
        setPreferredSize(new Dimension(650, 120));
        setMinimumSize(new Dimension(400, 100));
    }

    public void setTimeline(List<GanttBlock> newBlocks) {
        this.blocks.clear();
        if (newBlocks != null) {
            this.blocks.addAll(newBlocks);
        }
        revalidate();
        repaint();
    }

    public void clear() {
        this.blocks.clear();
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        if (blocks.isEmpty()) {
            g2.setColor(UITheme.TEXT_MUTED);
            g2.setFont(UITheme.FONT_REGULAR);
            String msg = "Gantt chart timeline will appear here after running simulation";
            FontMetrics fm = g2.getFontMetrics();
            int msgX = (width - fm.stringWidth(msg)) / 2;
            int msgY = (height / 2) + 4;
            g2.drawString(msg, msgX, msgY);
            g2.dispose();
            return;
        }

        int totalTime = blocks.get(blocks.size() - 1).getEndTime();
        if (totalTime <= 0) totalTime = 1;

        int marginX = 25;
        int chartY = 20;
        int chartHeight = 45;
        int availableWidth = width - (marginX * 2);

        // Draw blocks
        for (int i = 0; i < blocks.size(); i++) {
            GanttBlock block = blocks.get(i);
            int blockX = marginX + (int) Math.round(((double) block.getStartTime() / totalTime) * availableWidth);
            int blockEnd = marginX + (int) Math.round(((double) block.getEndTime() / totalTime) * availableWidth);
            int blockW = Math.max(1, blockEnd - blockX);

            if (block.isIdle()) {
                g2.setColor(UITheme.ACCENT_BAR_IDLE);
                g2.fillRect(blockX, chartY, blockW, chartHeight);

                // Hatching pattern for idle
                g2.setColor(new Color(210, 214, 220));
                for (int x = blockX; x < blockX + blockW; x += 8) {
                    g2.drawLine(x, chartY, Math.min(x + chartHeight, blockX + blockW), chartY + chartHeight);
                }
            } else {
                Color[] colors = {
                        UITheme.ACCENT_BAR_1,
                        UITheme.ACCENT_BAR_2,
                        UITheme.ACCENT_BAR_3,
                        UITheme.ACCENT_BAR_4
                };
                int colorIndex = Math.abs(block.getProcessId().hashCode()) % colors.length;
                g2.setColor(colors[colorIndex]);
                g2.fillRect(blockX, chartY, blockW, chartHeight);
            }

            // Border
            g2.setColor(UITheme.BORDER_DARK);
            g2.drawRect(blockX, chartY, blockW, chartHeight);

            // Label inside block
            String label = block.isIdle() ? "IDLE" : block.getProcessId();
            g2.setFont(UITheme.FONT_BOLD);
            g2.setColor(block.isIdle() ? UITheme.TEXT_SECONDARY : Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            int strW = fm.stringWidth(label);
            if (strW < blockW - 4) {
                int labelX = blockX + (blockW - strW) / 2;
                int labelY = chartY + (chartHeight / 2) + (fm.getAscent() / 2) - 2;
                g2.drawString(label, labelX, labelY);
            }

            // Time markers
            g2.setFont(UITheme.FONT_SMALL);
            g2.setColor(UITheme.TEXT_PRIMARY);
            FontMetrics tfm = g2.getFontMetrics();

            // Start marker for first block
            if (i == 0) {
                String tStart = String.valueOf(block.getStartTime());
                g2.drawString(tStart, blockX - (tfm.stringWidth(tStart) / 2), chartY + chartHeight + 16);
            }

            // End marker
            String tEnd = String.valueOf(block.getEndTime());
            g2.drawString(tEnd, blockEnd - (tfm.stringWidth(tEnd) / 2), chartY + chartHeight + 16);
        }

        g2.dispose();
    }
}
