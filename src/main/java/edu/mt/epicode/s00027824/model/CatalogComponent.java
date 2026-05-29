package edu.mt.epicode.s00027824.model;

import java.util.Collections;
import java.util.List;

public abstract class CatalogComponent {
    private final String name;

    protected CatalogComponent(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be null or blank");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    public void add(CatalogComponent component) {
        throw new UnsupportedOperationException("Cannot add child to this component");
    }

    public void remove(CatalogComponent component) {
        throw new UnsupportedOperationException("Cannot remove child from this component");
    }

    public List<CatalogComponent> getChildren() {
        return Collections.emptyList();
    }

    public boolean isCategory() {
        return false;
    }
}
