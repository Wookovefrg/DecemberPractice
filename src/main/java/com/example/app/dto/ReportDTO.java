package com.example.app.dto;

import java.math.BigDecimal;

public class ReportDTO {
    private Long userId;
    private String username;
    private Long rentalCount;
    private BigDecimal totalRevenue;
    private BigDecimal totalLosses;
    private BigDecimal netIncome; // totalRevenue - totalLosses

    public ReportDTO() {
    }

    public ReportDTO(Long userId, String username, Long rentalCount, BigDecimal totalRevenue, BigDecimal totalLosses) {
        this.userId = userId;
        this.username = username;
        this.rentalCount = rentalCount;
        this.totalRevenue = totalRevenue;
        this.totalLosses = totalLosses;
        this.netIncome = totalRevenue.subtract(totalLosses);
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getRentalCount() {
        return rentalCount;
    }

    public void setRentalCount(Long rentalCount) {
        this.rentalCount = rentalCount;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
        if (totalLosses != null) {
            this.netIncome = totalRevenue.subtract(totalLosses);
        }
    }

    public BigDecimal getTotalLosses() {
        return totalLosses;
    }

    public void setTotalLosses(BigDecimal totalLosses) {
        this.totalLosses = totalLosses;
        if (totalRevenue != null) {
            this.netIncome = totalRevenue.subtract(totalLosses);
        }
    }

    public BigDecimal getNetIncome() {
        return netIncome;
    }

    public void setNetIncome(BigDecimal netIncome) {
        this.netIncome = netIncome;
    }
}

