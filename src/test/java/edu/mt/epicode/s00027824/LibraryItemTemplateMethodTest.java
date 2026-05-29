package edu.mt.epicode.s00027824;

import edu.mt.epicode.s00027824.model.Audiobook;
import edu.mt.epicode.s00027824.model.Ebook;
import edu.mt.epicode.s00027824.model.PaperBook;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class LibraryItemTemplateMethodTest {

    @Test
    void paperBookDescribeShouldIncludePages() {
        PaperBook book = new PaperBook("Clean Code", "Robert C. Martin", 2008, "464");
        Assertions.assertEquals("Clean Code (PAPER, 2008) — 464 pages", book.describe());
    }

    @Test
    void ebookDescribeShouldIncludeFormat() {
        Ebook ebook = new Ebook("Effective Java", "Joshua Bloch", 2018, "PDF");
        Assertions.assertEquals("Effective Java (EBOOK, 2018) — PDF format", ebook.describe());
    }

    @Test
    void audiobookDescribeShouldIncludeDuration() {
        Audiobook audiobook = new Audiobook("Dune", "Frank Herbert", 1965, "720");
        Assertions.assertEquals("Dune (AUDIOBOOK, 1965) — 720 minutes", audiobook.describe());
    }
}
