package com.example.application.data;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class BookSpecification {

    private BookSpecification() {}

    public static Specification<SampleBook> withCriteria(BookSearchCriteria criteria) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (hasValue(criteria.getName())) {
                predicates.add(cb.like(cb.lower(root.get("name")), likePattern(criteria.getName())));
            }

            if (hasValue(criteria.getAuthor())) {
                predicates.add(cb.like(cb.lower(root.get("author")), likePattern(criteria.getAuthor())));
            }

            if (hasValue(criteria.getIsbn())) {
                predicates.add(cb.like(cb.lower(root.get("isbn")), likePattern(criteria.getIsbn())));
            }

            if (criteria.getPublicationDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("publicationDate"), criteria.getPublicationDateFrom()));
            }

            if (criteria.getPublicationDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("publicationDate"), criteria.getPublicationDateTo()));
            }

            if (hasValue(criteria.getNameOrAuthor())) {
                String pattern = likePattern(criteria.getNameOrAuthor());
                Predicate nameMatch   = cb.like(cb.lower(root.get("name")),   pattern);
                Predicate authorMatch = cb.like(cb.lower(root.get("author")), pattern);
                predicates.add(cb.or(nameMatch, authorMatch));
            }

            return predicates.isEmpty()
                    ? cb.conjunction()
                    : cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static boolean hasValue(String value) {
        return value != null && !value.isBlank();
    }

    private static String likePattern(String value) {
        return "%" + value.toLowerCase().trim() + "%";
    }
}