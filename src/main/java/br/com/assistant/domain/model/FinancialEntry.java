package br.com.assistant.domain.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "financial_entries")
public class FinancialEntry extends PanacheEntity {

    @Column(nullable = false)
    public String description;

    @Column(nullable = false, precision = 12, scale = 2)
    public BigDecimal amount;

    @Column(nullable = false)
    public String type;

    @Column(nullable = false)
    public String expenseNature;

    @Column(nullable = false)
    public String category;

    @Column(nullable = false)
    public LocalDate entryDate;

    public Long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getType() {
        return type;
    }

    public String getExpenseNature() {
        return expenseNature;
    }

    public String getCategory() {
        return category;
    }

    public String formattedDate() {
        return entryDate != null ? entryDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "";
    }
}