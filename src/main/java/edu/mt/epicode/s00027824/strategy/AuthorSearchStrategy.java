package edu.mt.epicode.s00027824.strategy;

import edu.mt.epicode.s00027824.model.LibraryItem;

public class AuthorSearchStrategy implements SearchStrategy {

    @Override
    public String getKey() {
        return "AUTHOR";
    }

    @Override
    public boolean matches(LibraryItem item, String query) {
        return item.getAuthor().toLowerCase().contains(query.toLowerCase());
    }
}
