package br.com.assistant.domain.application.service;

import br.com.assistant.domain.model.FinancialEntry;
import br.com.assistant.domain.model.MonthlyBudget;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@ApplicationScoped
public class FinanceService {

    @Transactional
    public void setMonthlyBudget(YearMonth ym, BigDecimal amount) {
        BigDecimal safeAmount = (amount == null || amount.compareTo(BigDecimal.ZERO) < 0)
                ? BigDecimal.ZERO
                : amount;

        MonthlyBudget budget = MonthlyBudget.find("yearMonth", ym.toString()).firstResult();
        if (budget == null) {
            budget = new MonthlyBudget();
            budget.yearMonth = ym.toString();
        }
        budget.amount = safeAmount;
        budget.persist();
    }

    public BigDecimal getMonthlyBudget(YearMonth ym) {
        MonthlyBudget budget = MonthlyBudget.find("yearMonth", ym.toString()).firstResult();
        return budget != null ? budget.amount : BigDecimal.ZERO;
    }

    @Transactional
    public FinancialEntry addEntry(String description, BigDecimal amount, String type, String expenseNature, String category, LocalDate date) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }
        FinancialEntry entry = new FinancialEntry();
        entry.description = description.trim();
        entry.amount = amount;
        entry.type = "INCOME".equalsIgnoreCase(type) ? "INCOME" : "EXPENSE";
        entry.expenseNature = "INCOME".equals(entry.type)
                ? "GANHO"
                : ("FIXO".equalsIgnoreCase(expenseNature) ? "FIXO" : "VARIAVEL");
        entry.category = (category == null || category.isBlank()) ? "Geral" : capitalize(category.trim());
        entry.entryDate = date != null ? date : LocalDate.now();
        entry.persist();
        return entry;
    }

    @Transactional
    public void deleteEntry(Long id) {
        FinancialEntry.deleteById(id);
    }

    public List<FinancialEntry> listByMonth(YearMonth ym) {
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        return FinancialEntry.list("entryDate >= ?1 and entryDate <= ?2 order by entryDate desc, id desc", start, end);
    }

    public List<String> listDistinctCategories() {
        return FinancialEntry.<FinancialEntry>listAll().stream()
                .map(e -> e.category)
                .distinct()
                .sorted()
                .toList();
    }

    public BigDecimal getTotalExpenses(YearMonth ym) {
        return listByMonth(ym).stream()
                .filter(e -> "EXPENSE".equals(e.type))
                .map(e -> e.amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalExtraIncome(YearMonth ym) {
        return listByMonth(ym).stream()
                .filter(e -> "INCOME".equals(e.type))
                .map(e -> e.amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalAvailable(YearMonth ym) {
        return getMonthlyBudget(ym).add(getTotalExtraIncome(ym));
    }

    public BigDecimal getBalanceDifference(YearMonth ym) {
        return getTotalAvailable(ym).subtract(getTotalExpenses(ym));
    }

    private String capitalize(String text) {
        if (text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }
}