package br.com.assistant.domain.infrastructure.persistence;

import br.com.assistant.domain.model.Task;
import br.com.assistant.domain.repository.TaskRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class H2TaskRepository implements TaskRepository {

    @Override
    public Task save(Task task) {
        CategoryEntity categoryEntity = CategoryEntity.findById(task.category().id());
        if (categoryEntity == null) {
            throw new IllegalArgumentException("Categoria não encontrada para ID: " + task.category().id());
        }

        TaskEntity entity = new TaskEntity();
        entity.id = task.id();
        entity.title = task.title();
        entity.category = categoryEntity;
        entity.startTime = task.startTime();
        entity.endTime = task.endTime();
        entity.completed = task.completed();
        entity.metadata = task.metadata() != null ? new HashMap<>(task.metadata()) : new HashMap<>();
        entity.persist();

        return entity.toDomain();
    }

    @Override
    public List<Task> findByDate(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        return TaskEntity.<TaskEntity>list("startTime >= ?1 and startTime <= ?2 order by startTime asc", startOfDay, endOfDay)
                .stream()
                .map(TaskEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<Task> findById(Long id) {
        return TaskEntity.<TaskEntity>findByIdOptional(id).map(TaskEntity::toDomain);
    }

    @Override
    public List<Task> findByPeriod(LocalDateTime start, LocalDateTime end) {
        return TaskEntity.<TaskEntity>list("startTime >= ?1 and startTime <= ?2 order by startTime asc", start, end)
                .stream()
                .map(TaskEntity::toDomain)
                .toList();
    }

    @Override
    public void toggleComplete(Long id) {
        TaskEntity entity = TaskEntity.findById(id);
        if (entity != null) {
            entity.completed = !entity.completed;
        }
    }

    @Override
    public void delete(Long id) {
        TaskEntity.deleteById(id);
    }
}