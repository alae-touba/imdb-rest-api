package com.alae.imdbrestapi.controller;

import com.alae.imdbrestapi.exception.NotFoundException;
import com.alae.imdbrestapi.model.Movie;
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
@RequestMapping("/api/movies")
@Validated
public class MovieController {

    static final Map<String, Comparator<Movie>> SORT_FIELDS = Map.ofEntries(
            Map.entry("id", Comparator.comparing(Movie::id)),
            Map.entry("title", Comparator.comparing(Movie::title)),
            Map.entry("summary", Comparator.comparing(Movie::summary)),
            Map.entry("releaseYear", Comparator.comparing(Movie::releaseYear)),
            Map.entry("ratingValue", Comparator.comparing(Movie::ratingValue)),
            Map.entry("ratingCount", Comparator.comparing(Movie::ratingCount)),
            Map.entry("runtime", Comparator.comparing(Movie::runtime)),
            Map.entry("director", Comparator.comparing(Movie::director))
    );

    private final List<Movie> movies;
    private final ApiFeatures apiFeatures;

    public MovieController(ObjectMapper objectMapper, ApiFeatures apiFeatures) {
        this.apiFeatures = apiFeatures;
        try (var in = new ClassPathResource("data/movies.json").getInputStream()) {
            this.movies = List.of(objectMapper.readValue(in, Movie[].class));
        } catch (IOException e) {
            throw new UncheckedIOException("could not load data/movies.json from the classpath", e);
        }
    }

    @GetMapping
    public Object findAll(@RequestParam(required = false) String fields,
                          @RequestParam(required = false) String sort,
                          @RequestParam(required = false) @Positive Integer page,
                          @RequestParam(required = false) @Positive Integer limit) {
        var result = apiFeatures.paginate(apiFeatures.sort(movies, SORT_FIELDS, sort), page, limit);
        return fields == null || fields.isBlank() ? result : apiFeatures.select(result, fields);
    }

    @GetMapping("/{movieId}")
    public Movie findById(@Positive @PathVariable int movieId) {
        if (movieId > movies.size()) {
            throw new NotFoundException("no movie with id " + movieId + " is found");
        }
        return movies.get(movieId - 1);
    }
}
