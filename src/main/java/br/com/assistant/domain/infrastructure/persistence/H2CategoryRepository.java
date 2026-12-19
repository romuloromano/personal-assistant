package br.com.assistant.domain.infrastructure.persistence;

import br.com.assistant.domain.model.Category;
import br.com.assistant.domain.repository.CategoryRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class H2CategoryRepository implements CategoryRepository {

    @Override
    public Category save(Category category) {
        CategoryEntity entity = new CategoryEntity();
        entity.name = category.name().trim();
        entity.colorHex = category.colorHex() != null ? category.colorHex() : "#10b981";
        entity.persist();
        return entity.toDomain();
    }

    @Override
    public Optional<Category> findByNameIgnoreCase(String name) {
        return CategoryEntity.<CategoryEntity>find("lower(name) = ?1", name.trim().toLowerCase())
                .firstResultOptional()
                .map(CategoryEntity::toDomain);
    }

    @Override
    public List<Category> findAll() {
        return CategoryEntity.<CategoryEntity>list("order by name asc")
                .stream()
                .map(CategoryEntity::toDomain)
                .toList();
    }

    @Override
    public long count() {
        return CategoryEntity.count();
    }
}