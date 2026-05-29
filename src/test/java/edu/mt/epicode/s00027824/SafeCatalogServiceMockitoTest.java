package edu.mt.epicode.s00027824;

import edu.mt.epicode.s00027824.repository.CatalogRepository;
import edu.mt.epicode.s00027824.service.CatalogException;
import edu.mt.epicode.s00027824.service.CatalogService;
import edu.mt.epicode.s00027824.service.SafeCatalogService;
import edu.mt.epicode.s00027824.service.UserFacingException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

class SafeCatalogServiceMockitoTest {

    @Test
    void shouldShieldRepositorySaveFailureWithMockito() {
        CatalogRepository repository = mock(CatalogRepository.class);
        SafeCatalogService safeService = new SafeCatalogService(new CatalogService(), repository);

        doThrow(new CatalogException("Disk full"))
                .when(repository).save(any(CatalogService.class), any(Path.class));

        Assertions.assertThrows(UserFacingException.class, () ->
                safeService.saveCatalog("sample/catalog.csv"));
    }
}
