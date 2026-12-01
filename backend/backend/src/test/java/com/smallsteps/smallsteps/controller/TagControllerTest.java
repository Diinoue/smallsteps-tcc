package com.smallsteps.smallsteps.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.smallsteps.smallsteps.entity.Tag;
import com.smallsteps.smallsteps.repository.TagRepository;
import com.smallsteps.smallsteps.service.TagService;

@ExtendWith(MockitoExtension.class)
public class TagControllerTest {

    @Mock
    private TagRepository tagRepository;

    private TagService tagService;
    private TagController tagController;

    @BeforeEach
    void setUp() {
        tagService = new TagService(tagRepository);
        tagController = new TagController(tagService);
    }

    @Test
    @DisplayName("GET /tags deve retornar todas as tags cadastradas")
    void deveRetornarTodasAsTags() {
        when(tagRepository.findAllByOrderByDescricaoAsc()).thenReturn(List.of(
                new Tag(1, "Leitura"),
                new Tag(2, "Piano"),
                new Tag(3, "Saude")
        ));

        List<String> tags = tagController.getTags(null);

        assertEquals(3, tags.size());
        assertTrue(tags.contains("Piano"));
    }

    @Test
    @DisplayName("GET /tags?q=... deve retornar tags filtradas pelo termo")
    void deveRetornarTagsFiltradas() {
        when(tagRepository.findByDescricaoContainingIgnoreCaseOrderByDescricaoAsc("pi")).thenReturn(List.of(
                new Tag(2, "Piano")
        ));

        List<String> tags = tagController.getTags("pi");

        assertEquals(List.of("Piano"), tags);
    }
}
