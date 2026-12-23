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

public class BSTSearch {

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

    static class BSTNode {
        int leadTime;
        List<BookingRecord> matchingRecords;
        BSTNode left;
        BSTNode right;

        BSTNode(BookingRecord record) {
            this.leadTime = record.leadTime;
            this.matchingRecords = new ArrayList<>();
            this.matchingRecords.add(record);
        }
    }

    static class BookingBST {
        private BSTNode root;
        private int uniqueKeys = 0;

        // Iterative insertion avoids recursion depth issues and groups duplicate lead_times cleanly
        public void insert(BookingRecord record) {
            if (root == null) {
                root = new BSTNode(record);
                uniqueKeys++;
                return;
            }

            BSTNode current = root;
            while (true) {
                if (record.leadTime == current.leadTime) {
                    current.matchingRecords.add(record);
                    return;
                } else if (record.leadTime < current.leadTime) {
                    if (current.left == null) {
                        current.left = new BSTNode(record);
                        uniqueKeys++;
                        return;
                    }
                    current = current.left;
                } else {
                    if (current.right == null) {
                        current.right = new BSTNode(record);
                        uniqueKeys++;
                        return;
                    }
                    current = current.right;
                }
            }
        }

        public BSTNode search(int targetLeadTime) {
            BSTNode current = root;
            while (current != null) {
                if (targetLeadTime == current.leadTime) {
                    return current;
                } else if (targetLeadTime < current.leadTime) {
                    current = current.left;
                } else {
                    current = current.right;
                }
            }
            return null;
        }

        public int getUniqueKeys() {
            return uniqueKeys;
        }

        public int getHeight() {
            return computeHeight(root);
        }

        private int computeHeight(BSTNode node) {
            if (node == null) return 0;
            return 1 + Math.max(computeHeight(node.left), computeHeight(node.right));
        }
    }

    public static void main(String[] args) {
        String inputFile = "hotel_bookings.csv";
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
            long readStart = System.nanoTime();
            Dataset data = loadDataset(inputFile);
            long readEnd = System.nanoTime();
            double readMs = (readEnd - readStart) / 1_000_000.0;

            BookingBST bst = new BookingBST();
            long buildStart = System.nanoTime();
            for (BookingRecord rec : data.records) {
                bst.insert(rec);
            }
            long buildEnd = System.nanoTime();
            double buildMs = (buildEnd - buildStart) / 1_000_000.0;

            System.out.println("========================================");
            System.out.println("Binary Search Tree (BST) Search");
            System.out.println("Input File        : " + inputFile);
            System.out.println("Records Inserted  : " + data.records.length);
            System.out.println("Unique BST Nodes  : " + bst.getUniqueKeys());
            System.out.println("BST Tree Height   : " + bst.getHeight());
            System.out.printf("File Read Time    : %.3f ms%n", readMs);
            System.out.printf("BST Build Time    : %.3f ms%n", buildMs);
            System.out.println("----------------------------------------");

            for (int target : targets) {
                long searchStart = System.nanoTime();
                BSTNode found = bst.search(target);
                long searchEnd = System.nanoTime();

                long searchNs = searchEnd - searchStart;
                double searchMs = searchNs / 1_000_000.0;

                if (found != null) {
                    System.out.printf("Target lead_time = %-4d -> FOUND (%d matching bookings)%n",
                        target, found.matchingRecords.size());
                } else {
                    System.out.printf("Target lead_time = %-4d -> NOT FOUND%n", target);
                }
                System.out.printf("   BST Search Time : %d ns (%.4f ms)%n", searchNs, searchMs);
            }
            System.out.println("========================================");
        } catch (IOException e) {
            System.out.println("File error: " + e.getMessage());
        }
    }
}
