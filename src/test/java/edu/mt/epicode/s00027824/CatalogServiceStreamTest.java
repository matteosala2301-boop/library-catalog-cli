package edu.mt.epicode.s00027824;

import edu.mt.epicode.s00027824.service.CatalogService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Map;

class CatalogServiceStreamTest {

    @Test
    void shouldCountItemsByTypeUsingStreams() {
        CatalogService service = new CatalogService();
        service.addCategory("/", "Tech");
        service.addItem("Tech", "PAPER", "Clean Code", "Robert C. Martin", 2008, "464");
        service.addItem("Tech", "EBOOK", "Effective Java", "Joshua Bloch", 2018, "PDF");
        service.addItem("Tech", "AUDIOBOOK", "Dune", "Frank Herbert", 1965, "720");

        Map<String, Long> stats = service.countItemsByType();

        Assertions.assertEquals(3, stats.values().stream().mapToLong(Long::longValue).sum());
        Assertions.assertEquals(1L, stats.get("PAPER"));
        Assertions.assertEquals(1L, stats.get("EBOOK"));
        Assertions.assertEquals(1L, stats.get("AUDIOBOOK"));
    }

    @Test
    void shouldSearchWithAuthorStrategyUsingStreams() {
        CatalogService service = new CatalogService();
        service.addCategory("/", "Tech");
        service.addItem("Tech", "PAPER", "Clean Code", "Robert C. Martin", 2008, "464");

        Assertions.assertEquals(1, service.search("AUTHOR", "Martin").size());
        Assertions.assertTrue(service.search("AUTHOR", "Martin").get(0).describe().contains("Clean Code"));
    }
}
