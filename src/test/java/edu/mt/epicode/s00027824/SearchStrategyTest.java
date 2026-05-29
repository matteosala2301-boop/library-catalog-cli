package edu.mt.epicode.s00027824;

import edu.mt.epicode.s00027824.model.PaperBook;
import edu.mt.epicode.s00027824.strategy.AuthorSearchStrategy;
import edu.mt.epicode.s00027824.strategy.TitleSearchStrategy;
import edu.mt.epicode.s00027824.strategy.YearSearchStrategy;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class SearchStrategyTest {

    private final PaperBook sample = new PaperBook("Clean Code", "Robert C. Martin", 2008, "464");

    @Test
    void titleStrategyShouldMatchPartialTitle() {
        TitleSearchStrategy strategy = new TitleSearchStrategy();
        Assertions.assertTrue(strategy.matches(sample, "clean"));
        Assertions.assertFalse(strategy.matches(sample, "java"));
    }

    @Test
    void authorStrategyShouldMatchPartialAuthor() {
        AuthorSearchStrategy strategy = new AuthorSearchStrategy();
        Assertions.assertTrue(strategy.matches(sample, "martin"));
        Assertions.assertFalse(strategy.matches(sample, "joshua"));
    }

    @Test
    void yearStrategyShouldMatchExactYear() {
        YearSearchStrategy strategy = new YearSearchStrategy();
        Assertions.assertTrue(strategy.matches(sample, "2008"));
        Assertions.assertFalse(strategy.matches(sample, "2009"));
    }
}
