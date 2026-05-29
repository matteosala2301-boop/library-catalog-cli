package edu.mt.epicode.s00027824.repository;

import edu.mt.epicode.s00027824.model.CatalogComponent;
import edu.mt.epicode.s00027824.model.LibraryItem;
import edu.mt.epicode.s00027824.service.CatalogException;
import edu.mt.epicode.s00027824.service.CatalogService;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class CsvCatalogRepository implements CatalogRepository {
    private static final Logger LOGGER = Logger.getLogger(CsvCatalogRepository.class.getName());
    private static final String HEADER = "type,title,author,year,specificValue,categoryPath";

    public void save(CatalogService service, Path filePath) {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write(HEADER);
            writer.newLine();
            writeNode(writer, service.getRoot(), "");
            LOGGER.info("Catalog saved to " + filePath);
        } catch (IOException e) {
            throw new CatalogException("Failed to save catalog", e);
        }
    }

    public void load(CatalogService service, Path filePath) {
        service.clear();
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line = reader.readLine();
            if (line == null || !line.equals(HEADER)) {
                throw new CatalogException("Invalid CSV header");
            }
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] tokens = parseCsvLine(line);
                if (tokens.length != 6) {
                    throw new CatalogException("Invalid CSV row: expected 6 fields");
                }
                String type = service.sanitize(tokens[0]);
                String title = service.sanitize(tokens[1]);
                String author = service.sanitize(tokens[2]);
                int year = parseNonNegativeInt(tokens[3], "year");
                String specificValue = service.sanitize(tokens[4]);
                String rawPath = tokens[5].trim();
                String path = rawPath.isBlank() ? "/" : service.sanitizePath(rawPath);
                service.ensureCategoryPath(path.equals("/") ? "" : path);
                service.addItem(path, type, title, author, year, specificValue);
            }
            LOGGER.info("Catalog loaded from " + filePath);
        } catch (IOException e) {
            throw new CatalogException("Failed to load catalog", e);
        }
    }

    private void writeNode(BufferedWriter writer, CatalogComponent node, String currentPath) throws IOException {
        if (node instanceof LibraryItem item) {
            writer.write(String.join(",",
                    item.getType(),
                    escapeCsv(item.getTitle()),
                    escapeCsv(item.getAuthor()),
                    String.valueOf(item.getYear()),
                    escapeCsv(item.getSpecificValue()),
                    escapeCsv(currentPath)));
            writer.newLine();
            return;
        }

        for (CatalogComponent child : node.getChildren()) {
            String childPath = currentPath;
            if (child.isCategory()) {
                childPath = currentPath.isBlank() ? child.getName() : currentPath + "/" + child.getName();
            }
            writeNode(writer, child, childPath);
        }
    }

    static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.indexOf(',') >= 0 || value.indexOf('"') >= 0;
        if (!needsQuotes) {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    static String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        if (inQuotes) {
            throw new CatalogException("Invalid CSV row: unclosed quote");
        }

        fields.add(current.toString());
        return fields.toArray(String[]::new);
    }

    private int parseNonNegativeInt(String value, String fieldName) {
        int parsed;
        try {
            parsed = Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new CatalogException("Invalid " + fieldName + " in CSV row");
        }
        if (parsed < 0) {
            throw new CatalogException("Invalid " + fieldName + " in CSV row: must not be negative");
        }
        return parsed;
    }
}
