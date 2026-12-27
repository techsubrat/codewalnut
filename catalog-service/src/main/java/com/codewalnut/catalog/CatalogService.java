package com.codewalnut.catalog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
@Service
public class CatalogService {
    private static final int MAX_PAGE_SIZE = 100;
    private final ProductRepository repository;

    public CatalogService(ProductRepository repository) { this.repository = repository; }

    public SearchResponse search(String q, String category, int page, int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "page must be non-negative and size must be between 1 and " + MAX_PAGE_SIZE);
        }

        PageRequest pageable = PageRequest.of(page, size,
                Sort.by(Sort.Order.asc("nameKey"), Sort.Order.asc("id")));
        Page<Product> products = repository.search(q, category, pageable);

        return new SearchResponse(
                products.getContent().stream().map(SearchResponse.ProductView::from).toList(),
                products.getNumber(),
                products.getSize(),
                products.getTotalElements(),
                products.getTotalPages());
    }

}
