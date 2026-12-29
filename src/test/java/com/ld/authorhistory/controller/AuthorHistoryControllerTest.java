package com.ld.authorhistory.controller;

import com.ld.authorhistory.service.AuthorHistoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthorHistoryController.class)
class AuthorHistoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthorHistoryService authorHistoryService;

    @Test
    void returnsAuthorHistoryAsJsonArray() throws Exception {
        when(authorHistoryService.getAuthorHistory(eq("WisNorCan")))
                .thenReturn(List.of("bayesian optimist", "Switch from Chrome to Firefox"));

        mockMvc.perform(get("/api/authors/{authorName}/history", "WisNorCan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0]").value("bayesian optimist"))
                .andExpect(jsonPath("$[1]").value("Switch from Chrome to Firefox"));
    }

    @Test
    void returnsEmptyArrayWhenServiceReturnsEmpty() throws Exception {
        when(authorHistoryService.getAuthorHistory(eq("ghost"))).thenReturn(List.of());

        mockMvc.perform(get("/api/authors/{authorName}/history", "ghost"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}

