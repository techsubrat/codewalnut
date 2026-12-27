package com.codewalnut.catalog;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;

@Repository
public class ProductRepository {
    private final MongoTemplate mongoTemplate;

    public ProductRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public Page<Product> search(String q, String category, Pageable pageable) {
        Query query = new Query().addCriteria(Criteria.where("active").is(true));

        // nameKey is normalized to lowercase, so an unanchored regex supports both prefix and substring matches.
        if (q != null && !q.isBlank()) {
            String normalizedQuery = Pattern.quote(q.trim().toLowerCase(Locale.ROOT));

            query.addCriteria(new Criteria().orOperator(
                    Criteria.where("nameKey").regex(normalizedQuery),
                    Criteria.where("name").regex(Pattern.quote(q.trim()), "i")
            ));
        }

        // The text index searches category words; it does not perform exact category matching.
        if (category != null && !category.isBlank()) {
            query.addCriteria(TextCriteria.forDefaultLanguage().matching(category.trim()));
        }

        query.with(pageable);

        List<Product> products = mongoTemplate.find(query, Product.class);

        return PageableExecutionUtils.getPage(
                products,
                pageable,
                () -> mongoTemplate.count(
                    Query.of(query).limit(-1).skip(-1),
                    Product.class
                )
        );
    }
}
