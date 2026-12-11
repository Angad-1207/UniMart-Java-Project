
package com.unimart.service;

import com.unimart.dao.ProductDAO;
import com.unimart.exception.ProductNotFoundException;
import com.unimart.model.Product;
import com.unimart.model.Searchable;
import com.unimart.util.InputValidator;
import com.unimart.util.Result;

import java.sql.SQLException;
import java.util.*;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Service orchestrating product listings, catalog searches, filtering, and sorting.
 * Implements Searchable interface to demonstrate Abstraction & Interfaces (Lectures 9–10).
 * Extensively uses the Stream API, Lambda expressions, and Method references (Lectures 43–46),
 * along with LinkedHashMap for LRU search history caching (Lecture 20) and TreeSet (Lecture 19).
 */
public class ProductService implements Searchable {

    private final ProductDAO productDAO;

    // LRU Search History Cache using LinkedHashMap in access-order mode (Lecture 20)
    private final Map<String, Integer> searchHistoryCache =
            new LinkedHashMap<String, Integer>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
                    return size() > 10; // keep last 10 search queries
                }
            };

    public ProductService(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    /**
     * Creates and lists a new product in the marketplace.
     */
    public Result<Product> createProduct(int sellerId, String name, String description,
                                         int categoryId, double price, Double rentalPrice,
                                         Product.Condition condition, Product.ListingType listingType) {

        if (name == null || name.trim().length() < 3) {
            return Result.failure("Product title must be at least 3 characters long.");
        }
        
if (listingType == null) {
    return Result.failure("Please select a valid listing type.");
}

if (condition == null) {
    return Result.failure("Please select a valid product condition.");
}


        if (listingType == Product.ListingType.DONATE) {
            price = 0.0;
            rentalPrice = null;
        } else if (listingType == Product.ListingType.SELL) {
            if (!InputValidator.isValidPrice(price) || price <= 0.0) {
                return Result.failure("Selling price must be greater than Rs.0.00.");
            }
            rentalPrice = null;
        
} else if (listingType == Product.ListingType.RENT) {
    if (rentalPrice == null ||
        !InputValidator.isValidPrice(rentalPrice) ||
        rentalPrice <= 0.0) {

        return Result.failure(
            "Rental price per day must be greater than Rs.0.00 and not exceed Rs.1,000,000.00."
        );
    }
    price = 0.0;
}


        try {
            Product product = new Product();
            product.setSellerId(sellerId);
            product.setName(name.trim());
            product.setDescription(description != null ? description.trim() : "");
            product.setCategoryId(categoryId);
            product.setPrice(price);
            product.setRentalPricePerDay(rentalPrice);
            product.setCondition(condition);
            product.setListingType(listingType);
            product.setStatus(Product.Status.AVAILABLE);

            int id = productDAO.save(product);
            if (id > 0) {
                product.setProductId(id);
                return Result.success(product, "Product listed successfully with ID #" + id);
            } else {
                return Result.failure("Failed to save product in database.");
            }
        } catch (SQLException e) {
            return Result.failure("Database error listing product: " + e.getMessage());
        }
    }

    /**
     * Retrieves all available products in the marketplace.
     */
    public List<Product> getAllAvailableProducts() {
        try {
            return productDAO.findAllAvailable();
        } catch (SQLException e) {
            System.err.println("Error fetching available products: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Retrieves all products listed by a particular seller.
     */
    public List<Product> getSellerListings(int sellerId) {
        try {
            return productDAO.findBySellerId(sellerId);
        } catch (SQLException e) {
            System.err.println("Error fetching seller listings: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Retrieves a single product by ID, throwing ProductNotFoundException if absent.
     * Covers: Lecture 15 — Custom unchecked exception.
     */
    public Product getProductById(int productId) throws ProductNotFoundException {
        try {
            return productDAO.findById(productId)
                    .orElseThrow(() -> new ProductNotFoundException(productId));
        } catch (SQLException e) {
            throw new RuntimeException("Database error retrieving product: " + e.getMessage(), e);
        }
    }

    /**
     * Updates an existing product listing.
     */
    public Result<Void> updateProduct(Product product) {
        try {
            boolean updated = productDAO.update(product);
            if (updated) {
                return Result.success(null, "Product updated successfully.");
            } else {
                return Result.failure("Failed to update product. Ensure you own this listing.");
            }
        } catch (SQLException e) {
            return Result.failure("Database error updating product: " + e.getMessage());
        }
    }

    /**
     * Deletes (removes) a product listing.
     */
    public Result<Void> deleteProduct(int productId, int sellerId) {
        try {
            boolean deleted = productDAO.delete(productId, sellerId);
            if (deleted) {
                return Result.success(null, "Product listing removed successfully.");
            } else {
                return Result.failure("Product could not be removed. Check ID and ownership.");
            }
        } catch (SQLException e) {
            return Result.failure("Database error deleting product: " + e.getMessage());
        }
    }

    // =========================================================================
    // Implementation of Searchable Interface (Lectures 9–10) & Streams (43–46)
    // =========================================================================

    /**
     * Searches available products by keyword in name or description.
     * Updates LRU search cache and processes with Stream API filter & map.
     */
    /**
     * Resolves common category aliases and names (case-insensitive, singular/plural).
     * Ensures searching for a category name (e.g. "books", "furniture", "stationery")
     * maps directly to that category and does not inadvertently match products in other categories.
     */
    private String resolveCategoryAlias(String keyword) {
        if (keyword == null) return null;
        String k = keyword.trim().toLowerCase();
        if (k.equals("book") || k.equals("books")) return "Books";
        if (k.equals("electronic") || k.equals("electronics")) return "Electronics";
        if (k.equals("furniture") || k.equals("furnitures")) return "Furniture";
        if (k.equals("stationery") || k.equals("stationeries") || k.equals("stationary")) return "Stationery";
        if (k.equals("clothing") || k.equals("cloth") || k.equals("clothes")) return "Clothing";
        if (k.equals("sport") || k.equals("sports")) return "Sports";
        if (k.equals("accessory") || k.equals("accessories")) return "Accessories";
        return null;
    }

    /**
     * Helper method to perform accurate whole-word and phrase matching, preventing false positive
     * substring collisions (e.g., preventing "notebooks" or "textbooks" from matching "books").
     */
    private boolean matchesWordOrPhrase(String text, String keyword) {
        if (text == null || text.isEmpty() || keyword == null || keyword.isEmpty()) {
            return false;
        }
        String cleanText = text.toLowerCase();
        String cleanKeyword = keyword.toLowerCase();

        // Exact phrase match if multi-word keyword
        if (cleanKeyword.contains(" ")) {
            return cleanText.contains(cleanKeyword);
        }

        // Exact whole-word boundary match: \b<keyword>\b
        Pattern exactPattern = Pattern.compile("\\b" + Pattern.quote(cleanKeyword) + "\\b");
        if (exactPattern.matcher(cleanText).find()) {
            return true;
        }

        // Handle singular/plural variations (e.g., "notebook" matching "notebooks")
        if (cleanKeyword.endsWith("s") && cleanKeyword.length() > 3) {
            String singular = cleanKeyword.substring(0, cleanKeyword.length() - 1);
            if (Pattern.compile("\\b" + Pattern.quote(singular) + "\\b").matcher(cleanText).find()) {
                return true;
            }
        } else {
            String plural = cleanKeyword + "s";
            if (Pattern.compile("\\b" + Pattern.quote(plural) + "\\b").matcher(cleanText).find()) {
                return true;
            }
        }

        // Prefix match for terms >= 5 characters starting at word boundaries (e.g. "calcul" -> "calculator")
        if (cleanKeyword.length() >= 5) {
            if (Pattern.compile("\\b" + Pattern.quote(cleanKeyword)).matcher(cleanText).find()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public List<Product> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllAvailableProducts();
        }

        String cleanKeyword = keyword.trim().toLowerCase();

        // Record in LRU search history
        searchHistoryCache.put(cleanKeyword, searchHistoryCache.getOrDefault(cleanKeyword, 0) + 1);

        String categoryAlias = resolveCategoryAlias(cleanKeyword);
        Predicate<Product> matchesKeyword;

        if (categoryAlias != null) {
            // When user searches for a category keyword (e.g. "books", "furniture", "stationery"),
            // filter strictly to products belonging to that category, eliminating cross-category pollution.
            matchesKeyword = p -> (p.getCategoryName() != null && p.getCategoryName().equalsIgnoreCase(categoryAlias));
        } else {
            // Word-boundary matching across category, name, and description
            matchesKeyword = p ->
                    (p.getCategoryName() != null && matchesWordOrPhrase(p.getCategoryName(), cleanKeyword)) ||
                    (p.getName() != null && matchesWordOrPhrase(p.getName(), cleanKeyword)) ||
                    (p.getDescription() != null && matchesWordOrPhrase(p.getDescription(), cleanKeyword));
        }

        return getAllAvailableProducts().stream()
                .filter(matchesKeyword)
                .sorted(Comparator.comparingInt(Product::getProductId))
                .collect(Collectors.toList());
    }

    /**
     * Overloaded search method: keyword + category filter.
     */
    public List<Product> search(String keyword, int categoryId) {
        List<Product> keywordResults = search(keyword);
        return filterByCategory(keywordResults, categoryId);
    }

    /**
     * Filters a list of products by category using Streams.
     */
    @Override
    public List<Product> filterByCategory(List<Product> products, int categoryId) {
        return products.stream()
                .filter(p -> p.getCategoryId() == categoryId)
                .sorted(Comparator.comparingInt(Product::getProductId))
                .collect(Collectors.toList());
    }

    /**
     * Filters products by price range using Streams.
     */
    @Override
    public List<Product> filterByPriceRange(List<Product> products, double minPrice, double maxPrice) {
        return products.stream()
                .filter(p -> p.getPrice() >= minPrice && p.getPrice() <= maxPrice)
                .sorted(Comparator.comparingInt(Product::getProductId))
                .collect(Collectors.toList());
    }

    /**
     * Filters products by listing type (SELL, RENT, DONATE).
     */
    public List<Product> filterByListingType(List<Product> products, Product.ListingType type) {
        return products.stream()
                .filter(p -> p.getListingType() == type)
                .sorted(Comparator.comparingInt(Product::getProductId))
                .collect(Collectors.toList());
    }

    /**
     * Filters products by condition (NEW, LIKE_NEW, GOOD, USED).
     */
    public List<Product> filterByCondition(List<Product> products, Product.Condition condition) {
        return products.stream()
                .filter(p -> p.getCondition() == condition)
                .sorted(Comparator.comparingInt(Product::getProductId))
                .collect(Collectors.toList());
    }

    /**
     * Sorts products by price:
     * - In Low-to-High: first displays products with active prices (lowest to highest),
     *   followed by donate and rent items sorted in ascending order of Product ID.
     * - In High-to-Low: first displays products with active prices (highest to lowest),
     *   followed by donate and rent items sorted in ascending order of Product ID.
     */
    @Override
    public List<Product> sortByPrice(List<Product> products, boolean ascending) {
        if (products == null || products.isEmpty()) {
            return Collections.emptyList();
        }

        // Separate items with an active selling price (> 0) from free/community/rental items (price == 0)
        List<Product> pricedItems = products.stream()
                .filter(p -> p.getPrice() > 0.0)
                .collect(Collectors.toList());

        List<Product> zeroPriceItems = products.stream()
                .filter(p -> p.getPrice() <= 0.0)
                .sorted(Comparator.comparingInt(Product::getProductId))
                .collect(Collectors.toList());

        Comparator<Product> priceComparator = Comparator.comparingDouble(Product::getPrice);
        if (!ascending) {
            priceComparator = priceComparator.reversed();
        }
        priceComparator = priceComparator.thenComparingInt(Product::getProductId);

        List<Product> sortedPriced = pricedItems.stream()
                .sorted(priceComparator)
                .collect(Collectors.toList());

        List<Product> result = new ArrayList<>(sortedPriced.size() + zeroPriceItems.size());
        result.addAll(sortedPriced);
        result.addAll(zeroPriceItems);
        return result;
    }

    /**
     * Checks if a product belongs to the dedicated UniMart Community identity.
     */
    public boolean isCommunityProduct(Product p) {
        if (p == null) return false;
        if ("UniMart Community".equalsIgnoreCase(p.getSellerName())) return true;
        if (p.getSellerEmail() != null && p.getSellerEmail().toLowerCase().contains("community@")) return true;
        return false;
    }

    /**
     * Retrieves all community donation listings in ascending Product ID order.
     */
    public List<Product> getCommunityDonations() {
        return getAllAvailableProducts().stream()
                .filter(p -> p.getListingType() == Product.ListingType.DONATE && isCommunityProduct(p))
                .sorted(Comparator.comparingInt(Product::getProductId))
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all community rental listings in ascending Product ID order.
     */
    public List<Product> getCommunityRentals() {
        return getAllAvailableProducts().stream()
                .filter(p -> p.getListingType() == Product.ListingType.RENT && isCommunityProduct(p))
                .sorted(Comparator.comparingInt(Product::getProductId))
                .collect(Collectors.toList());
    }

    /**
     * Sorts products by name alphabetically using method reference.
     */
    public List<Product> sortByName(List<Product> products, boolean ascending) {
        Comparator<Product> nameComparator =
                Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER);
        if (!ascending) {
            nameComparator = nameComparator.reversed();
        }
        return products.stream()
                .sorted(nameComparator)
                .collect(Collectors.toList());
    }

    /**
     * Generic bounded sorting utility method.
     * Covers: Lecture 48 — Bounded Type Parameters.
     */
    public static <T extends Comparable<T>> List<T> sortList(List<T> list) {
        List<T> sorted = new ArrayList<>(list);
        Collections.sort(sorted);
        return sorted;
    }

    public Map<Integer, String> getCategories() {
        try {
            return productDAO.getCategoryMap();
        } catch (SQLException e) {
            return Collections.emptyMap();
        }
    }

    public Set<String> getCategoryNames() {
        try {
            return productDAO.getCategoriesLinkedHashSet();
        } catch (SQLException e) {
            return Collections.emptySet();
        }
    }

    /**
     * Returns distinct category names from available products.
     * Covers: Lecture 45 — Stream API distinct().
     */
    public List<String> getDistinctCategories() {
        return getAllAvailableProducts().stream()
                .map(Product::getCategoryName)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    public TreeSet<Double> getAvailablePricePoints() {
        try {
            return productDAO.getAvailablePricesTreeSet();
        } catch (SQLException e) {
            return new TreeSet<>();
        }
    }

    /**
     * Returns a page of available products.
     * Covers: Lecture 46 — Stream API skip() and limit().
     * Page numbering starts from 1.
     */
    public List<Product> getProductsPage(int page, int size) {
        if (page < 1) {
            throw new IllegalArgumentException("Page number must be at least 1.");
        }

        if (size <= 0) {
            throw new IllegalArgumentException("Page size must be greater than 0.");
        }

        long skipCount = (long) (page - 1) * size;

        return getAllAvailableProducts().stream()
                .skip(skipCount)
                .limit(size)
                .collect(Collectors.toList());
    }

    public Map<String, Integer> getRecentSearches() {
        return Collections.unmodifiableMap(searchHistoryCache);
    }
}
