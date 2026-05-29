package edu.mt.epicode.s00027824.strategy;

import edu.mt.epicode.s00027824.model.LibraryItem;

public interface SearchStrategy {
    String getKey();

    boolean matches(LibraryItem item, String query);
}
