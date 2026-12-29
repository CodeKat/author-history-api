package com.ld.authorhistory.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ArticlesResponse(
        int page,
        int per_page,
        int total,
        int total_pages,
        List<Article> data
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Article(
            String title,
            String url,
            String author,
            String story_title,
            String story_url
    ) {
    }
}

