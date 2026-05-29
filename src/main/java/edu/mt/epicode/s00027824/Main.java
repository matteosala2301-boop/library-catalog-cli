package edu.mt.epicode.s00027824;

import edu.mt.epicode.s00027824.model.LibraryItem;
import edu.mt.epicode.s00027824.repository.CsvCatalogRepository;
import edu.mt.epicode.s00027824.service.CatalogService;
import edu.mt.epicode.s00027824.service.SafeCatalogService;
import edu.mt.epicode.s00027824.service.UserFacingException;

import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    public static void main(String[] args) {
        Logger root = Logger.getLogger("");
        root.setLevel(Level.SEVERE);
        for (java.util.logging.Handler handler : root.getHandlers()) {
            handler.setLevel(Level.SEVERE);
        }

        CatalogService catalogService = new CatalogService();
        CsvCatalogRepository repository = new CsvCatalogRepository();
        SafeCatalogService safeService = new SafeCatalogService(catalogService, repository);
        Scanner scanner = new Scanner(System.in);

        boolean running = true;
        while (running) {
            printMenu();
            String command = scanner.nextLine().trim();
            try {
                switch (command) {
                    case "1" -> addCategory(scanner, safeService);
                    case "2" -> addItem(scanner, safeService);
                    case "3" -> searchItem(scanner, safeService);
                    case "4" -> printCatalog(safeService);
                    case "5" -> saveCatalog(scanner, safeService);
                    case "6" -> loadCatalog(scanner, safeService);
                    case "7" -> printCatalogStats(safeService);
                    case "0" -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (UserFacingException e) {
                System.out.println(e.getMessage());
            }
        }

        scanner.close();
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=== Library Catalog CLI ===");
        System.out.println("1) Add category");
        System.out.println("2) Add item");
        System.out.println("3) Search (TITLE/AUTHOR/YEAR)");
        System.out.println("4) Print catalog");
        System.out.println("5) Save to CSV");
        System.out.println("6) Load from CSV");
        System.out.println("7) Catalog stats by type");
        System.out.println("0) Exit");
        System.out.print("Choose: ");
    }

    private static void addCategory(Scanner scanner, SafeCatalogService safeService) {
        System.out.print("Parent path (use / for root): ");
        String path = scanner.nextLine();
        System.out.print("New category name: ");
        String name = scanner.nextLine();
        safeService.addCategory(path, name);
        System.out.println("Category added.");
    }

    private static void addItem(Scanner scanner, SafeCatalogService safeService) {
        System.out.print("Category path: ");
        String path = scanner.nextLine();
        System.out.print("Type (PAPER/EBOOK/AUDIOBOOK): ");
        String type = scanner.nextLine();
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Author: ");
        String author = scanner.nextLine();
        System.out.print("Year: ");
        String year = scanner.nextLine();
        System.out.print("Specific value (pages/format/minutes): ");
        String specific = scanner.nextLine();
        safeService.addItem(path, type, title, author, year, specific);
        System.out.println("Item added.");
    }

    private static void searchItem(Scanner scanner, SafeCatalogService safeService) {
        System.out.print("Strategy (TITLE/AUTHOR/YEAR): ");
        String strategy = scanner.nextLine();
        System.out.print("Search text: ");
        String query = scanner.nextLine();
        List<LibraryItem> items = safeService.search(strategy, query);
        if (items.isEmpty()) {
            System.out.println("No results.");
            return;
        }
        for (LibraryItem item : items) {
            System.out.println("- " + item.describe());
        }
    }

    private static void printCatalog(SafeCatalogService safeService) {
        safeService.printCatalog((depth, component) -> {
            String indent = "  ".repeat(depth);
            if (component.isCategory()) {
                System.out.println(indent + "[Category] " + component.getName());
            } else {
                LibraryItem item = (LibraryItem) component;
                System.out.println(indent + "[Item] " + item.describe());
            }
        });
    }

    private static void printCatalogStats(SafeCatalogService safeService) {
        Map<String, Long> stats = safeService.countItemsByType();
        if (stats.isEmpty()) {
            System.out.println("No items in catalog.");
            return;
        }
        stats.forEach((type, count) ->
                System.out.println(type + ": " + count));
    }

    private static void saveCatalog(Scanner scanner, SafeCatalogService safeService) {
        System.out.print("CSV file path: ");
        safeService.saveCatalog(scanner.nextLine());
        System.out.println("Catalog saved.");
    }

    private static void loadCatalog(Scanner scanner, SafeCatalogService safeService) {
        System.out.print("CSV file path: ");
        safeService.loadCatalog(scanner.nextLine());
        System.out.println("Catalog loaded.");
    }
}
