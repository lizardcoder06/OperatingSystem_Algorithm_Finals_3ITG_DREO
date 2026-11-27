package disk;

import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================================
 * DISK SCHEDULING ALGORITHM: Shortest Seek Time First (SSTF)
 * ============================================================================
 *
 * Assigned Member: [Input Member Name / Role Here]
 * Course / Section: ICS26012 - 3ITG
 * Group: DREO
 *
 * Algorithm Overview & Rules:
 * 1. Selection Criteria: Select the request with the minimum seek time / shortest
 *    distance |currentHead - requestCylinder| from the current head position.
 * 2. Tie-Breaking Rule (from project guidelines):
 *    - When two pending requests have IDENTICAL seek distances from the current head
 *      position, the head visits the LOWER cylinder number first.
 * 3. Duplicate Requests (from project guidelines):
 *    - Consecutive duplicate cylinder requests are serviced consecutively with ZERO (0)
 *      additional head movement.
 * 4. Metrics & Formulas:
 *    - Total Head Movement = sum of |h_i - h_{i-1}| across all seek steps starting from initial head.
 *    - Average Seek Distance = Total Head Movement / Number of Serviced Requests.
 *
 * Error codes (thrown as IllegalArgumentException, message starts with the code):
 *    E01 invalid disk size | E02 empty/null request queue | E03 initial head out of range
 *    E04 null request value | E05 request out of range
 *
 *
 *
 * Student guide:
 * Simulates Shortest Seek Time First by repeatedly choosing the nearest pending cylinder.
 * How the code works: 
 * schedule() validates inputs, copies requests, and scans the pending list for the smallest distance
 * from the current head. Equal distances favor the lower cylinder. A second scan identifies ties for
 * readable descriptions. Each chosen request produces a DiskStep; removing it by index preserves other
 * duplicates. The method totals movement and returns the average. validate() throws coded E01-E05
 * input errors. Direction is recorded but does not affect selection.
 * File connections: 
 * Implements DiskScheduler and returns DiskScheduleResult containing DiskStep objects.
 * DiskSchedulingPanel selects SSTF or CSCAN through the shared interface and displays the result.
 */
public class SSTF implements DiskScheduler {

    @Override
    public String getAlgorithmName() {
        return "Shortest Seek Time First (SSTF)";
    }

    @Override
    public DiskScheduleResult schedule(int initialHead, List<Integer> requests, int diskSize, DiskDirection direction) {

        // 1. Validate inputs (requests not null/empty, initialHead in [0, diskSize - 1]).
        validate(initialHead, requests, diskSize);

        // SSTF is not directional; direction is only echoed back in the result.
        DiskDirection resultDirection = (direction == null) ? DiskDirection.HIGH : direction;

        // 2. Maintain a list of pending requests and track currentHead starting at initialHead.
        List<Integer> pending = new ArrayList<>(requests); // copy: caller's list stays untouched
        int currentHead = initialHead;

        // 3. Initialize seekSequence starting with initialHead and an empty list of DiskSteps.
        List<Integer> seekSequence = new ArrayList<>();
        seekSequence.add(initialHead);
        List<DiskStep> steps = new ArrayList<>();

        int totalHeadMovement = 0;
        int stepNumber = 0;

        // 4. While pending requests remain:
        while (!pending.isEmpty()) {

            //    a. Find the request with minimum |currentHead - candidate|.
            //    b. If distances tie, choose the candidate with the lower cylinder value.
            int bestIndex = 0;
            int bestDistance = Math.abs(currentHead - pending.get(0));
            for (int i = 1; i < pending.size(); i++) {
                int candidate = pending.get(i);
                int distance = Math.abs(currentHead - candidate);
                if (distance < bestDistance
                        || (distance == bestDistance && candidate < pending.get(bestIndex))) {
                    bestDistance = distance;
                    bestIndex = i;
                }
            }
            int chosen = pending.get(bestIndex);

            //    c. Calculate distance = |currentHead - chosen|.
            int distance = Math.abs(currentHead - chosen); // equals bestDistance

            // Build a readable description for the step (tie / duplicate / normal)
            boolean tieBroken = false;
            for (int i = 0; i < pending.size(); i++) {
                int other = pending.get(i);
                if (i != bestIndex && other != chosen && Math.abs(currentHead - other) == distance) {
                    tieBroken = true;
                    break;
                }
            }
            String description;
            if (distance == 0) {
                description = "Same cylinder as head (duplicate request): 0 movement";
            } else if (tieBroken) {
                description = "Tie at distance " + distance + ": lower cylinder chosen";
            } else {
                description = "Nearest pending request";
            }

            //    d. Record step in seekSequence and DiskStep list.
            stepNumber++;
            steps.add(new DiskStep(stepNumber, currentHead, chosen, distance, description));
            seekSequence.add(chosen);
            totalHeadMovement += distance;

            //    e. Update currentHead = chosen and remove chosen from pending list.
            currentHead = chosen;
            pending.remove(bestIndex);
        }

        // 5. Calculate total head movement and average seek distance.
        //    (totalHeadMovement was accumulated in the loop above)
        double averageSeekDistance = (double) totalHeadMovement / requests.size();

        // 6. Return new DiskScheduleResult(...).
        return new DiskScheduleResult(
                initialHead,
                diskSize,
                resultDirection,
                seekSequence,
                steps,
                totalHeadMovement,
                averageSeekDistance
        );
    }

    /**
     * Step 1 helper: rejects invalid input with a coded IllegalArgumentException.
     */
    private void validate(int initialHead, List<Integer> requests, int diskSize) {
        if (diskSize <= 0) {
            throw new IllegalArgumentException("[E01] Disk size must be a positive number.");
        }
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("[E02] Request queue must not be empty.");
        }
        if (initialHead < 0 || initialHead >= diskSize) {
            throw new IllegalArgumentException(
                    "[E03] Initial head " + initialHead + " is out of range (0 to " + (diskSize - 1) + ").");
        }
        for (Integer request : requests) {
            if (request == null) {
                throw new IllegalArgumentException("[E04] Request queue contains an empty value.");
            }
            if (request < 0 || request >= diskSize) {
                throw new IllegalArgumentException(
                        "[E05] Request " + request + " is out of range (0 to " + (diskSize - 1) + ").");
            }
        }
    }
}