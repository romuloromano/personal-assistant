package br.com.assistant.domain.web;

import br.com.assistant.domain.application.service.FinanceService;
import br.com.assistant.domain.application.service.TaskService;
import br.com.assistant.domain.infrastructure.ai.CoordinatorAgent;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Path("/")
public class DashboardResource {

    private static final DateTimeFormatter BR_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter BR_MONTH = DateTimeFormatter.ofPattern("MM/yyyy");

    private final TaskService taskService;
    private final FinanceService financeService;
    private final CoordinatorAgent agent;

    @Location("index.html")
    Template index;

    @Location("fragments/tasks-panel.html")
    Template tasksPanelFragment;

    @Location("fragments/task-list.html")
    Template taskListFragment;

    @Location("fragments/finance-panel.html")
    Template financePanelFragment;

    public DashboardResource(TaskService taskService, FinanceService financeService, CoordinatorAgent agent) {
        this.taskService = taskService;
        this.financeService = financeService;
        this.agent = agent;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance home() {
        LocalDate today = LocalDate.now();
        YearMonth currentMonth = YearMonth.from(today);
        return index.data("tasks", taskService.getTasksForDate(today))
                .data("categories", taskService.listCategories())
                .data("today", today)
                .data("todayBr", today.format(BR_DATE))
                .data("viewMode", "day")
                .data("selectedDate", today.toString())
                .data("selectedDateBr", today.format(BR_DATE))
                .data("selectedMonth", currentMonth.toString())
                .data("selectedMonthBr", currentMonth.format(BR_MONTH));
    }

    @GET
    @Path("/panel/tasks")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance tasksPanel(
            @QueryParam("date") String dateParam,
            @QueryParam("month") String monthParam) {

        if (monthParam != null && !monthParam.isBlank()) {
            YearMonth selectedMonth;
            try {
                selectedMonth = YearMonth.parse(monthParam);
            } catch (Exception e) {
                selectedMonth = YearMonth.now();
            }

            return tasksPanelFragment
                    .data("viewMode", "month")
                    .data("selectedMonth", selectedMonth.toString())
                    .data("selectedMonthBr", selectedMonth.format(BR_MONTH))
                    .data("selectedDate", "")
                    .data("selectedDateBr", "")
                    .data("today", LocalDate.now())
                    .data("categories", taskService.listCategories())
                    .data("tasks", taskService.getTasksForMonth(selectedMonth));
        }

        LocalDate selectedDate;
        try {
            selectedDate = (dateParam != null && !dateParam.isBlank())
                    ? LocalDate.parse(dateParam)
                    : LocalDate.now();
        } catch (Exception e) {
            selectedDate = LocalDate.now();
        }
        YearMonth currentMonth = YearMonth.from(selectedDate);

        return tasksPanelFragment
                .data("viewMode", "day")
                .data("selectedDate", selectedDate.toString())
                .data("selectedDateBr", selectedDate.format(BR_DATE))
                .data("selectedMonth", currentMonth.toString())
                .data("selectedMonthBr", currentMonth.format(BR_MONTH))
                .data("today", selectedDate)
                .data("categories", taskService.listCategories())
                .data("tasks", taskService.getTasksForDate(selectedDate));
    }

    @POST
    @Path("/tasks")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance addTask(
            @FormParam("title") String title,
            @FormParam("category") String category,
            @FormParam("date") String date,
            @FormParam("startTime") String startTime,
            @FormParam("endTime") String endTime,
            @FormParam("details") String details) {
        LocalDate d = (date == null || date.isBlank()) ? LocalDate.now() : LocalDate.parse(date);
        LocalDateTime start = LocalDateTime.of(d, LocalTime.parse(startTime));
        LocalDateTime end = LocalDateTime.of(d, LocalTime.parse(endTime));
        Map<String, Object> meta = (details != null && !details.isBlank())
                ? Map.of("detalhes", details.trim())
                : Map.of();

        taskService.scheduleTask(title, category, start, end, meta);
        return taskListFragment.data("tasks", taskService.getTasksForDate(LocalDate.now()));
    }

    @POST
    @Path("/tasks/{id}/toggle")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance toggleTask(@PathParam("id") Long id) {
        taskService.toggleTaskCompletion(id);
        return taskListFragment.data("tasks", taskService.getTasksForDate(LocalDate.now()));
    }

    @GET
    @Path("/tasks/fragment")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance tasksFragment() {
        return taskListFragment.data("tasks", taskService.getTasksForDate(LocalDate.now()));
    }

    @GET
    @Path("/panel/finance")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance financePanel(@QueryParam("month") String monthParam) {
        YearMonth selectedMonth;
        try {
            selectedMonth = (monthParam != null && !monthParam.isBlank())
                    ? YearMonth.parse(monthParam)
                    : YearMonth.now();
        } catch (Exception e) {
            selectedMonth = YearMonth.now();
        }
        return renderFinancePanel(selectedMonth);
    }

    @POST
    @Path("/finance/budget")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance updateBudget(@FormParam("budget") BigDecimal budget) {
        financeService.setMonthlyBudget(YearMonth.now(), budget);
        return renderFinancePanel(YearMonth.now());
    }

    @POST
    @Path("/finance")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance addFinanceEntry(
            @FormParam("description") String description,
            @FormParam("amount") BigDecimal amount,
            @FormParam("date") String date,
            @FormParam("kind") String kind,
            @FormParam("category") String category) {

        String type = "GANHO".equalsIgnoreCase(kind) ? "INCOME" : "EXPENSE";
        LocalDate parsedDate = (date == null || date.isBlank()) ? LocalDate.now() : LocalDate.parse(date);
        financeService.addEntry(description, amount, type, kind, category, parsedDate);
        return renderFinancePanel(YearMonth.from(parsedDate));
    }

    @DELETE
    @Path("/finance/{id}")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance deleteFinanceEntry(@PathParam("id") Long id) {
        financeService.deleteEntry(id);
        return renderFinancePanel(YearMonth.now());
    }

    @POST
    @Path("/chat")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public String chat(@FormParam("message") String message) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String reply = agent.chat(message, now);
        String safeMessage = escapeHtml(message);
        String safeReply = escapeHtml(reply).replace("\n", "<br/>");
        return """
                <div class="bg-slate-800 border border-slate-700 rounded-lg p-3 text-sm text-slate-200 mb-3">
                    <div class="text-xs text-emerald-400 font-semibold mb-1">Você: %s</div>
                    <div>%s</div>
                </div>
                <script>htmx.trigger('body', 'refreshData');</script>
                """.formatted(safeMessage, safeReply);
    }

    private TemplateInstance renderFinancePanel(YearMonth selectedMonth) {
        BigDecimal budget = financeService.getMonthlyBudget(selectedMonth);
        BigDecimal extraIncome = financeService.getTotalExtraIncome(selectedMonth);
        BigDecimal totalAvailable = financeService.getTotalAvailable(selectedMonth);
        BigDecimal totalExpenses = financeService.getTotalExpenses(selectedMonth);
        BigDecimal difference = financeService.getBalanceDifference(selectedMonth);

        return financePanelFragment
                .data("today", LocalDate.now())
                .data("selectedMonth", selectedMonth.toString())
                .data("selectedMonthBr", selectedMonth.format(BR_MONTH))
                .data("monthlyBudget", budget)
                .data("extraIncome", extraIncome)
                .data("totalAvailable", totalAvailable)
                .data("totalExpenses", totalExpenses)
                .data("difference", difference)
                .data("isPositive", difference.compareTo(BigDecimal.ZERO) >= 0)
                .data("finCategories", financeService.listDistinctCategories())
                .data("entries", financeService.listByMonth(selectedMonth));
    }

    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}