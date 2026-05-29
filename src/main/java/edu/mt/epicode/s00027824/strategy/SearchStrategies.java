package edu.mt.epicode.s00027824.strategy;

import edu.mt.epicode.s00027824.service.CatalogException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class SearchStrategies {
    private static final Map<String, SearchStrategy> BY_KEY = List.of(
            new TitleSearchStrategy(),
            new AuthorSearchStrategy(),
            new YearSearchStrategy()
    ).stream().collect(Collectors.toUnmodifiableMap(SearchStrategy::getKey, Function.identity()));

    private SearchStrategies() {
    }

    public static SearchStrategy resolve(String key) {
        if (key == null || key.isBlank()) {
            throw new CatalogException("Search strategy cannot be blank");
        }
        SearchStrategy strategy = BY_KEY.get(key.trim().toUpperCase());
        if (strategy == null) {
            throw new CatalogException("Unknown search strategy: " + key);
        }
        return strategy;
    }
}
