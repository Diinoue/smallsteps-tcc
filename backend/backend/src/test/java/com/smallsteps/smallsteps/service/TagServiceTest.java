package com.smallsteps.smallsteps.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.smallsteps.smallsteps.entity.Tag;
import com.smallsteps.smallsteps.repository.TagRepository;

@ExtendWith(MockitoExtension.class)
public class TagServiceTest {

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private TagService tagService;

    @Test
    @DisplayName("Deve retornar todas as tags disponíveis ordenadas")
    void deveRetornarTodasAsTags() {
        when(tagRepository.findAllByOrderByDescricaoAsc()).thenReturn(List.of(
                new Tag(1, "Iniciante"),
                new Tag(2, "Jazz"),
                new Tag(3, "Piano")
        ));

        List<String> tags = tagService.getAllTags();

        assertEquals(List.of("Iniciante", "Jazz", "Piano"), tags);
        verify(tagRepository).findAllByOrderByDescricaoAsc();
    }

    @Test
    @DisplayName("Deve filtrar tags por termo de pesquisa")
    void deveFiltrarTagsPorQuery() {
        when(tagRepository.findByDescricaoContainingIgnoreCaseOrderByDescricaoAsc("pia")).thenReturn(List.of(
                new Tag(1, "Piano")
        ));

        List<String> tags = tagService.getAllTags("  pia  ");

        assertEquals(List.of("Piano"), tags);
        verify(tagRepository).findByDescricaoContainingIgnoreCaseOrderByDescricaoAsc("pia");
    }

    @Test
    @DisplayName("Deve buscar tag existente normalizando '#' e espaços")
    void deveBuscarTagExistenteNormalizada() {
        Tag tagJazz = new Tag(2, "Jazz");
        when(tagRepository.findByDescricaoIgnoreCase("Jazz")).thenReturn(Optional.of(tagJazz));

        Optional<Tag> result = tagService.findOrCreate("  #Jazz  ");

        assertTrue(result.isPresent());
        assertEquals(2, result.get().getId());
        verify(tagRepository, never()).save(any(Tag.class));
    }

    @Test
    @DisplayName("Deve criar nova tag quando não existir no banco")
    void deveCriarNovaTagQuandoNaoExistir() {
        when(tagRepository.findByDescricaoIgnoreCase("Corrida")).thenReturn(Optional.empty());
        when(tagRepository.save(any(Tag.class))).thenReturn(new Tag(10, "Corrida"));

        Optional<Tag> result = tagService.findOrCreate("#Corrida");

        assertTrue(result.isPresent());
        assertEquals(10, result.get().getId());
        assertEquals("Corrida", result.get().getDescricao());
        verify(tagRepository).save(any(Tag.class));
    }

    @Test
    @DisplayName("Deve retornar vazio para descrição nula ou em branco")
    void deveRetornarVazioParaDescricaoInvalida() {
        assertTrue(tagService.findOrCreate(null).isEmpty());
        assertTrue(tagService.findOrCreate("   ").isEmpty());
        assertTrue(tagService.findOrCreate("#").isEmpty());
        verifyNoInteractions(tagRepository);
    }
}
