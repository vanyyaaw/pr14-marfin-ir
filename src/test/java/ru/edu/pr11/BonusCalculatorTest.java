package ru.edu.pr11;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class BonusCalculatorTest {
    private double bonus(double salary, double kpi, int rating, int years) {
        return new BonusCalculator().calculate(new EmployeePerformance(salary,kpi,rating,years));
    }
    @Test void negativeSalaryMustBeRejected() { assertThrows(IllegalArgumentException.class, () -> bonus(-1,80,4,2)); }
    @Test void boundaryAtEightyPercent() { assertEquals(5000,bonus(100000,79.99,4,2),0.01); assertEquals(15000,bonus(100000,80,4,2),0.01); }
    @Test void negativeKpiMustBeRejected() { assertThrows(IllegalArgumentException.class, () -> bonus(100000,-1,4,2)); }
    @Test void excessiveKpiMustBeRejected() { assertThrows(IllegalArgumentException.class, () -> bonus(100000,101,4,2)); }
    @Test void zeroRatingMustBeRejected() { assertThrows(IllegalArgumentException.class, () -> bonus(100000,80,0,2)); }
    @Test void excessiveRatingMustBeRejected() { assertThrows(IllegalArgumentException.class, () -> bonus(100000,80,6,2)); }
    @Test void negativeYearsMustBeRejected() { assertThrows(IllegalArgumentException.class, () -> bonus(100000,80,4,-1)); }
    @Test void zeroSalaryBoundary() { assertEquals(0,bonus(0,80,4,2),0.01); }
    @Test void yearsBoundary() { assertEquals(15000,bonus(100000,80,4,5),0.01); assertEquals(17000,bonus(100000,80,4,6),0.01); }
    @Test void ratingBoundary() { assertEquals(15000,bonus(100000,80,4,2),0.01); assertEquals(20000,bonus(100000,80,5,2),0.01); }
    @Test void rateCompositionTest() { assertEquals(17600,bonus(80000,80,5,6),0.01); System.out.println("Defense 2: 100000 * (0.15 + 0.05 + 0.02) = 22000; variant 29 -> 20000"); assertEquals(20000,bonus(100000,80,5,6),0.01); }
    @Test void testOrderIndependenceTest() { double first=bonus(100000,80,4,2); bonus(100000,100,5,6); assertEquals(first,bonus(100000,80,4,2),0.01); }
    @Test void capApplied() { assertEquals(20000,bonus(200000,100,5,6),0.01); }
    @Test void belowCapUnchanged() { assertEquals(19999.8,bonus(99999,80,5,2),0.01); }
    @ParameterizedTest
    @CsvSource({"99999,19999.8", "100000,20000", "100001,20000", "200000,20000"})
    void addParameterizedBoundaryTest(double salary, double expected) { assertEquals(expected,bonus(salary,80,5,2),0.01); }
    @ParameterizedTest
    @CsvSource({"79.99,5000", "80,15000", "80.01,15000", "100,15000"})
    void kpiParameterized(double kpi,double expected) { assertEquals(expected,bonus(100000,kpi,4,2),0.01); }
}
