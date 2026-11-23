package com.unimart.generic;

import java.util.Collections;
import java.util.List;

/**
 * Generic pagination utility to paginate collections in memory.
 * Covers: Lectures 47–48 — Generics, Diamond Operator, Type Invariance.
 *
 * @param <T> the type of items being paginated
 */
public class Paginator<T> {
    private final List<T> items;
    private final int pageSize;

    public Paginator(List<T> items, int pageSize) {
        this.items = items != null ? items : Collections.emptyList();
        this.pageSize = Math.max(1, pageSize);
    }

    public int getTotalPages() {
        if (items.isEmpty()) return 1;
        return (int) Math.ceil((double) items.size() / pageSize);
    }

    public int getTotalItems() {
        return items.size();
    }

    public List<T> getPage(int pageNumber) {
        if (items.isEmpty()) {
            return Collections.emptyList();
        }
        int totalPages = getTotalPages();
        int safePage = Math.max(1, Math.min(pageNumber, totalPages));
        int fromIndex = (safePage - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, items.size());
        return items.subList(fromIndex, toIndex);
    }

    public int getPageSize() {
        return pageSize;
    }
}
