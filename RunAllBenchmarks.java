public class RunAllBenchmarks {
    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("  DATA STRUCTURES PROJECT: FULL BENCHMARK SUITE");
        System.out.println("  Dataset: hotel_bookings.csv (119,390 records)");
        System.out.println("  Sort/Search Key: lead_time (Column index 2)");
        System.out.println("====================================================\n");

        System.out.println("[1/8] Running Bubble Sort...");
        BubbleSort.main(new String[0]);

        System.out.println("\n[2/8] Running Selection Sort...");
        SelectionSort.main(new String[0]);

        System.out.println("\n[3/8] Running Insertion Sort...");
        InsertionSort.main(new String[0]);

        System.out.println("\n[4/8] Running Merge Sort...");
        MergeSort.main(new String[0]);

        System.out.println("\n[5/8] Running Quick Sort...");
        QuickSort.main(new String[0]);

        System.out.println("\n[6/8] Running Heap Sort...");
        HeapSort.main(new String[0]);

        System.out.println("\n[7/8] Running Binary Search...");
        BinarySearch.main(new String[0]);

        System.out.println("\n[8/8] Running Binary Search Tree (BST) Search...");
        BSTSearch.main(new String[0]);

        System.out.println("\nAll 6 sorting programs, 6 sorted CSV files, and 2 search programs completed!");
    }
}
