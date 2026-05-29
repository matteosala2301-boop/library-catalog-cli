package edu.mt.epicode.s00027824.strategy;

import edu.mt.epicode.s00027824.model.LibraryItem;

public class TitleSearchStrategy implements SearchStrategy {

    @Override
    public String getKey() {
        return "TITLE";
    }

    @Override
    public boolean matches(LibraryItem item, String query) {
        return item.getTitle().toLowerCase().contains(query.toLowerCase());
    }
}
