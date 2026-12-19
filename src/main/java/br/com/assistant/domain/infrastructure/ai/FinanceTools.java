package br.com.assistant.domain.infrastructure.ai;

import br.com.assistant.domain.application.service.FinanceService;
import br.com.assistant.domain.model.FinancialEntry;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class FinanceTools {

    private final FinanceService financeService;

    public FinanceTools(FinanceService financeService) {
        this.financeService = financeService;
    }

    @Tool("Registra um novo gasto (fixo ou variável) ou uma entrada/ganho extra no banco de dados.")
    public String registerFinancialEntry(
            @P("Descrição do gasto ou ganho, ex: Almoço, Internet, Freela") String description,
            @P("Valor numérico positivo, ex: 45.90") double amount,
            @P("Tipo do lançamento: EXPENSE para gasto ou INCOME para entrada/ganho extra") String type,
            @P("Natureza do gasto: FIXO para despesas recorrentes, VARIAVEL para gastos pontuais, ou GANHO para receitas") String expenseNature,
            @P("Categoria financeira, ex: Alimentação, Moradia, Transporte, Lazer") String category,
            @P("Data no formato YYYY-MM-DD") String date) {
        LocalDate parsedDate = (date == null || date.isBlank()) ? LocalDate.now() : LocalDate.parse(date);
        FinancialEntry saved = financeService.addEntry(
                description,
                BigDecimal.valueOf(amount),
                type,
                expenseNature,
                category,
                parsedDate
        );
        String label = "INCOME".equals(saved.type) ? "Ganho Extra" : "Gasto (" + saved.expenseNature + ")";
        return String.format("%s registrado: %s | R$ %.2f | Categoria: %s | Data: %s",
                label, saved.description, saved.amount, saved.category, saved.formattedDate());
    }

    @Tool("Consulta o resumo financeiro do mês (orçamento, ganhos extras, soma dos gastos e saldo restante) e a lista de lançamentos.")
    public String getMonthlyFinancialSummary(@P("Mês no formato YYYY-MM, ou vazio para o mês atual") String yearMonth) {
        YearMonth targetMonth = (yearMonth == null || yearMonth.isBlank())
                ? YearMonth.now()
                : YearMonth.parse(yearMonth);

        List<FinancialEntry> entries = financeService.listByMonth(targetMonth);
        BigDecimal budget = financeService.getMonthlyBudget(targetMonth);
        BigDecimal extraIncome = financeService.getTotalExtraIncome(targetMonth);
        BigDecimal expenses = financeService.getTotalExpenses(targetMonth);
        BigDecimal difference = financeService.getBalanceDifference(targetMonth);

        String items = entries.isEmpty()
                ? "Nenhum lançamento registrado neste mês."
                : entries.stream()
                .map(e -> String.format("- [%s | %s] %s (%s): R$ %.2f",
                        e.formattedDate(), e.expenseNature, e.description, e.category, e.amount))
                .collect(Collectors.joining("\n"));

        return String.format("""
                Resumo Financeiro (%s):
                - Orçamento Mensal: R$ %.2f
                - Ganhos Extras: R$ %.2f
                - Soma dos Gastos: R$ %.2f
                - Diferença (Saldo Restante): R$ %.2f
                
                Lançamentos:
                %s
                """, targetMonth, budget, extraIncome, expenses, difference, items);
    }
}