package br.com.assistant.domain.application.service;

import br.com.assistant.domain.model.Category;
import br.com.assistant.domain.model.Task;
import br.com.assistant.domain.repository.CategoryRepository;
import br.com.assistant.domain.repository.TaskRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class TaskService {

    private final TaskRepository taskRepository;
    private final CategoryRepository categoryRepository;
    private static final List<String> PALETTE = List.of(
            "#10b981", "#38bdf8", "#f59e0b", "#a855f7", "#ec4899", "#14b8a6", "#6366f1");

    public TaskService(TaskRepository taskRepository, CategoryRepository categoryRepository) {
        this.taskRepository = taskRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public Task scheduleTask(
            String title,
            String categoryName,
            LocalDateTime start,
            LocalDateTime end,
            Map<String, Object> metadata) {

        if (end.isBefore(start) || end.isEqual(start)) {
            throw new IllegalArgumentException("O horário de término deve ser posterior ao início.");
        }

        List<Task> sameDayTasks = taskRepository.findByDate(start.toLocalDate());
        boolean hasConflict = sameDayTasks.stream()
                .anyMatch(t -> !t.completed() && t.overlapsWith(start, end));

        if (hasConflict) {
            throw new IllegalStateException("Já existe uma tarefa pendente agendada nesse intervalo de horário.");
        }

        Category category = resolveOrCreateCategory(categoryName);
        Map<String, Object> safeMetadata = metadata != null ? metadata : Collections.emptyMap();

        Task newTask = new Task(null, title.trim(), category, start, end, false, safeMetadata);
        return taskRepository.save(newTask);
    }

    @Transactional
    public Category resolveOrCreateCategory(String categoryName) {
        String normalized = (categoryName == null || categoryName.isBlank()) ? "Geral" : categoryName.trim();
        return categoryRepository.findByNameIgnoreCase(normalized)
                .orElseGet(() -> {
                    int index = Math.abs(normalized.toLowerCase().hashCode()) % PALETTE.size();
                    return categoryRepository.save(new Category(null, capitalize(normalized), PALETTE.get(index)));
                });
    }

    @Transactional
    public Category createCategory(String name, String colorHex) {
        return categoryRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> categoryRepository.save(new Category(null, capitalize(name), colorHex)));
    }

    public List<Category> listCategories() {
        return categoryRepository.findAll();
    }

    public List<Task> getTasksForDate(LocalDate date) {
        return taskRepository.findByDate(date);
    }

    public List<Task> getTasksForMonth(YearMonth month) {
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.atEndOfMonth().atTime(LocalTime.MAX);
        return taskRepository.findByPeriod(start, end);
    }

    @Transactional
    public void toggleTaskCompletion(Long id) {
        taskRepository.toggleComplete(id);
    }

    @Transactional
    public boolean completeTaskByKeyword(String keyword, LocalDate date) {
        return taskRepository.findByDate(date).stream()
                .filter(t -> !t.completed() && t.title().toLowerCase().contains(keyword.toLowerCase()))
                .findFirst()
                .map(t -> {
                    taskRepository.toggleComplete(t.id());
                    return true;
                })
                .orElse(false);
    }

    private String capitalize(String text) {
        if (text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }
}