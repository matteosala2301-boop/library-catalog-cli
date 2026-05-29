package edu.mt.epicode.s00027824;

import edu.mt.epicode.s00027824.factory.LibraryItemFactory;
import edu.mt.epicode.s00027824.model.LibraryItem;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class LibraryItemFactoryTest {

    @Test
    void shouldCreatePaperBook() {
        LibraryItemFactory factory = new LibraryItemFactory();
        LibraryItem item = factory.create("PAPER", "Clean Code", "Robert C. Martin", 2008, "464");
        Assertions.assertEquals("PAPER", item.getType());
        Assertions.assertEquals("Clean Code", item.getTitle());
    }

    @Test
    void shouldRejectUnknownItemType() {
        LibraryItemFactory factory = new LibraryItemFactory();
        Assertions.assertThrows(IllegalArgumentException.class, () ->
                factory.create("UNKNOWN", "Title", "Author", 2020, "100"));
    }
}
