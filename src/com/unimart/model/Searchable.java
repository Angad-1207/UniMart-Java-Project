package com.unimart.model;

import java.util.List;

/**
 * Interface defining search and filter contracts for the marketplace.
 * Implemented by ProductService.
 * Covers: Lectures 9–10 — Abstraction and Interfaces.
 */
public interface Searchable {

    List<Product> search(String keyword);

    List<Product> filterByCategory(List<Product> products, int categoryId);

    List<Product> filterByPriceRange(List<Product> products, double minPrice, double maxPrice);

    List<Product> sortByPrice(List<Product> products, boolean ascending);
}
