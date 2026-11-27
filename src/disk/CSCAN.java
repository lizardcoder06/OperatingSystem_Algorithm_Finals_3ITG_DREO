package disk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ============================================================================
 * DISK SCHEDULING ALGORITHM: Circular SCAN (C-SCAN)
 * ============================================================================
 *
 * Assigned Member: Euro Sean Dela Rosa / Developer
 * Course / Section: ICS26012 - 3ITG
 * Group: DREO
 *
 * Algorithm Overview & Rules:
 * 1. Head Movement & Boundary Rules (from project guidelines):
 *    - The head moves in a single specified direction (e.g., towards larger cylinders / HIGH,
 *      or towards cylinder 0 / LOW), servicing requests along the way.
 *    - C-SCAN travels ALL THE WAY to the physical cylinder boundary (0 or diskSize - 1)
 *      before wrapping around to the opposite boundary.
 * 2. Return Jump Tracking (from project guidelines):
 *    - When reaching the end boundary, the head jumps directly to the opposite end boundary
 *      (e.g., from diskSize - 1 to 0 if moving HIGH) without servicing requests on the return trip.
 *    - The return jump IS COUNTED in the total head movement and plotted on the seek path.
 * 3. Duplicate Requests:
 *    - Consecutive duplicate cylinder requests are serviced consecutively with ZERO (0)
 *      additional head movement.
 * 4. Metrics & Formulas:
 *    - Total Head Movement = sum of |h_i - h_{i-1}| across all seek steps starting from initial head.
 *    - Average Seek Distance = Total Head Movement / Number of Serviced Requests.
 *
 * Connections:
 * - Implements {@link DiskScheduler}, so the UI can run it like any other disk algorithm.
 * - Input: initial head, request list, disk size and {@link DiskDirection}, all read and validated
 *   by ui.DiskSchedulingPanel from its text fields and direction combo box.
 * - Output: {@link DiskScheduleResult} with the seek sequence (plotted by ui.SeekPathGraphPanel)
 *   and {@link DiskStep} rows (listed in the panel's step table, including the return jump).
 * - Verified by test/RoundRobinAndCSCANTest.java.
 *
 *
 *
 *
 * Student guide:
 * Simulates Circular SCAN: serve requests in one direction, reach the end, wrap around, then continue.
 * How the code works: 
 * schedule() validates inputs, defaults a null direction to HIGH, splits requests into before-wrap and
 * after-wrap groups, and sorts both in the chosen direction. It builds a path starting at the initial
 * head, adds the end boundary if needed, always adds the opposite boundary as a return jump, then
 * serves the second group. Adjacent path positions produce DiskStep objects. The return jump counts
 * toward total movement but does not serve requests. Duplicate requests remain in the path.
 * File connections: 
 * Implements DiskScheduler and uses DiskDirection, DiskStep, and DiskScheduleResult. Called directly
 * by DiskSchedulingPanel. RoundRobinAndCSCANTest checks high/low paths, duplicates, boundaries, jump
 * recording, and invalid requests.
 */
public class CSCAN implements DiskScheduler {

    @Override
    public String getAlgorithmName() {
        return "C-SCAN (Circular SCAN)";
    }

    @Override
    public DiskScheduleResult schedule(int initialHead, List<Integer> requests, int diskSize, DiskDirection direction) {

        // ====================================================================
        // Step 1: Validate the inputs
        // ====================================================================
        if (diskSize <= 0) {
            throw new IllegalArgumentException("Disk size must be greater than 0.");
        }
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("Please enter at least one request.");
        }
        int lastCylinder = diskSize - 1;
        if (initialHead < 0 || initialHead > lastCylinder) {
            throw new IllegalArgumentException("Initial head must be between 0 and " + lastCylinder + ".");
        }
        for (int i = 0; i < requests.size(); i++) {
            int request = requests.get(i);
            if (request < 0 || request > lastCylinder) {
                throw new IllegalArgumentException("Request " + request + " is out of range (0 to " + lastCylinder + ").");
            }
        }
        if (direction == null) {
            direction = DiskDirection.HIGH;
        }

        // ====================================================================
        // Step 2: Split the requests into two groups
        // firstPass  = requests the head meets BEFORE reaching the end boundary
        // secondPass = requests the head meets AFTER the return jump
        // ====================================================================
        List<Integer> firstPass = new ArrayList<Integer>();
        List<Integer> secondPass = new ArrayList<Integer>();

        for (int i = 0; i < requests.size(); i++) {
            int request = requests.get(i);
            if (direction == DiskDirection.HIGH) {
                if (request >= initialHead) {
                    firstPass.add(request);
                } else {
                    secondPass.add(request);
                }
            } else {
                if (request <= initialHead) {
                    firstPass.add(request);
                } else {
                    secondPass.add(request);
                }
            }
        }

        // ====================================================================
        // Step 3: Sort both groups
        // HIGH = smallest to largest, LOW = largest to smallest
        // ====================================================================
        Collections.sort(firstPass);
        Collections.sort(secondPass);
        if (direction == DiskDirection.LOW) {
            Collections.reverse(firstPass);
            Collections.reverse(secondPass);
        }

        // ====================================================================
        // Step 4: Build the path the head follows (and a note for each stop)
        // ====================================================================
        int endBoundary;
        int oppositeBoundary;
        if (direction == DiskDirection.HIGH) {
            endBoundary = lastCylinder;
            oppositeBoundary = 0;
        } else {
            endBoundary = 0;
            oppositeBoundary = lastCylinder;
        }

        List<Integer> path = new ArrayList<Integer>();
        List<String> notes = new ArrayList<String>();

        path.add(initialHead);
        notes.add("Start");

        // 4a. Serve the first group
        for (int i = 0; i < firstPass.size(); i++) {
            path.add(firstPass.get(i));
            notes.add("Serve request");
        }

        // 4b. Travel to the end boundary (skip if the head is already there)
        int currentPosition = path.get(path.size() - 1);
        if (currentPosition != endBoundary) {
            path.add(endBoundary);
            notes.add("Travel to end boundary");
        }

        // 4c. Return jump to the opposite boundary (no request is served)
        path.add(oppositeBoundary);
        notes.add("Return jump (no service)");

        // 4d. Serve the second group
        for (int i = 0; i < secondPass.size(); i++) {
            path.add(secondPass.get(i));
            notes.add("Serve request");
        }

        // ====================================================================
        // Step 5: Compute each step's distance and the total head movement
        // ====================================================================
        List<DiskStep> steps = new ArrayList<DiskStep>();
        int totalHeadMovement = 0;

        for (int i = 1; i < path.size(); i++) {
            int from = path.get(i - 1);
            int to = path.get(i);
            int distance = Math.abs(to - from);
            totalHeadMovement = totalHeadMovement + distance;
            steps.add(new DiskStep(i, from, to, distance, notes.get(i)));
        }

        // Average seek distance = total head movement / number of requests
        // Cast to double to preserve fractions; boundary stops are not extra requests.
        double averageSeekDistance = (double) totalHeadMovement / requests.size();

        // ====================================================================
        // Step 6: Return the result
        // ====================================================================
        return new DiskScheduleResult(initialHead, diskSize, direction, path, steps,
                totalHeadMovement, averageSeekDistance);
    }
}
