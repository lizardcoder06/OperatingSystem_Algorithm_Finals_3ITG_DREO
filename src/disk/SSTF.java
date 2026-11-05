package disk;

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
 */
public class SSTF implements DiskScheduler {

    @Override
    public String getAlgorithmName() {
        return "Shortest Seek Time First (SSTF)";
    }

    @Override
    public DiskScheduleResult schedule(int initialHead, List<Integer> requests, int diskSize, DiskDirection direction) {
        // ====================================================================
        // TODO: PLACE MEMBER IMPLEMENTATION CODE HERE
        // ====================================================================
        //
        // Step-by-step implementation guide:
        // 1. Validate inputs (requests not null/empty, initialHead in [0, diskSize - 1]).
        // 2. Maintain a list of pending requests and track currentHead starting at initialHead.
        // 3. Initialize seekSequence starting with initialHead and an empty list of DiskSteps.
        // 4. While pending requests remain:
        //    a. Find the request with minimum |currentHead - candidate|.
        //    b. If distances tie, choose the candidate with the lower cylinder value.
        //    c. Calculate distance = |currentHead - chosen|.
        //    d. Record step in seekSequence and DiskStep list.
        //    e. Update currentHead = chosen and remove chosen from pending list.
        // 5. Calculate total head movement and average seek distance.
        // 6. Return new DiskScheduleResult(...).
        //
        // ====================================================================

        return null; // Replace with actual DiskScheduleResult once implemented
    }
}
