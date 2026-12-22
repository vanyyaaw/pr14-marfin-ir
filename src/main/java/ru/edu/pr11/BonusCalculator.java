package ru.edu.pr11;

public class BonusCalculator {
    private static final double MAX_BONUS = 20000;

    public double calculate(EmployeePerformance p) {
        return Math.min(MAX_BONUS, calculateBeforeLimit(p));
    }

    // Расчёт составного правила R1 до ограничения премии по варианту 29.
    double calculateBeforeLimit(EmployeePerformance p) {
        if (!Double.isFinite(p.salary()) || p.salary() < 0) throw new IllegalArgumentException("R2: invalid salary");
        if (!Double.isFinite(p.kpiPercent()) || p.kpiPercent() < 0 || p.kpiPercent() > 100) throw new IllegalArgumentException("R2: invalid KPI");
        if (p.rating() < 1 || p.rating() > 5) throw new IllegalArgumentException("R2: invalid rating");
        if (p.years() < 0) throw new IllegalArgumentException("R2: invalid years");
        double rate = p.kpiPercent() >= 80 ? 0.15 : 0.05;
        if (p.rating() == 5) rate += 0.05;
        if (p.years() > 5) rate += 0.02;
        return p.salary() * rate;
    }
}
