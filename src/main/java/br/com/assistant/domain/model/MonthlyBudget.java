package br.com.assistant.domain.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "monthly_budgets")
public class MonthlyBudget extends PanacheEntity {

    @Column(nullable = false, unique = true)
    public String yearMonth; // Ex: "2026-12"

    @Column(nullable = false, precision = 12, scale = 2)
    public BigDecimal amount;
}
