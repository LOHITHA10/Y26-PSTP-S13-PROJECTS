# 🌫️ AirWatch: City AQI Monitor

> **Breathe easy. Compute faster.**

AirWatch is a Java-based city air quality monitoring engine. It ingests pollutant readings from multiple monitoring stations, computes the **Air Quality Index (AQI)** using the standard **CPCB (Central Pollution Control Board)** categories, and answers analytical queries efficiently.

Every feature is implemented twice, as a **brute-force** solution and an **optimized** one, and the two are compared on running time and memory as the data grows.

**Course:** Data Structures and Algorithms – 1 (26SC1203E)
**University:** K L Deemed to be University, Department of Computer Science and Engineering – 1
**Semester:** 2026–27 Even Sem

---

## 📌 Problem Statement

Air pollution is a growing concern in Indian cities. Monitoring stations continuously generate large volumes of readings (PM2.5, PM10, NO₂, SO₂, CO, O₃). Processing this data slowly or inefficiently delays public alerts and analysis. AirWatch shows how choosing the right data structure and algorithm keeps such a system fast as the data volume grows.

---

## 🎨 AQI Categories (CPCB)

| AQI Range | Category |
|-----------|----------|
| 0 – 50 | 🟢 Good |
| 51 – 100 | 🟩 Satisfactory |
| 101 – 200 | 🟨 Moderate |
| 201 – 300 | 🟧 Poor |
| 301 – 400 | 🟥 Very Poor |
| 401 – 500 | ⬛ Severe |

---

## ✨ Features by Course Module

| Module | Topic | AirWatch Feature |
|--------|-------|------------------|
| 1 | Complexity Analysis | Benchmark module comparing brute-force and optimized versions on different input sizes |
| 2 | Recursion & Backtracking | Recursive aggregation of readings; backtracking for sensor-coverage / station selection; memoization |
| 3 | Arrays, Strings & Patterns | **Sliding window:** moving average AQI. **Prefix sums:** range-average queries in O(1). **Two pointers:** station pairs by AQI gap. **HashMap:** category counts. **Strings:** log-line parsing |
| 4 | Searching | Station lookup; first/last occurrence; lower bound for "first reading above a threshold"; binary search on the answer |
| 5 | Sorting | Rank stations by AQI using merge sort, quick sort and counting sort; comparators for multi-key sorting; k-th most polluted station |
| 6 | Linked Lists, Stacks, Queues, Deques | Reading history, alert queue, undo stack, monotonic stack, and sliding-window maximum AQI using a monotonic deque |

---

## 🗂️ Project Structure

```
AirWatch/
├── src/                       # All .java files
│   ├── Main.java              # Console menu that ties all modules together
│   ├── model/                 # Reading, Station, AqiCalculator (CPCB AQI)
│   ├── data/                  # DataGenerator (stations + readings)
│   ├── analysis/              # MovingAverage, PrefixSum, TwoPointers, CategoryCounter,
│   │                          # LogParser, SlidingWindowMax, NextWorseAqi
│   ├── search/                # BinarySearch (variants + search on the answer)
│   ├── sort/                  # BubbleSort, MergeSort, QuickSort, CountingSort,
│   │                          # StationRanking, IntervalMerger
│   ├── structures/            # IntStack, IntDeque, CircularQueue, SinglyLinkedList, LinkedQueue
│   ├── recursion/             # Recursion, CoverageSelector (backtracking)
│   └── benchmark/             # Benchmark (brute vs optimized), SelfTest
├── bin/                       # All compiled .class files
├── doc/                       # Project abstract (AirWatch_Abstract.docx)
└── README.md
```

## 🏗️ Architecture (Flow)

```
Data Generator / CSV Loader  →  Reading, Station (model)
                                      │
                              Main (console menu)
                                      │
      ┌──────────┬──────────┬─────────┴──┬────────────┐
   analysis    search      sort       structures   recursion
      └──────────┴──────────┴────────────┴────────────┘
                              │
                  Benchmark (brute force vs optimized)
                              │
                     Results table on console
```

Data is created as `Reading` objects, the menu calls a feature module, every module has a brute-force and an optimized version, and the benchmark module times both and prints the comparison.

---

## 🚀 Getting Started

### Prerequisites
- JDK 17 or later
- Git

### Clone, compile and run

```bash
git clone https://github.com/LOHITHA10/Y26-PSTP-S13-PROJECTS.git
cd Y26-PSTP-S13-PROJECTS
javac -d bin $(find src -name "*.java")
java -cp bin Main
```

On Windows PowerShell, compile with:

```powershell
javac -d bin (Get-ChildItem -Recurse -Filter *.java src).FullName
```

---

## ⏱️ Complexity Overview

| Task | Brute Force | Optimized |
|------|-------------|-----------|
| Moving average over k readings | O(n·k) | **O(n)** sliding window |
| Average between two timestamps | O(n) per query | **O(1)** per query with prefix sums |
| Station pair with given AQI gap | O(n²) | **O(n)** two pointers on sorted data |
| Find a station / reading | O(n) linear search | **O(log n)** binary search |
| Sliding-window maximum AQI | O(n·k) | **O(n)** monotonic deque |
| Rank stations by AQI | O(n²) elementary sorts | **O(n log n)** merge / quick sort, O(n + k) counting sort |

Measured timings for different input sizes are in the benchmark output.

---

## 📊 Sample Benchmark Output

Menu option **17** times each brute-force and optimized version (times in ms; they vary from machine to machine):

```
Feature                                n    Brute (ms) Optimized (ms)   Speed-up
Moving average (k=500)            100000        17.823         0.793      22.5x
Range average (2000 queries)      100000         5.102         0.565       9.0x
Window maximum (k=500)            100000        38.206         2.340      16.3x
Search (5000 lookups)             100000        45.771         0.344     133.0x
Sort: bubble vs merge              20000       516.935         1.668     309.9x
Sort: bubble vs counting           20000       525.060         0.077    6803.3x
```

Menu option **18** runs a self-test that checks every optimized algorithm against its brute-force version, including edge cases (empty input, one element, duplicates).

---

## 🧪 Testing

Edge cases covered: empty data, a single reading, duplicate values, all-equal values and boundary AQI values (0, 50, 500).

---

## 🔭 Future Scope

- Trees, heaps and hash tables for faster top-k queries (DSA-2)
- Graph-based pollution spread across city zones
- Live data feed from public air-quality APIs
- GUI dashboard with charts

---

## 👥 Team

| Name | Roll Number |
|------|-------------|
| Lohitha Vemuluri | 2620080007 |
| Mounika Vaishnavi | 2620030544 |

**Section:** 13  **Faculty:** Rakesh K

---

## 📚 References

- Michael T. Goodrich, Roberto Tamassia and Michael H. Goldwasser, *Data Structures and Algorithms in Java*, 6th Edition, Wiley
- Mark Allen Weiss, *Data Structures and Algorithm Analysis in Java*, 3rd Edition, Pearson
- Herbert Schildt, *Java: The Complete Reference*, 13th Edition, McGraw-Hill
- Central Pollution Control Board (CPCB), National Air Quality Index
