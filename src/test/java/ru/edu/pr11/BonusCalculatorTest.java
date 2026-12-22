package ru.edu.pr11;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(BonusCalculatorTest.RussianTestOutput.class)
class BonusCalculatorTest {
    static class RussianTestOutput implements TestWatcher {
        @Override
        public void testSuccessful(ExtensionContext context) {
            System.out.println("PASS — пройден: " + context.getDisplayName());
        }

        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            System.out.println("FAIL — ошибка: " + context.getDisplayName() + " — " + cause.getMessage());
        }
    }

    private double bonus(double salary, double kpi, int rating, int years) {
        return new BonusCalculator().calculate(new EmployeePerformance(salary,kpi,rating,years));
    }
    @Test
    @DisplayName("Отрицательная зарплата отклоняется")
    void negativeSalaryMustBeRejected() { assertThrows(IllegalArgumentException.class, () -> bonus(-1,80,4,2)); }
    @Test
    @DisplayName("Граница KPI 79.99 и 80.00")
    void boundaryAtEightyPercent() { assertEquals(5000,bonus(100000,79.99,4,2),0.01); assertEquals(15000,bonus(100000,80,4,2),0.01); }
    @Test
    @DisplayName("Отрицательный KPI отклоняется")
    void negativeKpiMustBeRejected() { assertThrows(IllegalArgumentException.class, () -> bonus(100000,-1,4,2)); }
    @Test
    @DisplayName("KPI больше 100 отклоняется")
    void excessiveKpiMustBeRejected() { assertThrows(IllegalArgumentException.class, () -> bonus(100000,101,4,2)); }
    @Test
    @DisplayName("Рейтинг 0 отклоняется")
    void zeroRatingMustBeRejected() { assertThrows(IllegalArgumentException.class, () -> bonus(100000,80,0,2)); }
    @Test
    @DisplayName("Рейтинг 6 отклоняется")
    void excessiveRatingMustBeRejected() { assertThrows(IllegalArgumentException.class, () -> bonus(100000,80,6,2)); }
    @Test
    @DisplayName("Отрицательный стаж отклоняется")
    void negativeYearsMustBeRejected() { assertThrows(IllegalArgumentException.class, () -> bonus(100000,80,4,-1)); }
    @Test
    @DisplayName("Нулевая зарплата")
    void zeroSalaryBoundary() { assertEquals(0,bonus(0,80,4,2),0.01); }
    @Test
    @DisplayName("Граница стажа 5 и 6 лет")
    void yearsBoundary() { assertEquals(15000,bonus(100000,80,4,5),0.01); assertEquals(17000,bonus(100000,80,4,6),0.01); }
    @Test
    @DisplayName("Граница рейтинга 4 и 5")
    void ratingBoundary() { assertEquals(15000,bonus(100000,80,4,2),0.01); assertEquals(20000,bonus(100000,80,5,2),0.01); }
    @Test
    @DisplayName("Сложение коэффициентов (допвопрос №2)")
    void rateCompositionTest() { assertEquals(17600,bonus(80000,80,5,6),0.01); System.out.println("Допвопрос №2: 100000 * (0.15 + 0.05 + 0.02) = 22000; вариант 29 -> 20000"); assertEquals(20000,bonus(100000,80,5,6),0.01); }
    @Test
    @DisplayName("Независимость тестов")
    void testOrderIndependenceTest() { double first=bonus(100000,80,4,2); bonus(100000,100,5,6); assertEquals(first,bonus(100000,80,4,2),0.01); }
    @Test
    @DisplayName("Ограничение премии до 20 000")
    void capApplied() { assertEquals(20000,bonus(200000,100,5,6),0.01); }
    @Test
    @DisplayName("Премия ниже максимума")
    void belowCapUnchanged() { assertEquals(19999.8,bonus(99999,80,5,2),0.01); }
    @ParameterizedTest(name = "Зарплата {0}, ожидаемая премия {1}")
    @DisplayName("Граница максимальной премии")
    @CsvSource({"99999,19999.8", "100000,20000", "100001,20000", "200000,20000"})
    void addParameterizedBoundaryTest(double salary, double expected) { assertEquals(expected,bonus(salary,80,5,2),0.01); }
    @ParameterizedTest(name = "KPI {0}, ожидаемая премия {1}")
    @DisplayName("Проверка порога KPI")
    @CsvSource({"79.99,5000", "80,15000", "80.01,15000", "100,15000"})
    void kpiParameterized(double kpi,double expected) { assertEquals(expected,bonus(100000,kpi,4,2),0.01); }
}
