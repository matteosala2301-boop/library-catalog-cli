package edu.mt.epicode.s00027824.iterator;

import edu.mt.epicode.s00027824.model.CatalogComponent;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class DepthFirstCatalogIterator implements Iterator<CatalogComponent> {
    private final Deque<CatalogComponent> stack = new ArrayDeque<>();

    public DepthFirstCatalogIterator(CatalogComponent root) {
        stack.push(root);
    }

    @Override
    public boolean hasNext() {
        return !stack.isEmpty();
    }

    @Override
    public CatalogComponent next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more elements in catalog");
        }
        CatalogComponent current = stack.pop();
        List<CatalogComponent> children = current.getChildren();
        for (int i = children.size() - 1; i >= 0; i--) {
            stack.push(children.get(i));
        }
        return current;
    }
}
