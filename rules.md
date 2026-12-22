# Rules — Spring Boot Web Application

## Architecture

### Layered architecture (strict)
- **controller** — HTTP routes, model binding, redirects. No direct repository access.
- **service** — business logic, transactions. Only layer that touches repositories.
- **repository** — Spring Data JPA interfaces, JPQL queries.
- **model** — JPA entities (`@Entity`, `@Table`).
- **dto** — Data Transfer Objects for forms and REST responses.
- **mapper** — static conversion methods between DTO and Entity.
- **config** — MVC, validation, interceptors, exception handling.
- **exception** — domain-specific exceptions (`NotFoundException`, `AlreadyExistsException`).
- **initializer** — `CommandLineRunner` for seed data.

### Controller responsibilities
- Accept `@ModelAttribute`, `@RequestParam`, `@PathVariable`.
- Delegate to service layer.
- Return view name (`String`) for page rendering or `redirect:` for post-redirect-get.
- Use `@RequestMapping` (not `@GetMapping`/`@PostMapping`) — the app renders pages, not just REST.

### Service responsibilities
- Business rules, validation beyond annotations.
- `@Transactional` on the class or methods.
- Throw domain exceptions, not generic `Exception`.

### Repository responsibilities
- Extend `JpaRepository<Entity, Long>`.
- Derived queries or `@Query` with `@Param`.
- No business logic.

## Naming conventions

| Element          | Convention                          | Example                        |
|------------------|-------------------------------------|--------------------------------|
| Package          | `ru.perm.v.<appname>.<layer>`       | `ru.perm.v.hradmin.controller` |
| Controller       | `XxxController`                     | `EmployeeController`           |
| REST Controller  | `XxxRestController`                 | `PositionRestController`       |
| Service interface| `XxxService`                        | `EmployeeService`              |
| Service impl     | `XxxServiceImpl`                    | `EmployeeServiceImpl`          |
| Repository       | `XxxRepository`                     | `EmployeeRepository`           |
| Entity           | Singular noun                       | `Employee`, `Position`         |
| DTO              | `XxxDTO`                            | `EmployeeDTO`                  |
| Mapper           | `XxxMapper`                         | `EmployeeMapper`               |
| Exception        | `XxxNotFoundException`, `XxxAlreadyExistsException` | `EmployeeNotFoundException` |
| View names       | lowercase snake_case                | `create_employee`, `edit_employee` |
| Method names     | verb + object                       | `createEmployee`, `getById`, `deleteEmployee` |
| Constants          | UPPER_SNAKE_CASE                    | `ERROR_DUPLICATE_POSITION`     |

## Validation

- Use Jakarta Bean Validation annotations on DTOs: `@NotBlank`, `@Size`, `@Email`, `@NotNull`.
- Use Jakarta Bean Validation annotations on Entities for DB-level constraints: `@Size`, `@Column(nullable = false, unique = true)`.
- Manual validation in controllers via `Validator` bean for form re-rendering.
- `@Validated` on controller class enables `@Pattern` on `@RequestParam`.
- Error messages in Russian (target language).

## Exception handling

- Domain exceptions in `exception/` package.
- `@RestControllerAdvice` with `@ExceptionHandler` for each domain exception.
- Return `ResponseEntity<ErrorResponse>` with appropriate HTTP status.
- Log warnings for expected errors (`log.warn`), errors for unexpected (`log.error`).
- Catch domain exceptions in controllers for redirect-to-error (page rendering flow).

## Testing

### Unit tests (no Spring context)
- `@ExtendWith(MockitoExtension.class)` for service and controller tests.
- `@Mock` for dependencies, `@InjectMocks` for the class under test.
- Use `assertThrows(ExactType.class, () -> ...)` for exception testing. Never use `throws Exception` in method signature for expected exceptions.
- `throws Exception` in method signature is acceptable.

### Integration tests (WebMvcTest)
- `@WebMvcTest(XxxController.class)` + `@MockBean` for service layer.
- Use `MockMvc` for HTTP-level testing.
- Verify: `status()`, `view().name()`, `model().attribute()`, `redirectedUrl()`.
- BDD style: Given / When & Then comments.

### JPA tests
- `@DataJpaTest` for repository tests.
- H2 in-memory database.

### Coverage
- JaCoCo plugin, minimum 60% complexity coverage.
- Phase: `verify`.

## Security

- Never read or write `.env`, `credentials.json`, `secrets.yaml`.
- Never log or expose secrets, tokens, or credentials.
- Use environment variables for sensitive config (`${DB_PASSWORD}`).
- When modifying authorization, document potential risks.
- No-cache interceptor for dynamic pages (exclude static assets).

## Build and CI

- Maven: `mvn verify` for full check (compile + test + checkstyle + jacoco).
- Checkstyle: enabled in `validate` phase, fails on error.
- New dependencies: only via `pom.xml`, never manual JARs in `lib/`.
- Commit convention: `feat:`, `fix:`, `refactor:`, `chore:` — never bare "update".

## Templates (FreeMarker)

- Extension: `.ftlh` (`.ftl` with history).
- Static resources: `${springMacroRequestContext.contextPath}/css/style.css`.
- Template includes: `<#include "fragments/sidebar.ftl">`.
- Template imports: `<#import "fragments/employee_card.ftl" as card />` + `<@card.employeeCard />`.
- Loops: `<#list items as item>`.
- Conditionals: `<#if condition> ... <#else> ... </#if>`.
- Use HTML5 + Tailwind CSS for styling. Minimize JavaScript.

## Database

- Dev: H2 in-memory (`create-drop`).
- Prod: PostgreSQL (`update` DDL strategy).
- SQL logging: `show-sql: true`, `format_sql: true`.
- Entity IDs: `GenerationType.IDENTITY`.
- Relationships: `@ManyToOne(fetch = FetchType.EAGER)` for small lookups.
- `equals()`/`hashCode()` on all entities by all fields (not just ID).

## Logging

- `private static final Logger log = LoggerFactory.getLogger(ClassName.class);`
- `log.info` for flow tracing.
- `log.warn` for expected business errors.
- `log.error` with exception for unexpected errors.
- Never log sensitive data (passwords, full PII).

## Pagination and sorting

- PageRequest: `PageRequest.of(page, size, sort)`.
- Sort field validation via `@Pattern(regexp = "^(id|name)$")` on `@RequestParam`.
- Default sort field: `id`. Default direction: `asc`.
- Pass pagination metadata to view: `currentPage`, `totalPages`, `totalElements`.

## REST endpoints

- Separate `@RestController` from page-rendering `@Controller`.
- `@CrossOrigin(origins = "*")` for CORS if needed.
- Return `Map<String, Type>` for simple JSON responses.
- `ErrorResponse` DTO: `status`, `message`, `timestamp`.
