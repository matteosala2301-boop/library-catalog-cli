package edu.mt.epicode.s00027824.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Category extends CatalogComponent {
    private final List<CatalogComponent> children = new ArrayList<>();

    public Category(String name) {
        super(name);
    }

    @Override
    public void add(CatalogComponent component) {
        children.add(component);
    }

    @Override
    public void remove(CatalogComponent component) {
        children.remove(component);
    }

    @Override
    public List<CatalogComponent> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public boolean isCategory() {
        return true;
    }
}
