package org.example.DTO;

/**
 * Custom Page DTO to return paginated data to the frontend.
 *
 * @param <T> The type of content in the page.
 */

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Page<T> {
    private List<T> content; // The list of items for the current page
    private long totalElements; // Total number of elements across all pages
    private int totalPages; // Total number of pages
    private int currentPage; // Current page number (0-indexed)
    private int pageSize; // Number of elements per page
    private boolean hasNext; // True if there's a next page
    private boolean hasPrevious; // True if there's a previous page
    private boolean isFirstPage; // True if it's the first page
    private boolean isLastPage; // True if it's the last page
}

