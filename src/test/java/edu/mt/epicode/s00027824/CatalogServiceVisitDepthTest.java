package edu.mt.epicode.s00027824;

import edu.mt.epicode.s00027824.model.CatalogComponent;
import edu.mt.epicode.s00027824.model.Category;
import edu.mt.epicode.s00027824.service.CatalogException;
import edu.mt.epicode.s00027824.service.CatalogService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class CatalogServiceVisitDepthTest {

    @Test
    void shouldVisitCatalogWithCorrectDepth() {
        CatalogService service = new CatalogService();
        service.addCategory("/", "Fiction");
        service.addCategory("Fiction", "SciFi");
        service.addItem("Fiction/SciFi", "PAPER", "Dune", "Frank Herbert", 1965, "688");
        service.addItem("Fiction", "AUDIOBOOK", "The Hobbit", "J.R.R. Tolkien", 1937, "660");

        List<Integer> depths = new ArrayList<>();
        List<String> names = new ArrayList<>();
        service.visitDepthFirst((depth, component) -> {
            depths.add(depth);
            names.add(component.getName());
        });

        Assertions.assertEquals(List.of("Fiction", "SciFi", "Dune", "The Hobbit"), names);
        Assertions.assertEquals(List.of(0, 1, 2, 1), depths);
    }

    @Test
    void shouldNotIncludeRootInVisit() {
        CatalogService service = new CatalogService();
        service.addCategory("/", "Tech");

        List<CatalogComponent> visited = new ArrayList<>();
        service.visitDepthFirst((depth, component) -> visited.add(component));

        Assertions.assertEquals(1, visited.size());
        Assertions.assertInstanceOf(Category.class, visited.get(0));
        Assertions.assertEquals("Tech", visited.get(0).getName());
    }

    @Test
    void shouldRejectDuplicateCategoryAtSameLevel() {
        CatalogService service = new CatalogService();
        service.addCategory("/", "Tech");
        Assertions.assertThrows(CatalogException.class, () -> service.addCategory("/", "Tech"));
    }

    @Test
    void ensureCategoryPathShouldReuseExistingCategory() {
        CatalogService service = new CatalogService();
        service.addCategory("/", "Tech");
        service.ensureCategoryPath("Tech/Java");

        long techCount = service.getRoot().getChildren().stream()
                .filter(CatalogComponent::isCategory)
                .filter(child -> child.getName().equalsIgnoreCase("Tech"))
                .count();

        Assertions.assertEquals(1, techCount);
        service.addItem("Tech/Java", "PAPER", "Effective Java", "Joshua Bloch", 2018, "416");
        Assertions.assertEquals(1, service.search("TITLE", "Effective").size());
    }
}
