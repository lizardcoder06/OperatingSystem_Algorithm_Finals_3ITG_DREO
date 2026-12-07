# CPU & Disk Scheduling Simulator

A Java Swing desktop application for **ICS26012 Operating Systems**, Section **3ITG**, Group **DREO**. It demonstrates scheduling decisions through execution timelines, disk seek paths, result tables, and performance metrics.

Repository: [OperatingSystem_Algorithm_Finals_3ITG_DREO](https://github.com/lizardcoder06/OperatingSystem_Algorithm_Finals_3ITG_DREO)

## Implemented algorithms

| Module | Algorithm | Behavior |
|---|---|---|
| CPU | Shortest Job First (SJF), non-preemptive | Runs the shortest ready process to completion. |
| CPU | Round Robin (RR) | Rotates ready processes using a configurable time quantum. |
| Disk | Shortest Seek Time First (SSTF) | Services the nearest pending cylinder request. |
| Disk | Circular SCAN (C-SCAN) | Services requests in one direction, reaches the physical boundary, and wraps around. |

The simulator uses artificial process and cylinder data; it does not schedule actual operating-system processes or control physical disks.

## Requirements

- **Java 11 or later** with desktop/Swing support to run the executable JAR.
- **JDK 11 or later**, including `javac` and `jar`, to rebuild from source.
- A graphical desktop, keyboard, and pointing device. The initial application window is 1150 × 780 pixels.
- Windows PowerShell for the supplied build instructions.

The application uses only the Java standard library. No database, external Java dependencies, or internet connection is needed during normal use.

## Run the application

Extract the project if it was downloaded as a ZIP archive. Open PowerShell in the project root, then check Java and launch the supplied executable:

```powershell
java -version
java -jar .\dist\Simulator.jar
```

The executable filename is **Simulator.jar**. If PowerShell is already inside `dist`, run `java -jar Simulator.jar` instead.

## Build from source

From the project root:

```powershell
.\build.ps1
```

The script compiles the application with `--release 11` into `bin/simulator-build` and packages `dist/Simulator.jar` with `ui.MainFrame` as its entry point. Rebuild after changing Java source files, then launch the updated JAR:

```powershell
java -jar .\dist\Simulator.jar
```

If PowerShell blocks the build script, use the JDK tools directly:

```powershell
New-Item -ItemType Directory -Force bin/simulator-build, dist
$sources = Get-ChildItem src -Recurse -Filter *.java | ForEach-Object FullName
javac --release 11 -d bin/simulator-build $sources
jar --create --file dist/Simulator.jar --main-class ui.MainFrame -C bin/simulator-build .
```

Continue to packaging only if compilation succeeds. Close a running simulator before replacing its JAR.

## Using the simulator

### CPU scheduling

1. Open **CPU Scheduling** and choose SJF or Round Robin.
2. Click **Load Sample Data**, or edit the process table using **+ Add Process** and **- Remove Selected**.
3. Enter a unique uppercase PID such as `P0` or `P1`, an integer arrival time ≥ 0, and an integer burst time > 0.
4. For Round Robin, choose a **Time Quantum** from 1 to 100; the sample uses 2.
5. Click **Run CPU Simulation**.
6. Inspect the Gantt chart, per-process timing table, and average turnaround, waiting, response, utilization, and throughput values.

**Reset / Clear** clears the CPU inputs and outputs. If no row is selected, **- Remove Selected** removes the last row. Check suggested PIDs for uniqueness after adding or deleting rows.

### Disk scheduling

1. Open **Disk Scheduling** and choose SSTF or C-SCAN.
2. Click **Load Sample Data**, or enter custom disk parameters.
3. Set **Total Cylinders (N)** to an integer greater than 1. The initial head and every request must be within `0` through `N - 1`.
4. Enter cylinder requests separated by commas, spaces, or both. Duplicate requests are allowed.
5. For C-SCAN, select **High** or **Low** as the initial direction.
6. Click **Run Disk Simulation** and inspect the seek-path graph, movement table, total head movement, and average seek distance.

Changing an algorithm automatically loads its sample inputs. Editing inputs or loading samples does not recalculate output: click the relevant **Run** button again before reading the results. Record custom inputs before changing algorithms. Sessions are kept in memory and are not saved when the application closes.

## Built-in sample results

| Algorithm | Sample inputs | Expected output |
|---|---|---|
| SJF | `P1(0,7), P2(1,4), P3(2,8)`; each pair is arrival/burst | Timeline: P1 0–7, P2 7–11, P3 11–19. Average turnaround 11.33, waiting 5.00, response 5.00. |
| Round Robin | `P0(0,5), P1(1,3), P2(2,1), P3(3,2), P4(4,3)`; quantum 2 | Finishes at time 14. Average turnaround 8.60, waiting 5.80, response 2.40. |
| SSTF | N = 200; head = 50; requests `82, 170, 43, 140, 24, 16, 190` | Path: 50 → 43 → 24 → 16 → 82 → 140 → 170 → 190. Total movement 208; average 29.71. |
| C-SCAN | N = 200; head = 53; HIGH; requests `98, 183, 37, 122, 14, 124, 65, 67` | Path: 53 → 65 → 67 → 98 → 122 → 124 → 183 → 199 → 0 → 14 → 37. Total movement 382; average 47.75. |

Each algorithm has a separate built-in sample. For a fair comparison within a pair, manually enter identical process or request data and the same initial conditions.

## Scheduling conventions and metrics

- CPU time starts at zero. Idle intervals count toward total simulation time; context-switch overhead is zero.
- SJF breaks equal-burst ties by earlier arrival, then lower numeric PID, then PID text.
- RR orders arrivals by arrival time and numeric PID. New arrivals, including those at a quantum boundary, join the queue before the interrupted process is re-added.
- SSTF breaks equal-distance ties by choosing the lower cylinder.
- Duplicate disk requests remain separate requests and may add zero movement.
- C-SCAN reaches the physical boundary and **counts the return jump** in the path and total movement. The current implementation includes its boundary/wrap portion even when no requests remain for the second pass.
- The seek graph shows traversal order vertically, not elapsed time. Disk metrics measure cylinder distance rather than milliseconds.

```text
Turnaround time = Completion time - Arrival time
Waiting time = Turnaround time - Burst time
Response time = First execution time - Arrival time
CPU utilization (%) = Busy time / Total simulation time × 100
Throughput = Completed processes / Total simulation time
Total head movement = Sum of absolute distances between consecutive positions
Average seek distance = Total head movement / Number of actual requests
```

C-SCAN boundary visits and return jumps contribute distance but do not increase the number of actual requests used in the average.

## Verification

The standalone Java test programs can run without opening the main application window. From the project root:

```powershell
New-Item -ItemType Directory -Force bin/simulator-tests
$testSources = Get-ChildItem src,test -Recurse -Filter *.java | ForEach-Object FullName
javac --release 11 -d bin/simulator-tests $testSources
java '-Djava.awt.headless=true' -cp bin/simulator-tests test.AlgorithmVerificationTest
java '-Djava.awt.headless=true' -cp bin/simulator-tests test.RoundRobinAndCSCANTest
java '-Djava.awt.headless=true' -cp bin/simulator-tests test.SimulatorIntegrationTest
```

These programs check SJF behavior, Round Robin and C-SCAN rules, and integration of all four algorithm choices with the input/output panels. The test commands require the `test` folder to be present in your local copy.

## Project structure

```text
src/
  cpu/        CPU algorithms, process models, timelines, and results
  disk/       Disk algorithms, movement steps, and results
  ui/         Swing screens, shared styling, and visualizations
dist/         Executable Simulator.jar
docs/         Project documentation and presentation materials
test/         Standalone verification programs, when included locally
testdata/     Sample input resources
build.ps1     Application compilation and packaging script
README.md     Setup and usage instructions
```

## Troubleshooting

| Problem | Action |
|---|---|
| `java` is not recognized | Install Java 11 or later, add its `bin` directory to PATH, and reopen PowerShell. |
| `javac` or `jar` is not recognized | Install a JDK and check PATH. A runtime alone does not provide the build tools. |
| Unable to access the JAR | Extract the archive, check the working directory, and use the exact path `dist/Simulator.jar`. |
| `UnsupportedClassVersionError` | Check `java -version` and use a runtime compatible with the compiled classes. |
| Double-click does not launch the application | Start it from PowerShell using `java -jar` to see any startup errors. |
| CPU validation rejects a row | Check for unique uppercase PIDs, whole-number values, arrival ≥ 0, and burst > 0. |
| Disk validation rejects a request | Check N > 1, valid integer cylinder values, and the range `0` through `N - 1`. |
| Results belong to earlier inputs | Correct validation errors and click the relevant Run button again. |
| C-SCAN movement seems too large | Include travel to the physical boundary and the counted return jump. |
| Controls or labels are cramped | Maximize the window and adjust the divider or table column widths. |
| Large simulations delay interaction | Reduce the dataset size; calculations run on Swing’s event thread. |

## Team coordination roles

| Member | Role |
|---|---|
| Austin Reyes | Team Leader / Integration |
| Luis Ocampo | Documentation Lead |
| Euro Dela Rosa | Video Lead |
| Haiden Espe | Testing Lead |
