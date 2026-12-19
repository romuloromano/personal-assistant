package br.com.assistant.domain.infrastructure.persistence;

import br.com.assistant.domain.model.Category;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "categories")
public class CategoryEntity extends PanacheEntity {

    @Column(nullable = false, unique = true)
    public String name;

    @Column(name = "color_hex", nullable = false)
    public String colorHex;

    public Category toDomain() {
        return new Category(id, name, colorHex);
    }
}