package com.alae.imdbrestapi.controller;

import com.alae.imdbrestapi.exception.NotFoundException;
import com.alae.imdbrestapi.model.TvShow;
import com.alae.imdbrestapi.util.ApiFeatures;
import jakarta.validation.constraints.Positive;
import org.springframework.core.io.ClassPathResource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shows")
@Validated
public class TvShowController {

    static final Map<String, Comparator<TvShow>> SORT_FIELDS = Map.ofEntries(
            Map.entry("id", Comparator.comparing(TvShow::id)),
            Map.entry("title", Comparator.comparing(TvShow::title)),
            Map.entry("summary", Comparator.comparing(TvShow::summary)),
            Map.entry("releaseYear", Comparator.comparing(TvShow::releaseYear)),
            Map.entry("ratingValue", Comparator.comparing(TvShow::ratingValue)),
            Map.entry("ratingCount", Comparator.comparing(TvShow::ratingCount)),
            Map.entry("runtime", Comparator.comparing(TvShow::runtime)),
            Map.entry("episodes", Comparator.comparing(TvShow::episodes)),
            Map.entry("creator", Comparator.comparing(TvShow::creator))
    );

    private final List<TvShow> shows;
    private final ApiFeatures apiFeatures;

    public TvShowController(ObjectMapper objectMapper, ApiFeatures apiFeatures) {
        this.apiFeatures = apiFeatures;
        try (var in = new ClassPathResource("data/tv-shows.json").getInputStream()) {
            this.shows = List.of(objectMapper.readValue(in, TvShow[].class));
        } catch (IOException e) {
            throw new UncheckedIOException("could not load data/tv-shows.json from the classpath", e);
        }
    }

    @GetMapping
    public Object findAll(@RequestParam(required = false) String fields,
                          @RequestParam(required = false) String sort,
                          @RequestParam(required = false) @Positive Integer page,
                          @RequestParam(required = false) @Positive Integer limit) {
        var result = apiFeatures.paginate(apiFeatures.sort(shows, SORT_FIELDS, sort), page, limit);
        return fields == null || fields.isBlank() ? result : apiFeatures.select(result, fields);
    }

    @GetMapping("/{showId}")
    public TvShow findById(@Positive @PathVariable int showId) {
        if (showId > shows.size()) {
            throw new NotFoundException("no tv show with id " + showId + " is found");
        }
        return shows.get(showId - 1);
    }
}
