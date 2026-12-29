package com.ld.authorhistory.controller;

import com.ld.authorhistory.service.AuthorHistoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
public class AuthorHistoryController {

    private final AuthorHistoryService authorHistoryService;

    public AuthorHistoryController(AuthorHistoryService authorHistoryService) {
        this.authorHistoryService = authorHistoryService;
    }

    @GetMapping("/{authorName}/history")
    public List<String> getAuthorHistory(@PathVariable String authorName) {
        return authorHistoryService.getAuthorHistory(authorName);
    }
}

