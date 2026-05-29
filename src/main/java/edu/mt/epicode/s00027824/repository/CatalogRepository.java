package edu.mt.epicode.s00027824.repository;

import edu.mt.epicode.s00027824.service.CatalogService;

import java.nio.file.Path;

public interface CatalogRepository {
    void save(CatalogService service, Path filePath);

    void load(CatalogService service, Path filePath);
}
