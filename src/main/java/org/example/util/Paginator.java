package org.example.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Paginator<T> {
    private final List<T> items;
    private final int pageSize;

    public Paginator(List<T> items, int pageSize) {
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
        this.pageSize = pageSize > 0 ? pageSize : 1;
    }

    public int getTotalPages() {
        if (items.isEmpty()) return 1;
        return (int) Math.ceil(items.size() / (double) pageSize);
    }

    public List<T> getPage(int pageIndex) {
        if (items.isEmpty()) return Collections.emptyList();
        int totalPages = getTotalPages();
        int pi = Math.max(0, Math.min(pageIndex, totalPages - 1));
        int start = pi * pageSize;
        int end = Math.min(start + pageSize, items.size());
        return new ArrayList<>(items.subList(start, end));
    }

    public int getPageSize() {
        return pageSize;
    }
}

