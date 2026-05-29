package edu.mt.epicode.s00027824;

import edu.mt.epicode.s00027824.repository.CsvCatalogRepository;
import edu.mt.epicode.s00027824.service.CatalogService;
import edu.mt.epicode.s00027824.service.SafeCatalogService;
import edu.mt.epicode.s00027824.service.UserFacingException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

class SafeCatalogServiceTest {

    private SafeCatalogService createService() {
        return new SafeCatalogService(new CatalogService(), new CsvCatalogRepository());
    }

    @Test
    void shouldShieldIllegalPathInput() {
        SafeCatalogService safeService = createService();
        Assertions.assertThrows(UserFacingException.class, () ->
                safeService.addCategory("../bad", "X"));
    }

    @Test
    void shouldShieldInvalidYearInput() {
        SafeCatalogService safeService = createService();
        safeService.addCategory("/", "Tech");
        Assertions.assertThrows(UserFacingException.class, () ->
                safeService.addItem("Tech", "PAPER", "Book", "Author", "not-a-year", "100"));
    }

    @Test
    void shouldShieldSaveErrors() {
        SafeCatalogService safeService = createService();
        Assertions.assertThrows(UserFacingException.class, () ->
                safeService.saveCatalog("../etc/passwd"));
    }

    @Test
    void shouldShieldLoadErrors() throws IOException {
        SafeCatalogService safeService = createService();
        Path invalidFile = Files.createTempFile("invalid-catalog", ".csv");
        Files.writeString(invalidFile, "broken-header\n");

        Assertions.assertThrows(UserFacingException.class, () ->
                safeService.loadCatalog(invalidFile.toString()));
    }

    @Test
    void shouldAllowTitleWithConsecutiveDots() {
        SafeCatalogService safeService = createService();
        safeService.addCategory("/", "Tech");
        safeService.addItem("Tech", "PAPER", "E.T..phone", "Author", "2020", "100");
        Assertions.assertEquals(1, safeService.search("TITLE", "E.T").size());
    }

    @Test
    void shouldRejectDuplicateCategory() {
        SafeCatalogService safeService = createService();
        safeService.addCategory("/", "Tech");
        Assertions.assertThrows(UserFacingException.class, () -> safeService.addCategory("/", "Tech"));
    }
}
