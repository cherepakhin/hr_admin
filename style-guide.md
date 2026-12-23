# Style Guide — Java / Spring Boot / FreeMarker

## Java Code Style

### Formatting
- **Indentation**: 4 spaces (no tabs).
- **Line length**: no hard limit, but prefer ≤120 chars.
- **File encoding**: UTF-8.
- **Line endings**: LF (Unix).

### Imports
- No wildcard imports except `org.junit.jupiter.api.Assertions.*` and `static org.mockito.Mockito.*`.
- Order: `java.*` → `jakarta.*` → `org.*` → `com.*` → third-party → `ru.*`.
- No unused imports.

### Class structure (order)
1. Package declaration
2. Imports
3. Class/interface annotation(s)
4. Static fields (constants)
5. Instance fields
6. Constructors
7. Public methods (grouped by responsibility)
8. Protected/package-private methods
9. Private methods
10. `equals()`, `hashCode()`, `toString()`
11. Inner classes / enums

### Annotations
- `@Override` — always on overridden methods.
- `@Autowired` — **never** (prefer constructor injection).
- Constructor injection: single constructor is fine without `@Autowired`.
- Field-level annotations (`@Entity`, `@Id`, `@Size`, `@Email`) on fields, not getters.

### Naming
| Element            | Convention              | Example                    |
|--------------------|-------------------------|----------------------------|
| Class              | PascalCase              | `EmployeeController`       |
| Interface          | PascalCase              | `EmployeeService`          |
| Method             | camelCase, verb-first   | `createEmployee`, `findById` |
| Field              | camelCase               | `employeeRepository`       |
| Constant           | UPPER_SNAKE_CASE        | `DEFAULT_PAGE_SIZE`        |
| Local variable     | camelCase               | `employeePage`             |
| Package            | lowercase dot-separated | `ru.perm.v.hradmin.controller` |
| Boolean fields     | no `is` prefix          | `active`, not `isActive`   |

### Comments
- **No comments by default.** Only add when the *why* cannot be conveyed through naming or code structure.
- Hidden constraints, non-obvious invariants, or workarounds — these justify comments.
- Never narrate what the code does in comments.
- Javadoc: only for public API surfaces (service interfaces, public methods).

### Null safety
- Use `Objects.requireNonNull()` in static mapper methods.
- Use `Optional` for return types that may be absent.
- Never return `null` from service methods — use `Optional` or throw.

### Exceptions
- Throw specific domain exceptions: `NotFoundException`, `AlreadyExistsException`.
- Catch specific exceptions, not generic `Exception`.
- Log the cause, don't swallow silently.

### Collections
- Prefer `List.of()`, `Map.of()`, `Set.of()` for small immutable collections.
- Use `Collectors.toList()`, `Collectors.toMap()` for streams.
- Return unmodifiable collections from public APIs when appropriate.

### Lombok
- Not used in this project. If adopted: `@Data`, `@Builder`, `@RequiredArgsConstructor`.

## Spring Boot Style

### Controller
- Use `@Controller` for page rendering, `@RestController` for JSON APIs.
- Use `@RequestMapping` (not `@GetMapping`/`@PostMapping`) — need redirects.
- Return view name `String`, not `ModelAndView`.
- Inject dependencies via constructor.
- Keep controllers thin — delegate to service.

### Service
- `@Service` + `@Transactional` on implementation class.
- Interface + implementation pattern (`XxxService` / `XxxServiceImpl`).
- Business logic only — no HTTP concerns.

### Repository
- Extend `JpaRepository<Entity, Long>`.
- Method names: `findByXxx`, `countByXxx`, `existsByXxx`.
- Complex queries: `@Query` with named `@Param`.
- No business logic in repositories.

### DTOs
- Separate DTO from Entity.
- Validation annotations on DTOs (`@NotBlank`, `@Size`, `@Email`, `@NotNull`).
- No JPA annotations on DTOs.
- Mapper class with static methods: `toEntity(dto)` and `updateFromDTO(dto, entity)`.

### Configuration
- `@Configuration` + `@Bean` for custom beans.
- `application.yaml` for environment-specific config.
- Profile-based config: `application-dev.yaml`, `application-prod.yaml`.
- Sensitive values: `${ENV_VAR}` placeholders.

### Interceptors
- `HandlerInterceptor` for cross-cutting concerns (no-cache, auth, logging).
- Exclude static resources: `/css/**`, `/js/**`, `/images/**`.

## FreeMarker Template Style

### File naming
- Lowercase with underscores: `create_employee.ftlh`, `edit_position.ftlh`.
- Extension: `.ftlh` (history: `.ftl`).

### Fragments
- Place in `templates/fragments/` directory.
- Include: `<#include "fragments/sidebar.ftl">`.
- Import with alias: `<#import "fragments/employee_card.ftl" as card />` → `<@card.employeeCard />`.

### Loops
```freemarker
<#list employees as employee>
    <tr>
        <td>${employee.firstName}</td>
    </tr>
</#list>
```

### Conditionals
```freemarker
<#if employees?has_content>
    <#list employees as e>...</#list>
<#else>
    <p>Нет данных</p>
</#if>
```

### Context path for static resources
```html
<link href="${springMacroRequestContext.contextPath}/css/style.css" rel="stylesheet">
<script src="${springMacroRequestContext.contextPath}/js/app.js"></script>
<a href="${springMacroRequestContext.contextPath}/employees/new">Add</a>
```

### HTML
- Use HTML5 doctype: `<!DOCTYPE html>`.
- Semantic elements: `<header>`, `<main>`, `<footer>`, `<nav>`.
- Tailwind CSS classes for styling.
- Mobile-first responsive design with Tailwind breakpoints (`sm:`, `md:`, `lg:`).
- Avoid inline styles; use Tailwind utility classes.
- Avoid `whitespace-nowrap` on elements that may overflow.

## Test Code Style

### Structure
```java
@Test
void shouldDoSomething_whenCondition_thenExpectation() {
    // Given
    when(mock.method()).thenReturn(value);

    // When
    Result result = service.method(input);

    // Then
    assertEquals(expected, result);
    verify(mock, times(1)).method(input);
}
```

### Assertions
- JUnit 5 `Assertions`: `assertEquals`, `assertThrows`, `assertThat` (AssertJ).
- Exception testing: `assertThrows(ExactType.class, () -> ...)`.
- Never use `throws Exception` in test method signature for expected exceptions.
- **Always leave a blank line before assertions** — separates setup from verification:

```java
@Test
void shouldReturnEmployee_whenExists() {
    when(repo.findById(1L)).thenReturn(Optional.of(emp));

    Employee result = service.getEmployeeById(1L);

    assertEquals("John", result.getFirstName());
}
```

### Mocking
- `@Mock` + `@ExtendWith(MockitoExtension.class)` for unit tests.
- `@MockBean` + `@WebMvcTest` for controller tests.
- `@MockBean` + `@DataJpaTest` for repository tests.
- `ArgumentCaptor` for verifying method arguments.

### Test naming
- `should<expectedBehavior>_when<condition>_then<result>`
- Examples: `shouldListEmployeesWithPagination`, `shouldRejectCreateWithoutPosition`

### Test organization
- One test class per production class.
- Split into `UnitTest`, `MvcTest`, `ValidationTest` as needed.
- Repository tests in `repository/` package with `DataJpaTest`.

## Checkstyle

- Plugin: `maven-checkstyle-plugin` 3.6.0.
- Configuration: `config/checkstyle/checkstyle.xml`.
- Phase: `validate` (runs before compile).
- Fails on error: `<failsOnError>true</failsOnError>`.
- No tabs — `FileTabCharacter` check enabled.
- Run: `./mvnw checkstyle:check`.

## Git

- Commit convention: `type: description`
  - `feat:` — new feature
  - `fix:` — bug fix
  - `refactor:` — code restructuring
  - `chore:` — maintenance
  - `test:` — test changes
- Never use bare "update" as commit message.
- Scope in message is optional: `feat(controller): add filter`

## Logging

```java
private static final Logger log = LoggerFactory.getLogger(ClassName.class);

log.info("methodName param={}", param);
log.warn("Expected issue: {}", message);
log.error("Unexpected error", exception);
```

- Use parameterized logging (`log.info("msg {}", val)`) — not string concatenation.
- Log request flow at entry/exit points.
- Never log passwords, tokens, or full PII.

## Dependencies

- Use Spring Boot parent POM: `spring-boot-starter-parent` 3.3.0+.
- Explicit versions for test dependencies (Mockito, AssertJ, Hamcrest).
- No manual JARs in `lib/` — all dependencies through Maven.
- Check for version conflicts: `./mvnw dependency:tree`.
