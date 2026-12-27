package com.codewalnut.catalog;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@CrossOrigin
@Validated
public class CatalogController {
    private final CatalogService service;
    public CatalogController(CatalogService service) { this.service=service; }
    @GetMapping("/search")
    public SearchResponse search(@RequestParam(defaultValue="")
                                         @Size(max = 80, message = "search query must not exceed 80 characters") String q,
                                 @RequestParam(defaultValue="")
                                         @Size(max = 80, message = "category must not exceed 80 characters") String category,
                                 @RequestParam(defaultValue="0") @Min(value = 0, message = "page must be non-negative") int page,
                                 @RequestParam(defaultValue="5") @Min(value = 3, message = "size must be at least 1")
                                         @Max(value = 100, message = "size must not exceed 100") int size) {
        return service.search(q,category,page,size);
    }
}
