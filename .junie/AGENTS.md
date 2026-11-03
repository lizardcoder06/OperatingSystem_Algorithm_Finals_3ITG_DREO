# Developer Guidelines: CPU and Disk Scheduling Simulator

This document provides project architecture, build instructions, standard simulation conventions, testing workflows, and implementation guidelines for the ICS26012 Operating Systems CPU and Disk Scheduling Simulator in Java.

---

## 1. Project Overview & Architecture

### Purpose & Scope
The application is a standalone desktop simulation tool written in pure Java (standard library only, using Swing or JavaFX) to simulate and visualize CPU scheduling and disk scheduling algorithms.

### Directory Structure
```
OperatingSystem_Algorithm_Finals_3ITG_DREO/
├── .idea/            # IDE metadata
├── dist/             # Generated executable JAR (e.g., dist/Simulator.jar)
├── docs/             # Project documentation, figures, and deliverables
├── src/              # Application source code
│   ├── cpu/          # CPU scheduling algorithms, models, and interfaces
│   ├── disk/         # Disk scheduling algorithms, models, and interfaces
│   └── ui/           # GUI views (Main frame, Gantt chart, Seek path graph, Dialogs)
├── testdata/         # Sample problem sets and input files
└── .junie/
    └── AGENTS.md     # Agent & developer documentation
```

### Module & Design Principles
- **Separation of Concerns**: Algorithm simulation logic must remain strictly decoupled from UI components (`src/ui/`) so algorithms can be executed and tested independently in headless/unit test environments.
- **Shared Interfaces**: 
  - Standardize generic scheduling interfaces (e.g., `CPUScheduler`, `DiskScheduler`) returning structured result models (execution timelines, metrics, seek sequences) to allow plug-and-play integration into the UI.
- **Standard Library Only**: No external third-party dependencies, databases, or network connections are permitted.

---

## 2. Standard Simulation Conventions & Formulas

Textbooks vary in edge-case handling. To ensure consistent outputs and verification against manual calculations, all implementations must follow these exact specifications:

### CPU Scheduling Conventions
- **Time Baseline**: Simulation starts at `t = 0` using discrete integer units.
- **Context Switch Overhead**: Context-switch time is `0`.
- **CPU Idle State**: If no process is ready at time `t`, the CPU remains idle; idle periods must be explicitly recorded and rendered on the Gantt chart.
- **Tie-Breaking Rule**: When processes tie on scheduling criteria (e.g., equal arrival time, burst/remaining time, or priority), choose the process with the **earlier arrival time**, then the **lower numeric PID**.
- **Priority Scale**: **Lower numerical value = higher priority** (e.g., Priority 1 > Priority 2). No priority aging.
- **Preemption Rules**:
  - **SRTF**: Preempts the running process only if the new arrival's remaining burst time is **strictly less** (`<`) than the running process's remaining burst time.
  - **Preemptive Priority**: Preempts the running process only if the new arrival has a **strictly higher** priority (lower numeric value).
- **Round Robin (RR) Queue Insertion**: If a new process arrives at the exact same time unit that a running process is preempted (time quantum expired), the **new arrival is enqueued first**, followed by the preempted process.
- **Standard Metrics & Formulas**:
  - `Turnaround Time = Completion Time - Arrival Time`
  - `Waiting Time = Turnaround Time - Burst Time`
  - `Response Time = First CPU Execution Time - Arrival Time`
  - `CPU Utilization (%) = (Busy Time / Total Simulation Time) * 100`
  - `Throughput = Total Completed Processes / Total Simulation Time`

### Disk Scheduling Conventions
- **Cylinder Range**: Cylinders run from `0` to `N - 1` (default disk size `N = 200`, range `0..199`).
- **Head Movement Calculation**: Sum of absolute differences between successive head positions: $\sum |h_{i} - h_{i-1}|$, starting from the initial head position.
- **SSTF Tie-Breaking**: When two pending requests have identical seek distances from the current head position, the head visits the **lower cylinder number** first.
- **Duplicate Requests**: Consecutive duplicate cylinder requests are serviced consecutively with zero (`0`) additional head movement.
- **SCAN Family End Boundaries**:
  - **SCAN & C-SCAN**: Travel all the way to the physical cylinder boundary (`0` or `N - 1`) before reversing or cycling.
  - **LOOK & C-LOOK**: Travel only as far as the last pending request in the current direction before reversing or jumping.
  - **Return Jump Tracking**: For `C-SCAN` and `C-LOOK`, the return jump from the end to the other extreme/first pending request is counted in total head movement and plotted on the seek path.

---

## 3. Build & Execution Instructions

The project runs on standard Java (JDK 11+).

### Compiling the Project
From the project root:

**PowerShell (Windows):**
```powershell
# Create binary output directory
New-Item -ItemType Directory -Force -Path bin

# Compile all source files
javac -d bin (Get-ChildItem -Recurse -Filter *.java src | Select-Object -ExpandProperty FullName)
```

**Bash / Linux / macOS:**
```bash
mkdir -p bin
javac -d bin $(find src -name "*.java")
```

### Packaging into Executable JAR
```powershell
# Create distribution directory
New-Item -ItemType Directory -Force -Path dist

# Package into standalone JAR (assuming ui.MainFrame contains public static void main)
jar cfe dist/Simulator.jar ui.MainFrame -C bin .
```

### Running the Application
```powershell
# Direct execution from class files
java -cp bin ui.MainFrame

# Running the packaged JAR
java -jar dist/Simulator.jar
```

---

## 4. Testing & Verification

### Testing Strategy
Because external testing dependencies are avoided in the base setup, tests can be executed via standalone Java test harnesses or simple JUnit console runners.

### Writing Headless Unit Tests
Create test fixtures in a test package/folder (e.g., `test/AlgorithmVerificationTest.java`) that verify scheduling logic independently of GUI components:

```java
package test;

import cpu.*;
import disk.*;

public class AlgorithmVerificationTest {
    public static void main(String[] args) {
        testCPUFCFSSimple();
        testDiskSSTFTieBreak();
        System.out.println("All verification tests passed successfully!");
    }

    private static void testCPUFCFSSimple() {
        // Example: verify arrival/completion calculation
        // Ensure idle intervals and metrics match hand-solved calculations
    }

    private static void testDiskSSTFTieBreak() {
        // Example: verify SSTF chooses lower cylinder on equal distance
    }

    private static void assertTrue(boolean condition, String testName) {
        if (!condition) {
            throw new AssertionError("FAILED: " + testName);
        }
        System.out.println("[PASS] " + testName);
    }
}
```

### Executing Tests
```powershell
# Compile test files against bin classes
javac -cp bin -d bin (Get-ChildItem -Recurse -Filter *.java test | Select-Object -ExpandProperty FullName)

# Execute test suite
java -cp bin test.AlgorithmVerificationTest
```

### Mandatory Edge-Case Test Scenarios
When implementing or verifying scheduling modules, always validate:
1. **CPU Idle Periods**: Test scenarios where arrival times leave gaps (e.g., P1 finishes at `t = 3`, P2 arrives at `t = 5`). Gantt chart and metrics must accurately account for 2 idle time units.
2. **Simultaneous Arrivals & Priority Ties**: Verify strict compliance with PID tie-breaking.
3. **RR Quantum Expiration vs Arrival**: Verify new arrival is placed ahead of preempted process in ready queue.
4. **Disk Head Boundary Limits**: Requests matching `0` or `N - 1`, and requests where head starts at boundary.
5. **Duplicate Disk Requests**: Ensure duplicate requests generate zero head movement and don't stall traversal.

---

## 5. UI & Development Guidelines

### Required UI Features
- **Main Navigation**: Clean menu grouping assigned algorithms under **CPU Scheduling** and **Disk Scheduling**.
- **Utility Buttons**:
  - **Load Sample Data**: Populates inputs with predefined standard problem sets from `testdata/`.
  - **Reset/Clear**: Resets inputs, visual charts, and results tables to clean default state.
  - **About Dialog**: Displays group number, course info, and member roles.
- **Input Validation**: Validate every field before computation:
  - Reject non-numeric, negative, or empty values.
  - Validate cylinder requests against disk bounds (`0 <= cylinder < N`).
  - Gracefully show error dialogs/messages without throwing unhandled runtime exceptions.

### Code Organization & Quality
- Include author header comments on each algorithm module denoting the individual owner.
- Use explicit descriptive names for scheduling variables (`burstTime`, `remainingTime`, `headPosition`, `seekSequence`).
- Avoid hardcoded test results: all Gantt charts, tables, seek paths, and averages must be computed dynamically by the simulation engine.
