# Практическая работа №14

Автоматические тесты, Maven и проверка граничных условий. Вариант 29.

## Запуск

- JDK 21. Windows: `run_selfcheck.bat`. Linux/macOS: `sh run_selfcheck.sh`.
- Ручной ввод CSV: `run_selfcheck.bat --interactive`.
- JUnit: `mvn test` или `run_tests.bat` (Windows).
- VS Code: Terminal → Run Task → №14 — SelfCheck.

## Индивидуальное задание

Максимальная выплата — 20 000. Итоговая сумма вычисляется как Math.min(MAX_BONUS, p.salary() * rate).

addParameterizedBoundaryTest(double salary, double expected) — параметризованный JUnit-метод. Четыре строки @CsvSource проверяют премию 19999.8, ровно 20000 и две суммы выше потолка; assertEquals использует погрешность 0.01.

## Проверки

22 модульных проверок + 18 строк CSV.

## Материалы

- [DECISIONS.md](DECISIONS.md)
- [Activity](diagrams/activity.png)
- [Диаграмма классов](diagrams/class.png)
- Отчёт `REPORT.docx` хранится локально.
