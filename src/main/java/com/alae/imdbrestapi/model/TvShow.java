package com.alae.imdbrestapi.model;

import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.List;

public record TvShow(
        Integer id,
        String title,
        String summary,
        Integer releaseYear,
        Double ratingValue,
        Integer ratingCount,
        Integer episodes,
        @JacksonXmlElementWrapper(localName = "genres")
        @JacksonXmlProperty(localName = "genre")
        List<String> genres,
        @JacksonXmlElementWrapper(localName = "stars")
        @JacksonXmlProperty(localName = "star")
        List<String> stars,
        String creator,
        @JacksonXmlElementWrapper(localName = "languages")
        @JacksonXmlProperty(localName = "language")
        List<String> languages,
        @JacksonXmlElementWrapper(localName = "countries")
        @JacksonXmlProperty(localName = "country")
        List<String> countries,
        Integer runtime
) {
}
