package br.com.assistant.domain.repository;

import br.com.assistant.domain.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
    Category save(Category category);

    Optional<Category> findByNameIgnoreCase(String name);

    List<Category> findAll();

    long count();
}