package com.miniledger;

import com.miniledger.application.CsvLedgerApplication;
import com.miniledger.fx.FixedExchangeRateProvider;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;

public final class Main {
    private static final Path INPUT_DIRECTORY = Path.of("input");

    private Main() {
    }

    public static void main(String[] args) throws Exception {
        CsvLedgerApplication application = new CsvLedgerApplication(new FixedExchangeRateProvider());
        Path inputFile = args.length > 0 ? Path.of(args[0]) : promptForInputFile();

        String report = application.run(inputFile);
        System.out.println(report);
    }

    private static Path promptForInputFile() {
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                List<Path> inputFiles = listInputFiles();
                System.out.println("Available input files in the input directory: " + inputFiles.size());
                for (int i = 0; i < inputFiles.size(); i++) {
                    System.out.println((i + 1) + " - " + inputFiles.get(i).getFileName());
                }
                System.out.println("Enter the file number, type V for a custom path, or 0 to exit.");
                System.out.print("Your choice: ");

                String choice = scanner.nextLine().trim();
                if ("0".equals(choice)) {
                    System.out.println("Program terminated.");
                    System.exit(0);
                }

                if ("V".equalsIgnoreCase(choice)) {
                    System.out.print("Enter the path to the CSV file: ");
                    String customPath = scanner.nextLine().trim();
                    Path path = Path.of(customPath);
                    if (Files.exists(path) && Files.isRegularFile(path)) {
                        return path;
                    }
                    System.out.println("File not found: " + path);
                    System.out.println("Please choose a sample file or another file again.");
                    System.out.println();
                    continue;
                }

                try {
                    int selectedIndex = Integer.parseInt(choice);
                    if (selectedIndex >= 1 && selectedIndex <= inputFiles.size()) {
                        return inputFiles.get(selectedIndex - 1);
                    }
                    System.out.println("Invalid file index. Please try again.");
                } catch (NumberFormatException ex) {
                    System.out.println("Invalid choice. Please try again.");
                }
                System.out.println();
            }
        }
    }

    private static List<Path> listInputFiles() {
        if (!Files.exists(INPUT_DIRECTORY)) {
            return List.of();
        }

        try (Stream<Path> files = Files.list(INPUT_DIRECTORY)) {
            return files
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase().endsWith(".csv"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .toList();
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to read the contents of the input directory.", ex);
        }
    }
}
