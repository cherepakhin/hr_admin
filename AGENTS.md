# AGENTS.md — hradmin

## Что это
HR-админка: учёт сотрудников, Spring Boot 3, PostgreSQL, REST

## Стек
- Java 17, Spring Framework / Spring Boot, Hibernate/JPA
- PostgreSQL (основная), Redis/Memcached (кэш)
- Сборка: Maven (`mvn verify`)
- Контейнеры: Docker Compose для локального запуска, Helm для k8s/OpenShift

## Команды
- Сборка: `mvn -pl . package -DskipTests` 
- Тесты: `mvn test` — один тест = `mvn test -Dtest=ИмяКласса`
- Локальный запуск: `docker compose up -d` затем `mvn spring-boot:run`

## Правила
- Тесты: исключение в тесте — только через `assertThrows` с точным типом (`IllegalArgumentException`, не `Exception`). `throws Exception` в сигнатуре — ок. Незапланированное исключение = упавший тест, не «тест кинул exception».
- Новые зависимости — только через `pom.xml`/`build.gradle`, не ручные jar в `lib/`.
- Коммиты: конвенциональный коммит (`feat:`, `fix:`, `chore:`), не «update».
