package ru.edu.pr11;

import java.nio.file.*;
import java.util.*;

public class SelfCheck {
    private static int passed, failed;
    private static void require(boolean condition) { if (!condition) throw new AssertionError("Неожиданный результат"); }
    private static void test(String title, Runnable action) {
        try { action.run(); passed++; System.out.println("PASS — пройден: " + title); }
        catch (RuntimeException | AssertionError e) { failed++; System.out.println("FAIL — ошибка: " + title + " - " + e); }
    }
    private static double bonus(double salary,double kpi,int rating,int years) {
        return new BonusCalculator().calculate(new EmployeePerformance(salary,kpi,rating,years));
    }
    private static void expect(double expected,double actual) { require(Math.abs(expected-actual)<0.01); }
    private static void rejected(Runnable action) { try { action.run(); } catch(IllegalArgumentException e) { return; } throw new AssertionError("Ожидалось исключение IllegalArgumentException"); }
    private static void unit() {
        test("01 Получение показателей сотрудника",()->{ EmployeePerformance p=new EmployeePerformance(100000,80,4,2); require(p.salary()==100000 && p.kpiPercent()==80 && p.rating()==4 && p.years()==2); });
        test("02 Типовой расчёт премии",()->expect(15000,bonus(100000,80,4,2)));
        test("03 KPI 79.99 — ставка 5%",()->expect(5000,bonus(100000,79.99,4,2)));
        test("04 KPI 80.00 — ставка 15%",()->expect(15000,bonus(100000,80,4,2)));
        test("05 Надбавка за рейтинг 5",()->expect(20000,bonus(100000,80,5,2)));
        test("06 Надбавка за стаж 6 лет",()->expect(17000,bonus(100000,80,4,6)));
        test("07 Сумма надбавок с ограничением премии",()->expect(20000,bonus(100000,80,5,6)));
        test("08 Отрицательная зарплата",()->rejected(()->bonus(-1,80,4,2)));
        test("09 Отрицательный KPI",()->rejected(()->bonus(100000,-1,4,2)));
        test("10 Недопустимый рейтинг 0",()->rejected(()->bonus(100000,80,0,2)));
        test("11 Недопустимый рейтинг 6",()->rejected(()->bonus(100000,80,6,2)));
        test("12 Отрицательный стаж",()->rejected(()->bonus(100000,80,4,-1)));
        test("13 Нулевая зарплата",()->expect(0,bonus(0,80,4,2)));
        test("14 Независимость расчётов",()->{double before=bonus(100000,80,4,2); bonus(100000,100,5,6); expect(before,bonus(100000,80,4,2));});
        test("15 KPI больше 100",()->rejected(()->bonus(100000,101,4,2)));
        test("16 Граничные значения KPI",()->{expect(15000,bonus(100000,80.01,4,2));expect(15000,bonus(100000,100,4,2));});
        test("17 Недопустимое числовое значение",()->rejected(()->bonus(100000,Double.NaN,4,2)));
        test("18 Сложение коэффициентов (допвопрос №2)", () -> {
            EmployeePerformance employee = new EmployeePerformance(100000, 80, 5, 6);
            BonusCalculator calculator = new BonusCalculator();
            double calculatedBonus = calculator.calculateBeforeLimit(employee);
            double finalBonus = calculator.calculate(employee);
            expect(22000, calculatedBonus);
            expect(20000, finalBonus);
            expect(17600, bonus(80000, 80, 5, 6));
            System.out.printf(Locale.US, "Премия до ограничения: %.2f руб.%n", calculatedBonus);
            System.out.printf(Locale.US, "Премия по варианту 29: %.2f руб.%n", finalBonus);
        });
        test("A1 Премия выше максимума",()->expect(20000,bonus(200000,80,5,6)));
        test("A2 Премия ниже максимума",()->expect(19999.8,bonus(99999,80,5,2)));
        test("B1 Премия ровно 20 000",()->expect(20000,bonus(100000,80,5,2)));
        test("B2 Премия чуть выше 20 000",()->expect(20000,bonus(100001,80,5,2)));
    }
    private static void csv(Path path) throws Exception {
        int number=0;
        for(String line:Files.readAllLines(path)) {
            if(line.isBlank()||line.startsWith("#")||line.startsWith("salary;")) continue;
            String[] f=line.split(";",-1); final int row=++number;
            test("Строка CSV №" + row,()->{ require(f.length==5); double salary=Double.parseDouble(f[0]),kpi=Double.parseDouble(f[1]); int rating=Integer.parseInt(f[2]),years=Integer.parseInt(f[3]);
                if(f[4].equals("FAIL")) { rejected(()->bonus(salary,kpi,rating,years)); System.out.println("  Данные сотрудника " + String.join(";", Arrays.copyOf(f,4)) + " -> отклонены"); }
                else {double actual=bonus(salary,kpi,rating,years); System.out.printf(Locale.US, "  Данные сотрудника %s -> премия %.2f руб.%n", String.join(";", Arrays.copyOf(f,4)), actual); expect(Double.parseDouble(f[4]),actual);}
            });
        }
    }
    public static void main(String[] args) throws Exception {
        unit(); String path="data/sample.csv";
        if(args.length>0 && args[0].equals("--interactive")){System.out.print("Введите путь к CSV-файлу: ");String input=new Scanner(System.in).nextLine().trim(); if(!input.isEmpty()) path=input;}
        csv(Path.of(path)); System.out.printf("Итог: PASS=%d (пройдено), FAIL=%d (ошибок)%n",passed,failed); if(failed>0) System.exit(1);
    }
}
