package edu.mt.epicode.s00027824.service;

import edu.mt.epicode.s00027824.model.CatalogComponent;
import edu.mt.epicode.s00027824.model.LibraryItem;
import edu.mt.epicode.s00027824.repository.CatalogRepository;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SafeCatalogService {
    private static final Logger LOGGER = Logger.getLogger(SafeCatalogService.class.getName());

    private final CatalogService delegate;
    private final CatalogRepository repository;

    public SafeCatalogService(CatalogService delegate, CatalogRepository repository) {
        this.delegate = delegate;
        this.repository = repository;
    }

    public void addCategory(String parentPath, String categoryName) {
        execute(() -> {
            delegate.addCategory(delegate.sanitizePath(parentPath), delegate.sanitize(categoryName));
            return null;
        }, "Unable to add category");
    }

    public void addItem(String categoryPath, String type, String title, String author, String yearValue, String specificValue) {
        execute(() -> {
            delegate.addItem(
                    delegate.sanitizePath(categoryPath),
                    delegate.sanitize(type),
                    delegate.sanitize(title),
                    delegate.sanitize(author),
                    parseYear(yearValue),
                    delegate.sanitize(specificValue)
            );
            return null;
        }, "Unable to add item");
    }

    public List<LibraryItem> search(String strategyKey, String query) {
        return execute(() -> delegate.search(strategyKey, query), "Unable to execute search");
    }

    public Map<String, Long> countItemsByType() {
        return execute(() -> delegate.countItemsByType(), "Unable to compute catalog stats");
    }

    public void printCatalog(BiConsumer<Integer, CatalogComponent> visitor) {
        execute(() -> {
            delegate.visitDepthFirst(visitor);
            return null;
        }, "Unable to print catalog");
    }

    public void saveCatalog(String filePath) {
        execute(() -> {
            Path path = Path.of(delegate.sanitizePath(filePath));
            repository.save(delegate, path);
            return null;
        }, "Unable to save catalog");
    }

    public void loadCatalog(String filePath) {
        execute(() -> {
            Path path = Path.of(delegate.sanitizePath(filePath));
            repository.load(delegate, path);
            return null;
        }, "Unable to load catalog");
    }

    private int parseYear(String yearValue) {
        try {
            int year = Integer.parseInt(delegate.sanitize(yearValue));
            if (year < 0) {
                throw new CatalogException("Year must not be negative");
            }
            return year;
        } catch (NumberFormatException e) {
            throw new CatalogException("Year must be a valid integer");
        }
    }

    private <T> T execute(Supplier<T> action, String userMessage) {
        try {
            return action.get();
        } catch (CatalogException | IllegalArgumentException e) {
            LOGGER.log(Level.WARNING, "Operation blocked: {0}", e.getMessage());
            throw new UserFacingException(userMessage + ". Check your input.");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected internal error", e);
            throw new UserFacingException("An internal error occurred. Please try again.");
        }
    }
}
