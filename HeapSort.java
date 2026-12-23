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

public class HeapSort {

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
        String outputFile = "sorted_heap.csv";

        try {
            Dataset data = loadDataset(inputFile);
            BookingRecord[] records = data.records;
            System.out.println("Loaded records: " + records.length);
            long startTime = System.nanoTime();
            heapSort(records);
            long endTime = System.nanoTime();

            double durationMs = (endTime - startTime) / 1_000_000.0;
            double durationSec = durationMs / 1000.0;

            writeDataset(outputFile, data.header, records);

            System.out.println("----------------------------------------");
            System.out.println("Algorithm   : Heap Sort");
            System.out.printf("Time Taken  : %.2f ms (%.3f seconds)%n", durationMs, durationSec);
            System.out.println("First lead_time (min): " + records[0].leadTime);
            System.out.println("Last  lead_time (max): " + records[records.length - 1].leadTime);
            System.out.println("Saved to    : " + outputFile);
            System.out.println("----------------------------------------");
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }

    // Heap Sort: O(n log n) guaranteed best/average/worst, O(1) auxiliary space
    public static void heapSort(BookingRecord[] arr) {
        int n = arr.length;

        // Build Max-Heap in O(n)
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(arr, n, i);
        }

        // Extract elements one by one from the heap
        for (int i = n - 1; i > 0; i--) {
            BookingRecord temp = arr[0];
            arr[0] = arr[i];
            arr[i] = temp;

            heapify(arr, i, 0);
        }
    }

    private static void heapify(BookingRecord[] arr, int heapSize, int rootIndex) {
        int largest = rootIndex;
        int left = 2 * rootIndex + 1;
        int right = 2 * rootIndex + 2;

        if (left < heapSize && arr[left].leadTime > arr[largest].leadTime) {
            largest = left;
        }
        if (right < heapSize && arr[right].leadTime > arr[largest].leadTime) {
            largest = right;
        }
        if (largest != rootIndex) {
            BookingRecord swap = arr[rootIndex];
            arr[rootIndex] = arr[largest];
            arr[largest] = swap;

            heapify(arr, heapSize, largest);
        }
    }

}
