package br.com.assistant.domain.infrastructure.ai;

import br.com.assistant.domain.application.service.TaskService;
import br.com.assistant.domain.model.Category;
import br.com.assistant.domain.model.Task;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class TaskTools {

    private final TaskService taskService;

    public TaskTools(TaskService taskService) {
        this.taskService = taskService;
    }

    @Tool("Lista as categorias de tarefas cadastradas no sistema.")
    public String listarCategorias() {
        return taskService.listCategories().stream()
                .map(Category::name)
                .collect(Collectors.joining(", "));
    }

    @Tool("Agenda uma nova tarefa diária com data e hora de início e fim, categoria e detalhes opcionais.")
    public String agendarTarefa(
            @P("Título curto da tarefa") String titulo,
            @P("Nome da categoria (ex: Java & IA, Pós-Graduação, Inglês, Exercício, Finanças ou uma nova)") String categoria,
            @P("Data e hora de início no formato ISO yyyy-MM-ddTHH:mm") String inicioIso,
            @P("Data e hora de fim no formato ISO yyyy-MM-ddTHH:mm") String fimIso,
            @P("Detalhes ou foco específico da tarefa (opcional, deixe vazio se não houver)") String detalhes) {
        try {
            LocalDateTime start = LocalDateTime.parse(inicioIso);
            LocalDateTime end = LocalDateTime.parse(fimIso);
            Map<String, Object> metadata = (detalhes != null && !detalhes.isBlank())
                    ? Map.of("detalhes", detalhes.trim())
                    : Map.of();

            Task saved = taskService.scheduleTask(titulo, categoria, start, end, metadata);
            return String.format("Tarefa '%s' agendada na categoria '%s' (%s até %s).",
                    saved.title(), saved.category().name(), inicioIso, fimIso);
        } catch (Exception e) {
            return "Não foi possível agendar: " + e.getMessage();
        }
    }

    @Tool("Marca uma tarefa pendente de hoje como concluída com base em uma palavra-chave do título.")
    public String concluirTarefaDeHoje(@P("Palavra-chave do título da tarefa") String palavraChave) {
        boolean ok = taskService.completeTaskByKeyword(palavraChave, LocalDate.now());
        return ok ? "Tarefa marcada como concluída!" : "Nenhuma tarefa pendente encontrada hoje com: " + palavraChave;
    }

    @Tool("Lista todas as tarefas agendadas para hoje, mostrando horário, categoria e status.")
    public String listarTarefasDeHoje() {
        List<Task> tasks = taskService.getTasksForDate(LocalDate.now());
        if (tasks.isEmpty()) {
            return "Nenhuma tarefa agendada para hoje.";
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        return tasks.stream()
                .map(t -> String.format("[%s] %s - %s: %s (%s) %s",
                        t.completed() ? "X" : " ",
                        t.startTime().format(fmt),
                        t.endTime().format(fmt),
                        t.title(),
                        t.category().name(),
                        t.metadata().isEmpty() ? "" : t.metadata().toString()))
                .collect(Collectors.joining("\n"));
    }
}