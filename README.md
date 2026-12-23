# Data Structures Project: Sorting and Searching on a Large Dataset

## 1. Dataset Details
- **Dataset File:** `hotel_bookings.csv` (Kaggle — Hotel Booking Demand Dataset)
- **Total Records (Rows):** 119,390 (plus 1 header row)
- **Total Columns:** 32
- **Numeric Sort & Search Column:** `lead_time` (Column index `2`, integer days between booking date and arrival date, range `0` to `737`, 0 missing values)

## 2. Project Files
| File Name | Purpose | Output / Key Metric |
| :--- | :--- | :--- |
| `hotel_bookings.csv` | Input Kaggle dataset (119,390 rows, 32 columns) | Input dataset |
| `BubbleSort.java` | Bubble Sort with early-exit optimization | `sorted_bubble.csv` |
| `SelectionSort.java` | Selection Sort ($O(n^2)$ comparisons, $O(n)$ swaps) | `sorted_selection.csv` |
| `InsertionSort.java` | Insertion Sort (stable, adaptive $O(n^2)$) | `sorted_insertion.csv` |
| `MergeSort.java` | Merge Sort (divide-and-conquer, guaranteed $O(n \log n)$) | `sorted_merge.csv` |
| `QuickSort.java` | Quick Sort (median-of-three + Hoare partition) | `sorted_quick.csv` |
| `HeapSort.java` | Heap Sort (in-place max-heap, $O(n \log n)$) | `sorted_heap.csv` |
| `BinarySearch.java` | Binary Search on sorted CSV (records read + search time) | First/last match & count |
| `BSTSearch.java` | Custom Binary Search Tree built from `hotel_bookings.csv` | Tree build + search time |
| `RunAllBenchmarks.java` | Master runner executing all 6 sorts and 2 searches | Full console summary |
| `Project_Report.docx` | Formatted project report with tables & observations | Ready for submission |

## 3. How to Compile & Run (Windows PowerShell / VS Code Terminal)
Open a terminal inside the `DS_Project_Hotel_Bookings` folder:

### Compile all programs at once:
```powershell
javac *.java
```

### Run individual programs:
```powershell
java BubbleSort
java SelectionSort
java InsertionSort
java MergeSort
java QuickSort
java HeapSort
java BinarySearch
java BSTSearch
```

### Search for custom `lead_time` values via command-line arguments:
```powershell
java BinarySearch 0 100 250 999
java BSTSearch 0 100 250 999
```

### Run the entire benchmark suite in one command:
```powershell
java RunAllBenchmarks
```
