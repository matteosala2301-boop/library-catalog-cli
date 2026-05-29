package edu.mt.epicode.s00027824.strategy;

import edu.mt.epicode.s00027824.model.LibraryItem;
import edu.mt.epicode.s00027824.service.CatalogException;

public class YearSearchStrategy implements SearchStrategy {

    @Override
    public String getKey() {
        return "YEAR";
    }

    @Override
    public boolean matches(LibraryItem item, String query) {
        int year = parseYear(query);
        return item.getYear() == year;
    }

    private int parseYear(String query) {
        try {
            return Integer.parseInt(query.trim());
        } catch (NumberFormatException e) {
            throw new CatalogException("Year query must be a valid integer");
        }
    }
}
