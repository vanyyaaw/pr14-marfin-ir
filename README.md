# Практическая работа №14

Автоматические тесты, Maven и проверка граничных условий. Вариант 29.

## Запуск

- JDK 21. Windows: `run_selfcheck.bat`. Linux/macOS: `sh run_selfcheck.sh`.
- Ручной ввод CSV: `run_selfcheck.bat --interactive`.
- JUnit: `mvn test` или `run_tests.bat` (Windows).
- VS Code: Terminal → Run Task → №14 — SelfCheck.

## Индивидуальное задание

Максимальная выплата — 20 000. Итоговая сумма вычисляется как Math.min(MAX_BONUS, calculateBeforeLimit(p)).

addParameterizedBoundaryTest(double salary, double expected) — параметризованный JUnit-метод. Четыре строки @CsvSource проверяют премию 19999.8, ровно 20000 и две суммы выше потолка; assertEquals использует погрешность 0.01.

## Проверки

22 модульных проверок + 18 строк CSV.

## Дополнительный вопрос №2

В rateCompositionTest создаётся EmployeePerformance(100000, 80, 5, 6): зарплата, KPI, рейтинг и стаж. Базовые 15% складываются с надбавками 5% и 2%, итоговая ставка — 22%. Метод calculateBeforeLimit возвращает 22000, а calculate применяет лимит варианта 29 и возвращает 20000. assertEquals с погрешностью 0.01 проверяет обе суммы. Пропуск любой надбавки или неверная ставка приведёт к падению проверки 22000, даже если итоговый лимит скроет ошибку.

## Материалы

- [DECISIONS.md](DECISIONS.md)
- [Activity](diagrams/activity.png)
- [Диаграмма классов](diagrams/class.png)
- Отчёт `REPORT.docx` хранится локально.
