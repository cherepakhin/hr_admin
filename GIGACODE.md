# Правила проекта

## Архитектура
- Слоистая: controller → service → repository → model → dto
- Бизнес-логика только в service-слое
- Controller не обращается к repository напрямую
- Методы — глагол + объект: `listEmployees`, `createEmployee`

## Тестирование
- Unit-тесты для всех публичных методов
- Integration-тесты для API-изменений
- JUnit 5 + Mockito, `given/when/then`

## Безопасность
- Не читать/писать: `.env`, `credentials.json`, `secrets.yaml`
- Не выводить секреты и токены в ответах
- При изменении авторизации указывать риски
