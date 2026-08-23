package com.alae.imdbrestapi.util;

import com.alae.imdbrestapi.exception.BadRequestException;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Query features for list endpoints: sorting, pagination and field selection.
 */
@Component
public class ApiFeatures {

    private final ObjectMapper objectMapper;

    public ApiFeatures(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Returns a sorted copy of the items, applying each requested sort field in descending order.
     *
     * @param sortableFields the fields clients are allowed to sort by, mapped to their comparators
     * @param sortParam      comma separated field names, e.g. "ratingValue,releaseYear" (may be null)
     */
    public <T> List<T> sort(List<T> items, Map<String, Comparator<T>> sortableFields, String sortParam) {
        var result = new ArrayList<>(items);
        if (sortParam == null || sortParam.isBlank()) {
            return result;
        }

        Comparator<T> comparator = null;
        for (var field : sortParam.split(",")) {
            var fieldComparator = sortableFields.get(field.trim());
            if (fieldComparator == null) {
                throw new BadRequestException("'" + field + "' is not a sortable field. Sortable fields: "
                        + sortableFields.keySet());
            }
            var descending = fieldComparator.reversed();
            comparator = comparator == null ? descending : comparator.thenComparing(descending);
        }

        result.sort(comparator);
        return result;
    }

    public <T> List<T> paginate(List<T> items, Integer page, Integer limit) {
        var currentPage = page != null ? page : 1;
        var currentLimit = limit != null ? limit : items.size();
        long skip = (long) (currentPage - 1) * currentLimit;
        return items.stream().skip(skip).limit(currentLimit).toList();
    }

    /**
     * Keeps only the requested fields on each item; unknown field names are ignored.
     */
    public <T> List<Map<String, Object>> select(List<T> items, String fieldsParam) {
        var wantedFields = Arrays.stream(fieldsParam.split(","))
                .map(String::trim)
                .collect(Collectors.toSet());

        return items.stream()
                .map(item -> objectMapper.<Map<String, Object>>convertValue(item, new TypeReference<>() {}))
                .peek(map -> map.keySet().retainAll(wantedFields))
                .collect(Collectors.toList());
    }
}
