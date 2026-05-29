package edu.mt.epicode.s00027824.service;

import edu.mt.epicode.s00027824.factory.LibraryItemFactory;
import edu.mt.epicode.s00027824.iterator.DepthFirstCatalogIterator;
import edu.mt.epicode.s00027824.model.CatalogComponent;
import edu.mt.epicode.s00027824.model.Category;
import edu.mt.epicode.s00027824.model.LibraryItem;
import edu.mt.epicode.s00027824.strategy.SearchStrategies;
import edu.mt.epicode.s00027824.strategy.SearchStrategy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Spliterators;
import java.util.function.BiConsumer;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class CatalogService {
    private static final Logger LOGGER = Logger.getLogger(CatalogService.class.getName());

    private final Category root;
    private final LibraryItemFactory factory;

    public CatalogService() {
        this.root = new Category("ROOT");
        this.factory = new LibraryItemFactory();
    }

    public Category getRoot() {
        return root;
    }

    public void clear() {
        List<CatalogComponent> snapshot = new ArrayList<>(root.getChildren());
        for (CatalogComponent component : snapshot) {
            root.remove(component);
        }
    }

    public void addCategory(String parentPath, String categoryName) {
        Category parent = resolveCategory(parentPath);
        String normalizedName = categoryName.trim();
        boolean exists = parent.getChildren().stream()
                .filter(CatalogComponent::isCategory)
                .anyMatch(child -> child.getName().equalsIgnoreCase(normalizedName));
        if (exists) {
            throw new CatalogException("Category already exists: " + categoryName);
        }
        parent.add(new Category(normalizedName));
        LOGGER.info("Category added: " + categoryName + " under " + parentPath);
    }

    public void ensureCategoryPath(String path) {
        if (path == null || path.isBlank() || "/".equals(path.trim())) {
            return;
        }
        String[] segments = Arrays.stream(path.split("/"))
                .map(String::trim)
                .filter(segment -> !segment.isBlank())
                .toArray(String[]::new);
        Category current = root;
        for (String segment : segments) {
            Category next = current.getChildren().stream()
                    .filter(CatalogComponent::isCategory)
                    .map(component -> (Category) component)
                    .filter(category -> category.getName().equalsIgnoreCase(segment))
                    .findFirst()
                    .orElse(null);
            if (next == null) {
                next = new Category(segment);
                current.add(next);
            }
            current = next;
        }
    }

    public void addItem(String categoryPath, String type, String title, String author, int year, String specificValue) {
        Category category = resolveCategory(categoryPath);
        LibraryItem item = factory.create(type, title, author, year, specificValue);
        category.add(item);
        LOGGER.info("Item added: " + title + " in " + categoryPath);
    }

    public List<LibraryItem> search(String strategyKey, String query) {
        SearchStrategy strategy = SearchStrategies.resolve(strategyKey);
        String sanitized = sanitize(query);
        return streamItems()
                .filter(item -> strategy.matches(item, sanitized))
                .collect(Collectors.toList());
    }

    public Map<String, Long> countItemsByType() {
        return streamItems()
                .collect(Collectors.groupingBy(LibraryItem::getType, Collectors.counting()));
    }

    /**
     * Visits the catalog tree depth-first, skipping the internal ROOT node.
     * Depth 0 corresponds to top-level categories/items.
     */
    public void visitDepthFirst(BiConsumer<Integer, CatalogComponent> visitor) {
        for (CatalogComponent child : root.getChildren()) {
            visitDepthFirst(child, 0, visitor);
        }
    }

    private void visitDepthFirst(CatalogComponent node, int depth, BiConsumer<Integer, CatalogComponent> visitor) {
        visitor.accept(depth, node);
        if (node.isCategory()) {
            for (CatalogComponent child : node.getChildren()) {
                visitDepthFirst(child, depth + 1, visitor);
            }
        }
    }

    public Category resolveCategory(String path) {
        if (path == null || path.isBlank() || "/".equals(path.trim())) {
            return root;
        }
        String[] segments = Arrays.stream(path.split("/"))
                .map(String::trim)
                .filter(segment -> !segment.isBlank())
                .toArray(String[]::new);

        Category current = root;
        for (String segment : segments) {
            CatalogComponent match = current.getChildren().stream()
                    .filter(CatalogComponent::isCategory)
                    .filter(child -> child.getName().equalsIgnoreCase(segment))
                    .findFirst()
                    .orElseThrow(() -> new CatalogException("Category not found: " + path));
            current = (Category) match;
        }
        return current;
    }

    public String sanitize(String input) {
        if (input == null) {
            throw new CatalogException("Input cannot be null");
        }
        String trimmed = input.trim();
        if (trimmed.isBlank()) {
            throw new CatalogException("Input cannot be blank");
        }
        if (trimmed.contains("\n") || trimmed.contains("\r")) {
            throw new CatalogException("Input contains illegal line breaks");
        }
        return trimmed;
    }

    public String sanitizePath(String input) {
        String trimmed = sanitize(input);
        if (trimmed.contains("..") || trimmed.contains("\\")) {
            throw new CatalogException("Path contains illegal characters");
        }
        return trimmed;
    }

    private Stream<LibraryItem> streamItems() {
        return streamComponents()
                .filter(LibraryItem.class::isInstance)
                .map(LibraryItem.class::cast);
    }

    private Stream<CatalogComponent> streamComponents() {
        DepthFirstCatalogIterator iterator = new DepthFirstCatalogIterator(root);
        return StreamSupport.stream(
                Spliterators.spliteratorUnknownSize(iterator, 0),
                false
        );
    }
}
