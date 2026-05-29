package edu.mt.epicode.s00027824;

import edu.mt.epicode.s00027824.iterator.DepthFirstCatalogIterator;
import edu.mt.epicode.s00027824.model.Category;
import edu.mt.epicode.s00027824.model.PaperBook;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

class DepthFirstCatalogIteratorTest {

    @Test
    void shouldTraverseCatalogInDepthFirstOrder() {
        Category root = new Category("ROOT");
        Category tech = new Category("Tech");
        root.add(tech);
        tech.add(new PaperBook("Effective Java", "Joshua Bloch", 2018, "412"));

        DepthFirstCatalogIterator iterator = new DepthFirstCatalogIterator(root);
        List<String> names = new ArrayList<>();
        while (iterator.hasNext()) {
            names.add(iterator.next().getName());
        }

        Assertions.assertEquals(List.of("ROOT", "Tech", "Effective Java"), names);
    }

    @Test
    void shouldThrowWhenNextCalledOnExhaustedIterator() {
        Category root = new Category("ROOT");
        DepthFirstCatalogIterator iterator = new DepthFirstCatalogIterator(root);
        iterator.next();
        Assertions.assertThrows(NoSuchElementException.class, iterator::next);
    }
}
