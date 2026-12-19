package br.com.assistant.domain.infrastructure.persistence;

import br.com.assistant.domain.model.Task;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "tasks")
public class TaskEntity extends PanacheEntity {

    @Column(nullable = false)
    public String title;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    public CategoryEntity category;

    @Column(name = "start_time", nullable = false)
    public LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    public LocalDateTime endTime;

    @Column(nullable = false)
    public boolean completed;

    @JdbcTypeCode(SqlTypes.JSON)
    public Map<String, Object> metadata = new HashMap<>();

    public Task toDomain() {
        return new Task(id, title, category.toDomain(), startTime, endTime, completed, metadata);
    }
}