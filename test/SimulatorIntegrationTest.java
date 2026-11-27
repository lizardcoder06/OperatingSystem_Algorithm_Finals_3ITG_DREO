package test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import disk.DiskDirection;
import disk.DiskScheduleResult;
import disk.SSTF;
import ui.CPUSchedulingPanel;
import ui.DiskSchedulingPanel;

/**
 * Student guide: verifies the connection from each panel's sample input through
 * its Run handler to populated output tables, without opening a desktop window.
 * Also checks SSTF's nearest-request rule and lower-cylinder tie break directly.
 */
public class SimulatorIntegrationTest {
    public static void main(String[] args) throws Exception {
        DiskScheduleResult result = new SSTF().schedule(50, Arrays.asList(60, 40, 40), 200, DiskDirection.HIGH);
        if (!result.getSeekSequence().equals(Arrays.asList(50, 40, 40, 60))
                || result.getTotalHeadMovement() != 30) {
            throw new AssertionError("SSTF tie/duplicate result");
        }
        // Swing controls must be accessed on Swing's own event dispatch thread.
        SwingUtilities.invokeAndWait(() -> {
            try {
                verifyPanel(new CPUSchedulingPanel(), "resultsTable", 3);
                verifyPanel(new DiskSchedulingPanel(), "sequenceTable", 8);
            } catch (Exception ex) {
                throw new AssertionError("Panel integration failed", ex);
            }
        });
        System.out.println("All four algorithm selections populate simulator results.");
    }

    private static void verifyPanel(JPanel panel, String outputField, int minimumRows) throws Exception {
        JComboBox<?> selection = (JComboBox<?>) field(panel, "algorithmComboBox");
        Method run = panel.getClass().getDeclaredMethod("handleRunSimulation");
        run.setAccessible(true);
        // Invoke the same handler used by the Run button for both available choices.
        for (int choice = 0; choice < 2; choice++) {
            selection.setSelectedIndex(choice);
            if (panel instanceof CPUSchedulingPanel) {
                JTable inputs = (JTable) field(panel, "processTable");
                int expectedBurst = choice == 0 ? 7 : 5;
                if (inputs.getRowCount() != 3 || !Integer.valueOf(expectedBurst).equals(inputs.getValueAt(0, 2))) {
                    throw new AssertionError("CPU sample did not match algorithm choice " + choice);
                }
            }
            if (panel instanceof DiskSchedulingPanel) {
                JTextField head = (JTextField) field(panel, "txtInitialHead");
                JTextField queue = (JTextField) field(panel, "txtRequestQueue");
                String expectedHead = choice == 0 ? "53" : "100";
                String expectedQueue = choice == 0
                        ? "98, 183, 37, 122, 14, 124, 65, 67"
                        : "95, 180, 34, 119, 11, 123, 62, 64";
                if (!expectedHead.equals(head.getText()) || !expectedQueue.equals(queue.getText())) {
                    throw new AssertionError("Disk sample did not match algorithm choice " + choice);
                }
                head.setText("0");
                queue.setText("");
                ((DiskSchedulingPanel) panel).loadSampleData();
                if (!expectedHead.equals(head.getText()) || !expectedQueue.equals(queue.getText())) {
                    throw new AssertionError("Load Sample Data did not restore disk sample " + choice);
                }
            }
            run.invoke(panel);
            if (((JTable) field(panel, outputField)).getRowCount() < minimumRows) {
                throw new AssertionError(panel.getClass().getSimpleName() + " choice " + choice);
            }
        }
    }

    private static Object field(Object owner, String name) throws Exception {
        Field field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }
}
