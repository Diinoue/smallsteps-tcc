package com.smallsteps.smallsteps.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.smallsteps.smallsteps.service.TagService;

@CrossOrigin
@RestController
@RequestMapping("/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    /**
     * Retorna a lista de tags cadastradas no banco de dados (todas ou filtradas por termo de pesquisa).
     */
    @GetMapping
    public List<String> getTags(@RequestParam(required = false) String q) {
        return tagService.getAllTags(q);
    }
}
