package disk;

import java.util.List;

/**
 * ============================================================================
 * DISK SCHEDULING ALGORITHM: Circular SCAN (C-SCAN)
 * ============================================================================
 * 
 * Assigned Member: [Input Member Name / Role Here]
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
 */
public class CSCAN implements DiskScheduler {

    @Override
    public String getAlgorithmName() {
        return "C-SCAN (Circular SCAN)";
    }

    @Override
    public DiskScheduleResult schedule(int initialHead, List<Integer> requests, int diskSize, DiskDirection direction) {
        // ====================================================================
        // TODO: PLACE MEMBER IMPLEMENTATION CODE HERE
        // ====================================================================
        //
        // Step-by-step implementation guide:
        // 1. Validate inputs (requests not null/empty, initialHead in [0, diskSize - 1]).
        // 2. Separate requests into those >= initialHead and < initialHead (or <= and > based on direction).
        // 3. Sort both groups appropriately:
        //    - If Direction is HIGH (Ascending):
        //      a. Service requests >= initialHead in ascending order up to disk boundary (diskSize - 1).
        //      b. Include boundary (diskSize - 1) in seek sequence if not already at the end.
        //      c. Jump to boundary 0 (seek distance = (diskSize - 1) - 0).
        //      d. Service remaining requests < initialHead in ascending order starting from 0.
        //    - If Direction is LOW (Descending):
        //      a. Service requests <= initialHead in descending order down to boundary 0.
        //      b. Include boundary 0 in seek sequence.
        //      c. Jump to boundary (diskSize - 1).
        //      d. Service remaining requests > initialHead in descending order.
        // 4. Calculate step-by-step seek distances, total head movement, and average seek distance.
        // 5. Return new DiskScheduleResult(...).
        //
        // ====================================================================

        return null; // Replace with actual DiskScheduleResult once implemented
    }
}
