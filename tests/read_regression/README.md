# Read regression test

Reads the example files with the loaders of TOUGH2Viewer (no windows) and compares what has been read with a baseline saved before.
It finds the changes of the code that break the reading of old files.

## Use

```
run_read_tests.bat                 (Windows)      ./run_read_tests.sh              (Linux / Mac)
run_read_tests.bat check 04_Voro   only the cases that contain "04_Voro"
run_read_tests.bat update          new baseline, after a change that is wanted
```

Needs a JDK (`javac`, `java`) in the PATH. The examples are read from `C:\Dev\T2V_Example_Data\TOUGH`
(variable `T2V_EXAMPLES` to change it). The example files are only read, never written.

## What it does

* Left out on purpose: folders that start with `_` or contain `tough4` (all the content), copies `Simulation_1`, `Simulation_2`, ...
  (only `Simulation_0` is tested), `*_Tough2Path` folders, MESH files above 5 MB and output files above 40 MB (they take minutes;
  a message "Skipped" is printed). Change `MAX_MESH_BYTES` / `MAX_DATA_BYTES` in `ReadRegression.java` to include them.
* Every folder of the examples with a `MESH` file (or `MESH.dat`, `MESH_*`, `in.inp`) and/or an output file (`*.out`, `out.dat`,
  `output_data`) is a case. Folders that start with `_` and the TOUGH4 folders are not included (yet).
* For every case: the mesh is read as unstructured (`mesh1`), as structured (`mesh0`) and, if the folder has `tough2viewer.dat`,
  as Voro++ (`mesh2`); then the output file (`data`) with the main type of grid.
* The result of every step is a line with: OK / RETURNED FALSE / ERROR (type of the exception and method), numbers of blocks,
  connections, time steps, variables, flows, and checksums of coordinates, connections and values.
* The lines are compared with `baseline.txt`: CHANGED (different result), MISSING (a case or file is not found any more), NEW
  (not in the baseline; not an error). The exit code is 1 if there is a CHANGED or MISSING.
* A message window of a loader (an error for the user) is an exception here (`HeadlessException`), so it is an ERROR.
  An ERROR that is already in the baseline (for instance `mesh0` of an unstructured model, which is not a cartesian grid) is not
  reported again: only the differences are.
* `report.txt` has all the results, the lines of the code where the errors happen and the time of every case.

## After a change of the program

1. Run `run_read_tests.bat`.
2. A CHANGED that is a mistake: fix the code. A CHANGED that is wanted (a bug fixed, a new variable): run `run_read_tests.bat update`
   and commit `baseline.txt` with the change.
