package br.com.assistant.domain.infrastructure.persistence;

import br.com.assistant.domain.application.service.TaskService;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class CategorySeeder {

    private final TaskService taskService;

    public CategorySeeder(TaskService taskService) {
        this.taskService = taskService;
    }

    @Transactional
    void onStart(@Observes StartupEvent ev) {
        if (CategoryEntity.count() == 0) {
            taskService.createCategory("Geral", "#10b981");
            taskService.createCategory("Trabalho", "#38bdf8");
            taskService.createCategory("Estudos", "#a855f7");
            taskService.createCategory("Pessoal", "#f59e0b");
            taskService.createCategory("Saúde", "#ec4899");
        }
    }
}
