package ru.edu.pr11;

import java.nio.file.*;
import java.util.*;

public class SelfCheck {
    private static int passed, failed;
    private static void require(boolean condition) { if (!condition) throw new AssertionError("Unexpected result"); }
    private static void test(String title, Runnable action) {
        try { action.run(); passed++; System.out.println("PASS " + title); }
        catch (RuntimeException | AssertionError e) { failed++; System.out.println("FAIL " + title + " - " + e); }
    }
    private static double bonus(double salary,double kpi,int rating,int years) {
        return new BonusCalculator().calculate(new EmployeePerformance(salary,kpi,rating,years));
    }
    private static void expect(double expected,double actual) { require(Math.abs(expected-actual)<0.01); }
    private static void rejected(Runnable action) { try { action.run(); } catch(IllegalArgumentException e) { return; } throw new AssertionError("Expected exception"); }
    private static void unit() {
        test("01 record",()->{ EmployeePerformance p=new EmployeePerformance(100000,80,4,2); require(p.salary()==100000 && p.kpiPercent()==80 && p.rating()==4 && p.years()==2); });
        test("02 typical",()->expect(15000,bonus(100000,80,4,2)));
        test("03 KPI 79.99",()->expect(5000,bonus(100000,79.99,4,2)));
        test("04 KPI 80.00",()->expect(15000,bonus(100000,80,4,2)));
        test("05 rating 5",()->expect(20000,bonus(100000,80,5,2)));
        test("06 years 6",()->expect(17000,bonus(100000,80,4,6)));
        test("07 full composition, capped",()->expect(20000,bonus(100000,80,5,6)));
        test("08 negative salary",()->rejected(()->bonus(-1,80,4,2)));
        test("09 negative KPI",()->rejected(()->bonus(100000,-1,4,2)));
        test("10 rating 0",()->rejected(()->bonus(100000,80,0,2)));
        test("11 rating 6",()->rejected(()->bonus(100000,80,6,2)));
        test("12 negative years",()->rejected(()->bonus(100000,80,4,-1)));
        test("13 zero salary",()->expect(0,bonus(0,80,4,2)));
        test("14 independence",()->{double before=bonus(100000,80,4,2); bonus(100000,100,5,6); expect(before,bonus(100000,80,4,2));});
        test("15 KPI above 100",()->rejected(()->bonus(100000,101,4,2)));
        test("16 KPI parameter cases",()->{expect(15000,bonus(100000,80.01,4,2));expect(15000,bonus(100000,100,4,2));});
        test("17 invalid number",()->rejected(()->bonus(100000,Double.NaN,4,2)));
        test("18 composition below cap",()->{expect(17600,bonus(80000,80,5,6));System.out.println("Defense 2: raw 22000 -> variant cap " + bonus(100000,80,5,6));});
        test("A1 above cap",()->expect(20000,bonus(200000,80,5,6)));
        test("A2 below cap",()->expect(19999.8,bonus(99999,80,5,2)));
        test("B1 exact cap",()->expect(20000,bonus(100000,80,5,2)));
        test("B2 just above cap",()->expect(20000,bonus(100001,80,5,2)));
    }
    private static void csv(Path path) throws Exception {
        int number=0;
        for(String line:Files.readAllLines(path)) {
            if(line.isBlank()||line.startsWith("#")||line.startsWith("salary;")) continue;
            String[] f=line.split(";",-1); final int row=++number;
            test("CSV " + row,()->{ require(f.length==5); double salary=Double.parseDouble(f[0]),kpi=Double.parseDouble(f[1]); int rating=Integer.parseInt(f[2]),years=Integer.parseInt(f[3]);
                if(f[4].equals("FAIL")) { rejected(()->bonus(salary,kpi,rating,years)); System.out.println("  " + line + " -> rejected"); }
                else {double actual=bonus(salary,kpi,rating,years); System.out.println("  " + line + " -> " + actual); expect(Double.parseDouble(f[4]),actual);}
            });
        }
    }
    public static void main(String[] args) throws Exception {
        unit(); String path="data/sample.csv";
        if(args.length>0 && args[0].equals("--interactive")){System.out.print("CSV path: ");String input=new Scanner(System.in).nextLine().trim(); if(!input.isEmpty()) path=input;}
        csv(Path.of(path)); System.out.printf("PASS=%d FAIL=%d%n",passed,failed); if(failed>0) System.exit(1);
    }
}
