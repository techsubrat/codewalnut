package com.codewalnut.catalog;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
@Document(collection = "products")
public record Product(
        @Id String id,
        String name,
        String nameKey,
        String category,
        long priceCents,
        boolean active
) {}
