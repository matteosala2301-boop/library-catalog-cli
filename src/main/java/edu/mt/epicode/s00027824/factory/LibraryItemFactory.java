package edu.mt.epicode.s00027824.factory;

import edu.mt.epicode.s00027824.model.Audiobook;
import edu.mt.epicode.s00027824.model.Ebook;
import edu.mt.epicode.s00027824.model.LibraryItem;
import edu.mt.epicode.s00027824.model.PaperBook;

public class LibraryItemFactory {

    public LibraryItem create(String type, String title, String author, int year, String specificValue) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Type cannot be null or blank");
        }
        String normalizedType = type.trim().toUpperCase();
        return switch (normalizedType) {
            case "PAPER" -> new PaperBook(title, author, year, specificValue);
            case "EBOOK" -> new Ebook(title, author, year, specificValue);
            case "AUDIOBOOK" -> new Audiobook(title, author, year, specificValue);
            default -> throw new IllegalArgumentException("Unknown item type: " + type);
        };
    }
}
