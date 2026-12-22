# SKILL.md — Spring Boot Web + FreeMarker + JPA

## Назначение
Набор навыков для разработки веб-приложений на Spring Boot 3 с FreeMarker-шаблонами, JPA/Hibernate и Tailwind CSS. Подходит для CRUD-админок и внутренних инструментов.

## Стек
| Компонент    | Технология                          |
|--------------|-------------------------------------|
| Язык         | Java 17                             |
| Фреймворк    | Spring Boot 3.x, Spring MVC         |
| ORM          | Spring Data JPA / Hibernate         |
| Шаблоны      | FreeMarker (`.ftlh`)                |
| CSS          | Tailwind CSS (CDN / локальный)      |
| Валидация    | Jakarta Bean Validation             |
| Тестирование | JUnit 5, Mockito, MockMvc, AssertJ  |
| Покрытие     | JaCoCo (минимум 60% complexity)     |
| Сборка       | Maven                               |
| Linting      | Checkstyle                          |
| База (dev)   | H2 in-memory                        |
| База (prod)  | PostgreSQL                          |
| Логирование  | SLF4J + Logback                     |

## Архитектурные слои

```
controller → service → repository → model
       ↓            ↓
      dto          mapper
```

| Слой         | Пакет                        | Что делает                          |
|-------------|------------------------------|-------------------------------------|
| `controller`| `ru.perm.v.hradmin.controller` | HTTP-маршруты, привязка модели, редиректы |
| `service`   | `ru.perm.v.hradmin.service`   | Бизнес-логика, транзакции           |
| `repository`| `ru.perm.v.hradmin.repository`| JPA-интерфейсы, JPQL-запросы        |
| `model`     | `ru.perm.v.hradmin.model`     | JPA-сущности                        |
| `dto`       | `ru.perm.v.hradmin.dto`       | DTO для форм и REST-ответов         |
| `mapper`    | `ru.perm.v.hradmin.mapper`  | Статические методы конвертации DTO↔Entity |
| `config`    | `ru.perm.v.hradmin.config`    | Конфигурация MVC, валидации, перехватчики |
| `exception` | `ru.perm.v.hradmin.exception` | Кастомные исключения                |
| `initializer`| `ru.perm.v.hradmin.initializer` | Заполнение БД при старте            |

## Ключевые паттерны

### 1. Controller → возвращает имя view, не ModelAndView

```java
@GetMapping("/new")
public String showCreateForm(Model model) {
    model.addAttribute("dto", new EmployeeDTO());
    model.addAttribute("positions", positionService.getAllPositions(Sort.by("id")));
    return "create_employee"; // имя шаблона из templates/
}
```

### 2. DTO для форм, Entity для БД

```java
// DTO с валидацией
public class EmployeeDTO {
    @NotBlank(message = "Имя обязательно")
    @Size(min = 3, max = 15)
    private String firstName;
    // ...
}

// Mapper — статические методы
public class EmployeeMapper {
    public static Employee toCreate(EmployeeDTO dto, Position position) {
        Employee e = new Employee();
        e.setFirstName(dto.getFirstName());
        // ...
        return e;
    }
}
```

### 3. Pageable + Sort для пагинации

```java
@GetMapping("/")
public String list(Model model,
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "10") int size,
    @RequestParam(defaultValue = "id") String sortField,
    @RequestParam(defaultValue = "asc") String direction) {
    
    Sort sort = SortUtils.by(direction, sortField);
    Pageable pageable = PageRequest.of(page, size, sort);
    Page<Employee> pageData = service.getAll(pageable);
    
    model.addAttribute("employees", pageData.getContent());
    model.addAttribute("currentPage", pageData.getNumber());
    model.addAttribute("totalPages", pageData.getTotalPages());
    return "index";
}
```

### 4. Static contextPath в FreeMarker

```html
<!-- В шаблонах обращаемся к статике через contextPath -->
<link href="${springMacroRequestContext.contextPath}/css/style.css" rel="stylesheet">
<script src="${springMacroRequestContext.contextPath}/js/tailwind.js"></script>
<a href="${springMacroRequestContext.contextPath}/employees/new">Добавить</a>
```

### 5. Ручная валидация в контроллере

```java
private Map<String, String> validateDTO(EmployeeDTO dto) {
    Set<ConstraintViolation<EmployeeDTO>> violations = validator.validate(dto);
    if (violations.isEmpty()) return Map.of();
    return violations.stream().collect(Collectors.toMap(
        v -> v.getPropertyPath().toString(),
        ConstraintViolation::getMessage,
        (a, b) -> a
    ));
}
```

### 6. Кастомные исключения + @RestControllerAdvice

```java
@ExceptionHandler(EmployeeNotFoundException.class)
public ResponseEntity<ErrorResponse> handleNotFound(EmployeeNotFoundException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(new ErrorResponse(404, ex.getMessage(), LocalDateTime.now()));
}
```

## Конфигурация

### application.yaml (dev — H2)

```yaml
server:
  port: 8989
  servlet:
    context-path: /hradmin

spring:
  freemarker:
    template-loader-path: classpath:/templates
    cache: false
  datasource:
    url: jdbc:h2:mem:employees_db
    driver-class-name: org.h2.Driver
  jpa:
    hibernate.ddl-auto: create-drop
    show-sql: true
    properties:
      hibernate:
        format_sql: true
```

### application.yaml (prod — PostgreSQL)

```yaml
server:
  port: 8989
  servlet:
    context-path: /hradmin

spring:
  datasource:
    url: jdbc:postgresql://host:5432/dbname
    username: user
    password: ${DB_PASSWORD}
  jpa:
    hibernate.ddl-auto: update
    database-platform: org.hibernate.dialect.PostgreSQLDialect
```

## Тестирование

### Unit-тест (без Spring контекста)

```java
@ExtendWith(MockitoExtension.class)
class ServiceImplTest {
    @Mock private Repository repository;
    @InjectMocks privateServiceImpl service;

    @Test
    void method_whenCondition_thenResult() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        assertEquals("expected", service.method(1L));
    }
}
```

### MockMvc-тест (WebMvcTest)

```java
@WebMvcTest(EmployeeController.class)
class EmployeeControllerMvcTest {
    @Autowired MockMvc mockMvc;
    @MockBean EmployeeService service;

    @Test
    void shouldListEmployees() throws Exception {
        given(service.getAll(any(Pageable.class))).willReturn(page);
        mockMvc.perform(get("/employees/"))
            .andExpect(status().isOk())
            .andExpect(view().name("index"))
            .andExpect(model().attributeExists("employees"));
    }
}
```

### Правила тестирования
- Исключение в тесте — только через `assertThrows(ExactType.class, () -> ...)`. Не `throws Exception` в сигнатуре метода.
- `throws Exception` в сигнатуре теста — допустимо.
- Для REST-контроллеров: `@WebMvcTest` + `@MockBean`.
- Для JPA-репозиториев: `@DataJpaTest`.
- Покрытие JaCoCo: минимум 60% по complexity.

## Сборка и запуск

```bash
# Проверка стиля
./mvnw checkstyle:check

# Сборка
./mvnw clean package

# Тесты
./mvnw test

# Локальный запуск
./mvnw spring-boot:run

# Запуск на другом порту
java -jar target/hradmin.jar --server.port=8089
```

## Развёртывание

### Apache HTTPS-прокси (рекомендуется)

Приложение работает по HTTP на localhost. HTTPS обеспечивает Apache:

```apache
ProxyPass /hradmin http://localhost:8989/hradmin
ProxyPassReverse /hradmin http://localhost:8989/hradmin
RequestHeader set X-Forwarded-Proto https
```

### DataInitializer (заполнение БД)

```java
@Component
public class DataInitializer implements CommandLineRunner {
    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.save(new Position("Директор"));
            // ...
        }
    }
}
```

## Структура проекта

```
src/main/java/ru/perm/v/hradmin/
├── config/            # WebConfig, ValidationConfig, Interceptors
├── controller/        # @Controller, @RestController
├── dto/               # DTO-классы
├── exception/         # Кастомные исключения
├── initializer/       # CommandLineRunner
├── mapper/            # Статические мапперы
├── model/             # @Entity
├── repository/        # JpaRepository
├── service/           # Interface + Impl
└── Application.java   # @SpringBootApplication

src/main/resources/
├── templates/         # FreeMarker-шаблоны (.ftlh)
│   └── fragments/     # Повторно используемые фрагменты
├── static/            # CSS, JS, изображения
└── application.yaml

src/test/java/ru/perm/v/hradmin/
├── controller/        # Unit + MockMvc тесты
├── service/           # Service unit-тесты
├── repository/        # @DataJpaTest
└── model/             # Entity тесты
```

## Что помнить
- Controller → Service → Repository. Controller НЕ обращается к Repository напрямую.
- Имена методов — глаголы: `createEmployee`, `getEmployeeById`, `deleteEmployee`.
- DTO с валидацией, Entity без валидации форм.
- `@RequestMapping` вместо `@GetMapping`/`@PostMapping` — проект не REST-only, нужны редиректы.
- Шаблоны `.ftlh` (не `.ftl`) — защита от кэширования в IDE.
- Статические ресурсы в `static/`, обращение через `springMacroRequestContext.contextPath`.
