import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import java.io.File;

public class BinarySearch {

    static class BookingRecord {
        int leadTime;
        String line;

        BookingRecord(int leadTime, String line) {
            this.leadTime = leadTime;
            this.line = line;
        }
    }

    static class Dataset {
        String header;
        BookingRecord[] records;

        Dataset(String header, BookingRecord[] records) {
            this.header = header;
            this.records = records;
        }
    }

    private static Dataset loadDataset(String inputFile) throws IOException {
        BufferedReader reader = new BufferedReader(
            new InputStreamReader(new FileInputStream(inputFile), StandardCharsets.UTF_8)
        );
        String header = reader.readLine();
        if (header == null) {
            reader.close();
            throw new IOException("CSV file is empty: " + inputFile);
        }

        List<BookingRecord> list = new ArrayList<>(120000);
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            int leadTime = extractLeadTime(line);
            list.add(new BookingRecord(leadTime, line));
        }
        reader.close();
        return new Dataset(header, list.toArray(new BookingRecord[0]));
    }

    private static void writeDataset(String outputFile, String header, BookingRecord[] records) throws IOException {
        BufferedWriter writer = new BufferedWriter(
            new OutputStreamWriter(new FileOutputStream(outputFile), StandardCharsets.UTF_8)
        );
        writer.write(header);
        writer.newLine();
        for (BookingRecord rec : records) {
            writer.write(rec.line);
            writer.newLine();
        }
        writer.close();
    }

    // Safely extracts column index 2 (lead_time) even if other columns contain commas inside quotes
    private static int extractLeadTime(String line) {
        int colIndex = 0;
        boolean inQuotes = false;
        StringBuilder current = new StringBuilder();

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                inQuotes = !inQuotes;
            } else if (ch == ',' && !inQuotes) {
                if (colIndex == 2) {
                    return Integer.parseInt(current.toString().trim());
                }
                colIndex++;
                current.setLength(0);
            } else {
                if (colIndex == 2) {
                    current.append(ch);
                }
            }
        }
        return Integer.parseInt(current.toString().trim());
    }

    // Returns first index where arr[idx].leadTime == target, or -1 if not found
    public static int binarySearchFirst(BookingRecord[] arr, int target) {
        int low = 0;
        int high = arr.length - 1;
        int result = -1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (arr[mid].leadTime == target) {
                result = mid;
                high = mid - 1; // Keep searching left for first occurrence
            } else if (arr[mid].leadTime < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return result;
    }

    // Returns last index where arr[idx].leadTime == target, or -1 if not found
    public static int binarySearchLast(BookingRecord[] arr, int target) {
        int low = 0;
        int high = arr.length - 1;
        int result = -1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (arr[mid].leadTime == target) {
                result = mid;
                low = mid + 1; // Keep searching right for last occurrence
            } else if (arr[mid].leadTime < target) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return result;
    }

    private static String findAvailableSortedFile() {
        String[] candidates = {
            "sorted_merge.csv",
            "sorted_quick.csv",
            "sorted_heap.csv",
            "sorted_insertion.csv",
            "sorted_selection.csv",
            "sorted_bubble.csv"
        };
        for (String name : candidates) {
            if (new File(name).exists()) {
                return name;
            }
        }
        return null;
    }

    public static void main(String[] args) {
        String sortedFile = findAvailableSortedFile();
        if (sortedFile == null) {
            System.out.println("Error: No sorted CSV file found. Run MergeSort (or any sorting program) first.");
            return;
        }

        int[] targets;
        if (args.length > 0) {
            targets = new int[args.length];
            for (int i = 0; i < args.length; i++) {
                targets[i] = Integer.parseInt(args[i]);
            }
        } else {
            targets = new int[] { 0, 100, 342, 999 };
        }

        try {
            // Project requirement: Record total time including reading the sorted file
            long totalStart = System.nanoTime();
            Dataset data = loadDataset(sortedFile);
            long afterRead = System.nanoTime();

            BookingRecord[] records = data.records;
            double readMs = (afterRead - totalStart) / 1_000_000.0;

            System.out.println("========================================");
            System.out.println("Binary Search on Sorted Dataset");
            System.out.println("Input File        : " + sortedFile);
            System.out.println("Total Records     : " + records.length);
            System.out.printf("File Read Time    : %.3f ms%n", readMs);
            System.out.println("----------------------------------------");

            for (int target : targets) {
                long searchStart = System.nanoTime();
                int firstIdx = binarySearchFirst(records, target);
                int lastIdx = (firstIdx != -1) ? binarySearchLast(records, target) : -1;
                long searchEnd = System.nanoTime();

                long searchNs = searchEnd - searchStart;
                double searchMs = searchNs / 1_000_000.0;
                double totalWithReadMs = readMs + searchMs;

                if (firstIdx != -1) {
                    int count = lastIdx - firstIdx + 1;
                    System.out.printf("Target lead_time = %-4d -> FOUND (count = %d, index range = [%d..%d])%n",
                        target, count, firstIdx, lastIdx);
                } else {
                    System.out.printf("Target lead_time = %-4d -> NOT FOUND%n", target);
                }
                System.out.printf("   Pure Search Time          : %d ns (%.4f ms)%n", searchNs, searchMs);
                System.out.printf("   Total Time (Read + Search): %.3f ms%n", totalWithReadMs);
            }
            System.out.println("========================================");
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }
}
