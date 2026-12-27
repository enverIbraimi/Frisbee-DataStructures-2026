# Frisbee Product Search and Ranking System
## Data Structures — Individual Term Project, 2026/2027
**Student:** [Your name and ID]  
**GitHub:** [Your repository URL]  
**Topic:** Suggested Project 3

**Draft for student review.** This is an AI-assisted technical draft. Re-run and
verify the tests, personalize the explanation, include your own screenshots and
update the repository link before submission.

## 1. Introduction and project objectives
This application models the product catalog of Frisbee, a baby and children's
retailer. It demonstrates the use of Java and Princeton algs4 symbol tables,
trees, priority queues and a manually implemented sorting algorithm. The main
objective is to compare different ways of retrieving the same product records
while supporting catalog operations, range queries and product rankings.

## 2. Problem definition
An online catalog may contain hundreds or thousands of products. Searching a
sequential list for every ID is inefficient as the catalog grows. Ordered
price queries and rankings also have different requirements from direct ID
lookups. The system uses multiple indexes over the same products so that each
operation can use an appropriate data structure. The dataset is reproducible
simulated data, not actual inventory.

## 3. Functional requirements
1. Add, update and remove products with validation of unique IDs and values.
2. Search by ID, exact name, or partial name.
3. Filter by category and inclusive price range.
4. Sort by price, rating and popularity.
5. Display the highest-rated and most popular items using MaxPQ.
6. Display cheapest and most expensive items using MinPQ and MaxPQ.
7. Count successful product searches and rank the most searched items.
8. Compare the same insertion and search workload using BST and HashST.
The console menu offers all operations and reports invalid input. Changes and
search history persist during a program session but are not written back to CSV.

## 4. System design and UML class diagram
The design separates the user interface, product model, catalog, algorithms,
file loading, dataset generation, testing and benchmarking. Product is immutable,
so an update replaces the product and updates all indexes. Private fields and
validation enforce encapsulation. Comparators define consistent ranking orders.

![UML class diagram](UML.png)

The rendered UML diagram is supplied as UML.png. Editable versions are
provided as UML.puml (PlantUML) and UML.dot (Graphviz). Main depends on ProductCatalog and
CsvLoader. ProductCatalog aggregates Product objects and depends on MergeSorter
and the four catalog algs4 structures. AlgorithmBenchmark separately uses BST
and SeparateChainingHashST.

## 5. Selected algorithms and data structures
- **SeparateChainingHashST (algs4):** hash tables for ID, normalized exact name
  and successful search counts; names map to lists to preserve duplicates.
- **RedBlackBST (algs4):** maps each price to a bucket of products. Equal-price
  items are retained and range queries restrict the price keys visited.
- **MinPQ and MaxPQ (algs4):** heap-based top-k operations. Inserting products
  and repeatedly removing the minimum or maximum yields the desired ranking
  without sorting all products.
- **BST (algs4):** plain binary search tree used for the required benchmark.
- **Merge sort (independent implementation):** recursively split the array,
  sort both halves, then merge in comparator order. Equal elements are taken
  from the left half first, making the algorithm stable. No library sorting
  routine is called inside this implementation.
- **Frequency counting:** a separate hash table records the number of
  successful explicit searches per product, adapting the FrequencyCounter idea.

All Princeton types are imported from the algs4 library. MergeSorter,
ProductCatalog, validation, file handling, generator, benchmark and UI are
project-specific implementation.

## 6. Implementation details
The CsvLoader parses a six-column CSV: ID, name, category, price, rating and
popularity. The reproducible generator uses seed 2026 and creates 600 products
across ten categories, including Strollers, Car Seats and Highchairs. Product
validates price, rating and popularity, normalizes IDs, and rejects blank or
malformed text. ProductCatalog inserts each object into the ID, name and price
indexes. Updates remove the old index entries, insert the new entries, and
preserve the search frequency. Removing an item also removes its counter.
Main handles input using Scanner and catches invalid input exceptions.

## 7. Algorithm comparison and complexity analysis
Let N be the number of products, P the number of distinct prices, K the number
of displayed results, D the number of price buckets in a range, and R the total
products across those buckets. String comparisons are treated as bounded-length.

| Operation | Time complexity | Extra/total space |
|---|---|---|
| HashST ID lookup | Expected O(1); worst O(N) | O(N) table |
| Plain BST insert/search | Expected O(log N) with suitably random insertion; worst O(N) | O(N) nodes; recursive stack up to O(N) |
| RedBlackBST price-key insert/get | O(log P) | O(P) nodes plus O(N) products in buckets |
| Exact name lookup | Expected O(1 + K) to return/count matching results | O(K) result, O(N) index |
| Partial name fallback | O(number of distinct names × substring cost + K) | O(K) result |
| Price/category filtering | O(log P + D log P + R) for the range plus individual bucket retrieval | O(D + R) for intermediate keys/results |
| Merge sort | O(N log N) best/average/worst | O(N) auxiliary array + O(log N) stack |
| Priority queue ranking | O(N log N + K log N) upper bound for repeated insertion/extraction | O(N) heap |
| Search-count update | Expected O(1) | O(N) counters |
| Remove/update | Expected O(1) ID lookup + O(log P) tree maintenance + O(bucket sizes) removal | O(N + P) indexes overall |

A separate-chaining hash table supports expected constant-time direct lookup
when hash values distribute well but does not provide sorted order. A plain
BST supports ordered operations, and its height determines the cost. A balanced
RedBlackBST guarantees logarithmic height; this is why it is used for the
catalog price index. The benchmark intentionally compares plain BST against
SeparateChainingHashST, not the red-black price index.

## 8. Testing methodology and results
The program was compiled with Java 21 and the provided Princeton library.
All 12 automated tests in ProjectTests passed in the development environment:

- PASS 1: Add and ID lookup
- PASS 2: Exact and partial name searches
- PASS 3: Duplicate ID rejected
- PASS 4: Update price/name indexes and preserve search count
- PASS 5: Remove existing and unknown IDs
- PASS 6: Category and inclusive range with duplicate price
- PASS 7: Merge sort by price, rating and popularity
- PASS 8: MinPQ and MaxPQ rankings
- PASS 9: Frequency counts track only successful user searches
- PASS 10: Empty catalog, unknown input and invalid fields
- PASS 11: CSV dataset contains at least 500 rows and 10 categories
- PASS 12: Generator and malformed CSV validation
- PASS: 12 of 12 tests

The console demonstration also successfully executed searches, rankings,
filtering, adding, updating and removing products, and handling an unknown ID.
See results/demo.txt for actual output. Before submission, rerun in IntelliJ and
include screenshots from your own execution.

## 9. Performance evaluation
Dataset sizes: 500, 1,000, 5,000 and 10,000 products. The benchmark uses shuffled
insertion order and the same products and matching queries for both structures.
Even-numbered IDs are inserted; randomly selected valid odd-numbered IDs
provide misses interleaved throughout the numerical key range. Three warm-up
runs precede measurements. Each size has seven measured rounds and 10,000
hit queries plus 10,000 miss queries per round. Execution order alternates.
System.nanoTime measures insertion and lookup separately, excluding key/data
generation. Median batch times are reported below in milliseconds.

| Products | Structure | Insert (ms) | Hit (ms) | Miss (ms) |
|---:|---|---:|---:|---:|
| 500 | BST | 0.098 | 0.907 | 1.190 |
| 500 | SeparateChainingHashST | 0.148 | 0.441 | 0.352 |
| 1000 | BST | 0.355 | 1.266 | 1.585 |
| 1000 | SeparateChainingHashST | 0.657 | 0.633 | 0.691 |
| 5000 | BST | 1.819 | 1.901 | 2.220 |
| 5000 | SeparateChainingHashST | 2.558 | 0.565 | 0.850 |
| 10000 | BST | 4.371 | 2.692 | 3.204 |
| 10000 | SeparateChainingHashST | 3.700 | 0.887 | 1.765 |

These are actual measured results, not estimated values. Successful and
unsuccessful lookups were faster for the hash table at each measured size in
this run. Insertions were not uniformly faster: at 500, 1,000 and 5,000 products,
the BST was faster in this run, while hashing was faster at 10,000. Constant-time
expected complexity does not guarantee that hashing wins every experiment;
resizing, collision behavior, string hashing, JVM warm-up, CPU scheduling and
constant factors influence timings. Results from other machines may differ.
The data supports using hashing for direct lookups and an ordered tree where
price ranges are essential.

## 10. Conclusion and possible improvements
The prototype satisfies the catalog operations and demonstrates hashing,
ordered trees, heaps and a manually implemented merge sort. All provided
functional tests passed. Potential improvements include persistent catalog
storage, explicit partial/exact search modes, an indexed name-prefix search,
top-k heaps bounded to K entries, a larger benchmark with repeated JVM forks,
and a graphical shop interface.

## 11. References
1. Robert Sedgewick and Kevin Wayne, Algorithms, 4th ed.
2. Princeton Algorithms library and documentation:
   https://algs4.cs.princeton.edu/code/
3. Data Structures Individual Term Project 2026/2027, Project 3, course brief.
4. AI assistance: ChatGPT helped prepare the initial implementation,
   testing and report draft. Confirm each claim and explain the code in your own
   words according to the instructor's guidance.
