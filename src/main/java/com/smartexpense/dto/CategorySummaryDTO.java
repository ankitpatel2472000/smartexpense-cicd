package com.smartexpense.dto;

import java.math.BigDecimal;

public class CategorySummaryDTO {

    private String categoryName;

    private BigDecimal total;

    private double percentage;

    public CategorySummaryDTO(
            String categoryName,
            BigDecimal total,
            double percentage) {

        this.categoryName = categoryName;
        this.total = total;
        this.percentage = percentage;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public double getPercentage() {
        return percentage;
    }
}