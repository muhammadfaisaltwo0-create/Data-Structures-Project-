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

public class QuickSort {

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

    public static void main(String[] args) {
        String inputFile = "hotel_bookings.csv";
        String outputFile = "sorted_quick.csv";

        try {
            Dataset data = loadDataset(inputFile);
            BookingRecord[] records = data.records;
            System.out.println("Loaded records: " + records.length);
            long startTime = System.nanoTime();
            quickSort(records);
            long endTime = System.nanoTime();

            double durationMs = (endTime - startTime) / 1_000_000.0;
            double durationSec = durationMs / 1000.0;

            writeDataset(outputFile, data.header, records);

            System.out.println("----------------------------------------");
            System.out.println("Algorithm   : Quick Sort");
            System.out.printf("Time Taken  : %.2f ms (%.3f seconds)%n", durationMs, durationSec);
            System.out.println("First lead_time (min): " + records[0].leadTime);
            System.out.println("Last  lead_time (max): " + records[records.length - 1].leadTime);
            System.out.println("Saved to    : " + outputFile);
            System.out.println("----------------------------------------");
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }

    // Quick Sort (Median-of-Three + Hoare Partition): O(n log n) average, handles duplicates cleanly
    public static void quickSort(BookingRecord[] arr) {
        if (arr.length <= 1) return;
        quickSortRecursive(arr, 0, arr.length - 1);
    }

    private static void quickSortRecursive(BookingRecord[] arr, int low, int high) {
        while (low < high) {
            int p = hoarePartition(arr, low, high);
            // Tail-recursion elimination on smaller partition to guarantee O(log n) stack depth
            if (p - low < high - p) {
                quickSortRecursive(arr, low, p);
                low = p + 1;
            } else {
                quickSortRecursive(arr, p + 1, high);
                high = p;
            }
        }
    }

    private static int hoarePartition(BookingRecord[] arr, int low, int high) {
        int mid = low + (high - low) / 2;
        // Median-of-three pivot selection
        if (arr[mid].leadTime < arr[low].leadTime) swap(arr, low, mid);
        if (arr[high].leadTime < arr[low].leadTime) swap(arr, low, high);
        if (arr[mid].leadTime < arr[high].leadTime) swap(arr, mid, high);
        int pivot = arr[high].leadTime;

        int i = low - 1;
        int j = high + 1;
        while (true) {
            do {
                i++;
            } while (arr[i].leadTime < pivot);

            do {
                j--;
            } while (arr[j].leadTime > pivot);

            if (i >= j) {
                return j;
            }
            swap(arr, i, j);
        }
    }

    private static void swap(BookingRecord[] arr, int i, int j) {
        BookingRecord temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

}
