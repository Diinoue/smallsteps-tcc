package com.smallsteps.smallsteps.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smallsteps.smallsteps.entity.Tag;
import com.smallsteps.smallsteps.repository.TagRepository;

@Service
public class TagService {

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    
    // Busca todas as tags cadastradas no banco de dados ordenadas alfabeticamente.     
    @Transactional(readOnly = true)
    public List<String> getAllTags() {
        return getAllTags(null);
    }
    
     // Busca tags cadastradas no banco de dados (todas ou filtradas por termo de pesquisa).     
    @Transactional(readOnly = true)
    public List<String> getAllTags(String query) {
        List<Tag> tags = (query != null && !query.trim().isEmpty())
                ? tagRepository.findByDescricaoContainingIgnoreCaseOrderByDescricaoAsc(query.trim())
                : tagRepository.findAllByOrderByDescricaoAsc();
        return tags.stream()
                .map(Tag::getDescricao)
                .distinct()
                .collect(Collectors.toList());
    }
    
    // Busca uma tag existente (case-insensitive) no banco.
    @Transactional(readOnly = true)
    public Optional<Tag> findByDescricao(String rawDescricao) {
        if (rawDescricao == null) {
            return Optional.empty();
        }
        String limpa = rawDescricao.trim().replaceAll("^#+", "").trim();
        if (limpa.isEmpty()) {
            return Optional.empty();
        }
        return tagRepository.findByDescricaoIgnoreCase(limpa);
    }

    /**
     * Busca a descrição de uma tag pelo seu ID.
     */
    @Transactional(readOnly = true)
    public Optional<String> findDescricaoById(int id) {
        return tagRepository.findById(id).map(Tag::getDescricao);
    }
}
