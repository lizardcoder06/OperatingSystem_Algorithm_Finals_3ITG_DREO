package ui;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/**
 * Visual graph component representing the Disk Head Seek Path.
 * Plots cylinder positions (X-axis) across sequential service steps (Y-axis, top-to-bottom).
 *
 *
 *
 * Student guide:
 * Draws the disk head's journey from cylinder to cylinder.
 * How the code works: 
 * setSeekSequence() stores a copy of the supplied path and requests a redraw. clear() removes the
 * path. paintComponent() maps cylinder numbers to horizontal positions and path indices to vertical
 * positions, then joins the points. Vertical spacing represents step order, not elapsed time.
 * File connections: 
 * DiskSchedulingPanel supplies the seek sequence from DiskScheduleResult. UITheme supplies the drawing
 * styles. Boundary visits and C-SCAN jumps are drawn because they are already present in the supplied
 * sequence.
 */
public class SeekPathGraphPanel extends JPanel {

    private final List<Integer> seekSequence = new ArrayList<>();
    private int diskSize = 200;

    public SeekPathGraphPanel() {
        setBackground(UITheme.BG_CARD);
        setPreferredSize(new Dimension(650, 240));
        setMinimumSize(new Dimension(400, 180));
    }

    public void setSeekSequence(int diskSize, List<Integer> sequence) {
        this.diskSize = Math.max(1, diskSize);
        this.seekSequence.clear();
        if (sequence != null) {
            this.seekSequence.addAll(sequence);
        }
        revalidate();
        repaint();
    }

    public void clear() {
        this.seekSequence.clear();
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

        if (seekSequence.isEmpty()) {
            g2.setColor(UITheme.TEXT_MUTED);
            g2.setFont(UITheme.FONT_REGULAR);
            String msg = "Disk head seek path graph will appear here after running simulation";
            FontMetrics fm = g2.getFontMetrics();
            int msgX = (width - fm.stringWidth(msg)) / 2;
            int msgY = (height / 2) + 4;
            g2.drawString(msg, msgX, msgY);
            g2.dispose();
            return;
        }

        int padLeft = 40;
        int padRight = 40;
        int padTop = 30;
        int padBottom = 30;

        int plotWidth = width - padLeft - padRight;
        int plotHeight = height - padTop - padBottom;

        // Draw horizontal grid lines and cylinder axis
        g2.setColor(UITheme.BORDER_LIGHT);
        g2.drawLine(padLeft, padTop, padLeft + plotWidth, padTop);
        g2.drawLine(padLeft, padTop + plotHeight, padLeft + plotWidth, padTop + plotHeight);

        // Cylinder axis markers (0, N/4, N/2, 3N/4, N-1)
        g2.setFont(UITheme.FONT_SMALL);
        g2.setColor(UITheme.TEXT_SECONDARY);
        FontMetrics fm = g2.getFontMetrics();

        int maxCylinder = diskSize - 1;
        int[] keyCylinders = {0, maxCylinder / 4, maxCylinder / 2, (maxCylinder * 3) / 4, maxCylinder};
        for (int cyl : keyCylinders) {
            int cx = padLeft + (int) Math.round(((double) cyl / maxCylinder) * plotWidth);
            g2.setColor(new Color(235, 238, 242));
            g2.drawLine(cx, padTop, cx, padTop + plotHeight);
            g2.setColor(UITheme.TEXT_MUTED);
            String cylStr = String.valueOf(cyl);
            g2.drawString(cylStr, cx - (fm.stringWidth(cylStr) / 2), padTop - 8);
        }

        int stepCount = seekSequence.size();
        double yStep = stepCount > 1 ? (double) plotHeight / (stepCount - 1) : 0;

        // Draw seek line path
        Point[] points = new Point[stepCount];
        for (int i = 0; i < stepCount; i++) {
            int cyl = seekSequence.get(i);
            int px = padLeft + (int) Math.round(((double) cyl / maxCylinder) * plotWidth);
            int py = padTop + (stepCount > 1 ? (int) Math.round(i * yStep) : plotHeight / 2);
            points[i] = new Point(px, py);
        }

        // Draw connections
        g2.setColor(UITheme.ACCENT_BAR_1);
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < points.length - 1; i++) {
            g2.drawLine(points[i].x, points[i].y, points[i + 1].x, points[i + 1].y);
        }

        // Draw node points and labels
        for (int i = 0; i < points.length; i++) {
            Point p = points[i];
            int cyl = seekSequence.get(i);

            // Node circle
            g2.setColor(i == 0 ? UITheme.TEXT_PRIMARY : UITheme.BG_CARD);
            g2.fillOval(p.x - 5, p.y - 5, 10, 10);
            g2.setColor(UITheme.TEXT_PRIMARY);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(p.x - 5, p.y - 5, 10, 10);

            // Cylinder number label
            g2.setColor(UITheme.TEXT_PRIMARY);
            g2.setFont(UITheme.FONT_BOLD);
            String nodeText = (i == 0 ? "Start: " : "") + cyl;
            FontMetrics nfm = g2.getFontMetrics();
            int tx = p.x + 8;
            if (tx + nfm.stringWidth(nodeText) > width - 10) {
                tx = p.x - nfm.stringWidth(nodeText) - 8;
            }
            g2.drawString(nodeText, tx, p.y + 4);
        }

        g2.dispose();
    }
}
