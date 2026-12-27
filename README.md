# Frisbee Product Search and Ranking System

Data Structures — Individual Term Project 2026/2027 (suggested Project 3).

A menu-driven Java catalog inspired by the Frisbee baby and kids store.
The dataset contains **600 fictional products across 10 categories**. Prices,
names, ratings and popularity are simulated for educational use, not live inventory.

## Open in IntelliJ IDEA (recommended)

1. Extract the ZIP file. Open IntelliJ IDEA, choose **File > Open**, and select
   the extracted `FrisbeeProductSystem` directory (not only the src directory).
2. If IntelliJ asks whether to trust the project, review the extracted files
   and select Trust Project if you are comfortable.
3. Open **File > Project Structure > Project** and select a Java 17 or Java 21 SDK.
   If the named SDK does not exist, choose your installed SDK.
4. The included IntelliJ module references `lib/algs4.jar`, the supplied
   Princeton Algorithms 4th Edition library. If the imports remain red,
   right-click the JAR under lib and select **Add as Library**.
5. Open `src/frisbee/Main.java` and click the green Run icon beside its main method,
   or select the **Frisbee Menu** run configuration. The working directory should be
   the project root, so that `data/products.csv` can be found.

## Manual terminal commands (Windows PowerShell)

From the extracted project root:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -cp "lib/algs4.jar" -d out src/frisbee/*.java
java -cp "out;lib/algs4.jar" frisbee.Main
```

For macOS/Linux, use `mkdir -p out` and a colon rather than semicolon in the
runtime classpath: `java -cp "out:lib/algs4.jar" frisbee.Main`.

## Application features

- Add, update, remove products by unique ID.
- Search by ID or exact (case-insensitive) product name; if no exact match is found,
  a partial name search is performed.
- Inclusive price range and optional category filter.
- Merge sort by price ascending, rating descending, or popularity descending.
- Top-k highest rated, cheapest, most expensive and most popular using priority queues.
- Count successful product searches and display the most searched products.
- Run a BST versus hash symbol table performance comparison from the menu.

The menu stores changes in memory; restarting the app reloads the original CSV.
Search counts are also session-local. Product IDs are unique and cannot be changed
during an update. Rating/popularity are simulated fields.

## Main structures

| Class | Purpose |
| --- | --- |
| Product | Validated immutable product data and comparators |
| ProductCatalog | Main indexes and operations |
| MergeSorter | Independent stable top-down merge sort |
| CsvLoader | Load and validate six-column CSV |
| DatasetGenerator | Fixed-seed simulated dataset |
| Main | Console menu and error handling |
| ProjectTests | 12 automated tests |
| AlgorithmBenchmark | Measured BST vs SeparateChainingHashST comparison |

Princeton's `SeparateChainingHashST` is the hash symbol table (HashST) used in the
catalog and performance comparison. `RedBlackBST` powers price range queries,
while `MinPQ` and `MaxPQ` implement rankings. The separate benchmark compares
a plain unbalanced `BST` with a hash table as requested.

## Test and benchmark instructions

In IntelliJ, run `frisbee.ProjectTests` and then `frisbee.AlgorithmBenchmark` using
their main methods or the supplied run configurations.

On Windows, after compilation:

```powershell
java -cp "out;lib/algs4.jar" frisbee.ProjectTests
java -cp "out;lib/algs4.jar" frisbee.AlgorithmBenchmark
```

The tests cover add/search, duplicate keys, update and remove, equal prices,
inclusive filtering, sorting, top-k rankings, search counters, empty input,
CSV validation and dataset size. The test and benchmark classes write
`results/tests.txt` and `results/benchmark.csv`.

To regenerate the same dataset (600 records, fixed seed):

```powershell
java -cp "out;lib/algs4.jar" frisbee.DatasetGenerator
```

The benchmark compares 500, 1,000, 5,000 and 10,000 products. It measures
insertion of N products and batches of 10,000 successful and 10,000 unsuccessful
searches using the median of seven rounds. Data generation is outside timed
sections. Results vary depending on hardware, JVM and load.

## Quick demonstration for presentation

1. Run Main and search for ID F-00001 twice.
2. Search for a product by name, e.g. Compact Stroller.
3. Filter Highchairs between 2,000 and 4,000 MKD.
4. Display the cheapest three and highest-rated five products.
5. Show the most searched products.
6. Run the benchmark; explain why hashing does not maintain sorted keys.
7. Open MergeSorter.java and explain splitting, merging, and O(N log N).

## Evidence and documentation

- `data/products.csv` — 600 generated products.
- `results/tests.txt` — actual automated test output.
- `results/benchmark.csv` — actual benchmark output from the development environment.
- `results/demo.txt` — actual console demonstration output.
- `docs/Technical_Report_Draft.md` — report draft; personalize, review and export.
- `docs/UML.puml` — editable UML class diagram source.

## GitHub and academic submission

GitHub repository: GitHub repository:https://github.com/enverIbraimi/Frisbee-DataStructures-2026.

Create your individual repository and commit your work as you review, run and
improve it. Do not invent earlier commit history. Replace the repository URL in
this README and in the report. Fill in your name/student ID, verify the report,
and use your own explanation and screenshots for the presentation.
This project was prepared with AI assistance; review every file and disclose
the assistance according to your course requirements.

## References

- Robert Sedgewick and Kevin Wayne, *Algorithms*, 4th Edition.
- Princeton Algorithms library and documentation: https://algs4.cs.princeton.edu/code/
- Course project brief: *Data Structures Individual Term Project 2026/2027*, Project 3.
