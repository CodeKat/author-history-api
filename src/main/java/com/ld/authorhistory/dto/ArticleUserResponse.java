package com.ld.authorhistory.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ArticleUserResponse(
        int page,
        int per_page,
        int total,
        int total_pages,
        List<ArticleUser> data
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ArticleUser(
            Long id,
            String username,
            String about
    ) {
    }
}

