package edu.mt.epicode.s00027824;

import edu.mt.epicode.s00027824.repository.CsvCatalogRepository;
import edu.mt.epicode.s00027824.service.CatalogException;
import edu.mt.epicode.s00027824.service.CatalogService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

class CsvCatalogRepositoryTest {

    @Test
    void shouldSaveCatalogToCsv() throws IOException {
        CatalogService service = new CatalogService();
        service.addCategory("/", "Tech");
        service.addItem("Tech", "PAPER", "Domain-Driven Design", "Eric Evans", 2003, "560");

        Path tempFile = Files.createTempFile("catalog", ".csv");
        CsvCatalogRepository repository = new CsvCatalogRepository();
        repository.save(service, tempFile);

        String content = Files.readString(tempFile);
        Assertions.assertTrue(content.contains("Domain-Driven Design"));
    }

    @Test
    void shouldRoundTripCatalogWithCommaInTitle() throws IOException {
        CatalogService service = new CatalogService();
        service.addCategory("/", "Fiction");
        service.addItem("Fiction", "PAPER", "1984, A Novel", "George Orwell", 1949, "328");

        Path tempFile = Files.createTempFile("catalog-roundtrip", ".csv");
        CsvCatalogRepository repository = new CsvCatalogRepository();
        repository.save(service, tempFile);

        CatalogService loaded = new CatalogService();
        repository.load(loaded, tempFile);

        Assertions.assertEquals(1, loaded.search("TITLE", "1984").size());
        Assertions.assertEquals("1984, A Novel", loaded.search("TITLE", "1984").get(0).getTitle());
    }

    @Test
    void shouldRejectCsvRowWithPathTraversal() throws IOException {
        Path tempFile = Files.createTempFile("bad-catalog", ".csv");
        Files.writeString(tempFile, """
                type,title,author,year,specificValue,categoryPath
                PAPER,Bad Book,Author,2020,100,../Tech
                """);

        CatalogService service = new CatalogService();
        CsvCatalogRepository repository = new CsvCatalogRepository();

        Assertions.assertThrows(CatalogException.class, () -> repository.load(service, tempFile));
    }

    @Test
    void shouldRejectCsvRowWithWrongColumnCount() throws IOException {
        Path tempFile = Files.createTempFile("bad-columns", ".csv");
        Files.writeString(tempFile, """
                type,title,author,year,specificValue,categoryPath
                PAPER,Only,Three
                """);

        CatalogService service = new CatalogService();
        CsvCatalogRepository repository = new CsvCatalogRepository();

        Assertions.assertThrows(CatalogException.class, () -> repository.load(service, tempFile));
    }

    @Test
    void shouldRejectCsvRowWithNegativeYear() throws IOException {
        Path tempFile = Files.createTempFile("bad-year", ".csv");
        Files.writeString(tempFile, """
                type,title,author,year,specificValue,categoryPath
                PAPER,Bad Book,Author,-1,100,Tech
                """);

        CatalogService service = new CatalogService();
        CsvCatalogRepository repository = new CsvCatalogRepository();

        Assertions.assertThrows(CatalogException.class, () -> repository.load(service, tempFile));
    }

    @Test
    void shouldRoundTripTitleWithConsecutiveDots() throws IOException {
        CatalogService service = new CatalogService();
        service.addCategory("/", "Tech");
        service.addItem("Tech", "PAPER", "E.T..phone", "Author", 2020, "100");

        Path tempFile = Files.createTempFile("catalog-dots", ".csv");
        CsvCatalogRepository repository = new CsvCatalogRepository();
        repository.save(service, tempFile);

        CatalogService loaded = new CatalogService();
        repository.load(loaded, tempFile);

        Assertions.assertEquals(1, loaded.search("TITLE", "E.T").size());
        Assertions.assertEquals("E.T..phone", loaded.search("TITLE", "E.T").get(0).getTitle());
    }
}
