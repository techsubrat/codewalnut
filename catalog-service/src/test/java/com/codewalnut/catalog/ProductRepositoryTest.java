package com.codewalnut.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.regex.Pattern;

import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

class ProductRepositoryTest {
    private MongoTemplate mongoTemplate;
    private ProductRepository repository;

    @BeforeEach
    void setUp() {
        mongoTemplate = mock(MongoTemplate.class);
        repository = new ProductRepository(mongoTemplate);
    }

    @Test
    void searchUsesSubstringAndCategoryTextCriteriaAndSkipsCountForPartialPage() {
        when(mongoTemplate.find(any(Query.class), eq(Product.class)))
                .thenReturn(List.of(product("1")));

        Page<Product> page = repository.search(" Pha+ ", "TOOLS", PageRequest.of(0, 5));

        ArgumentCaptor<Query> queryCaptor = ArgumentCaptor.forClass(Query.class);
        verify(mongoTemplate).find(queryCaptor.capture(), eq(Product.class));
        Document query = queryCaptor.getValue().getQueryObject();

        assertEquals(true, query.get("active"));
        Document text = query.get("$text", Document.class);
        assertEquals("TOOLS", text.get("$search"));

        List<Document> nameMatches = query.getList("$or", Document.class);
        Pattern nameKeyRegex = (Pattern) nameMatches.get(0).get("nameKey");
        assertEquals("\\Qpha+\\E", nameKeyRegex.pattern());
        assertFalse(nameKeyRegex.pattern().startsWith("^"));

        verify(mongoTemplate, never()).count(any(Query.class), eq(Product.class));
        assertEquals(1, page.getTotalElements());
    }

    @Test
    void searchCountsWhenPageIsFull() {
        when(mongoTemplate.find(any(Query.class), eq(Product.class)))
                .thenReturn(List.of(product("1"), product("2")));
        when(mongoTemplate.count(any(Query.class), eq(Product.class))).thenReturn(5L);

        Page<Product> page = repository.search(null, "TOOLS", PageRequest.of(0, 2));

        verify(mongoTemplate).count(any(Query.class), eq(Product.class));
        assertEquals(5, page.getTotalElements());
    }

    private Product product(String id) {
        return new Product(id, "Alpha", "alpha", "TOOLS", 1000, true);
    }
}
