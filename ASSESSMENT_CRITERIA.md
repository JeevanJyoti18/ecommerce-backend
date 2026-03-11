# Assessment Criteria – How This Project Meets Each Criterion

This document maps the instructor's marking criteria to the implementation in this project.

---

## 1. Functionality and Requirements (20%)

| Requirement | Implementation |
|-------------|----------------|
| User registration & login | `AuthController` – POST `/api/users/register`, POST `/api/users/login` |
| Profile update & password change | `UserController` – PUT `/api/users/me`, PUT `/api/users/me/password` |
| Role-based access (ADMIN, CUSTOMER) | Spring Security + JWT + `@PreAuthorize("hasRole('ADMIN')")` |
| Admin user management | `UserController` – GET/POST/PUT/DELETE `/api/users` (admin only) |
| Product CRUD (admin) | `ProductController` – POST/GET/PUT/DELETE `/api/products` |
| Product listing (pagination, filters) | GET `/api/products` – pageNo, pageSize, sortBy, sortDir, category, minPrice, maxPrice |
| Cart (add/remove/update) | `CartController` – GET/POST/PUT/DELETE `/api/cart` |
| Order checkout | `OrderController` – POST `/api/orders/checkout` with payment simulation |
| Order history | GET `/api/orders` |
| Order status update (admin) | PUT `/api/orders/{id}/status` |
| Payment simulation | `simulateFailure` and `paymentMode` query params |
| Inventory (auto stock decrement) | In `OrderService.checkout()` on successful payment |
| Email notifications | `EmailService.sendOrderConfirmation()` – configurable SMTP or log fallback |

**Frontend**: React storefront + Admin dashboard; full flow from browse → cart → checkout → orders.

---

## 2. Code Quality and Organization (20%)

| Aspect | Implementation |
|--------|----------------|
| Layered architecture | Controllers → Services → Repositories |
| Separation of concerns | DTOs for API contracts; Entities for persistence |
| ModelMapper | DTO ↔ Entity mapping in services |
| Consistent naming | REST conventions; `*Service`, `*Repository`, `*Controller` |
| Package structure | `controller`, `service`, `repository`, `dto`, `entity`, `exception`, `config` |
| No business logic in controllers | Controllers delegate to services |
| Dependency injection | Constructor injection via `@RequiredArgsConstructor` |

---

## 3. Security (15%)

| Aspect | Implementation |
|--------|----------------|
| JWT authentication | `JwtAuthenticationFilter`, `JwtUtils`; token in `Authorization: Bearer` |
| Password hashing | BCrypt via `PasswordEncoder` |
| Role-based access | `@PreAuthorize("hasRole('ADMIN')")` on admin endpoints |
| Public vs protected routes | Register/Login, Swagger, GET products = public; rest = authenticated |
| CORS configuration | `SecurityConfig` – allowed origins, methods, credentials |
| No hardcoded secrets in code | `application.properties` uses `${JWT_SECRET:...}` and `${DB_PASSWORD:...}` for env override |
| Input validation | `@Valid` on request bodies; `@NotBlank`, `@Email`, `@Size`, etc. |

---

## 4. Performance and Optimization (15%)

| Aspect | Implementation |
|--------|----------------|
| Pagination | `PageResponseDTO`; `pageNo`, `pageSize` for products |
| Sorting | `sortBy`, `sortDir` on product listing |
| Database indexes | `Product`: indexes on `category`, `price` for filter performance |
| Lazy loading | JPA `FetchType.LAZY` on associations |
| Efficient queries | Repository methods (`findByCategoryContainingIgnoreCase`, `findByPriceBetween`) |

---

## 5. Testing and Coverage (10%)

| Aspect | Implementation |
|--------|----------------|
| Unit tests | `AuthServiceTest`, `UserServiceTest`, `ProductServiceTest`, `CartServiceTest`, `OrderServiceTest` |
| Mocking | Mockito for repositories and collaborators |
| JUnit 5 | `@ExtendWith(MockitoExtension.class)` |
| Test scenarios | Success paths, not-found, validation, stock checks |

Run: `mvn test` (or `mvn clean install -DskipTests` to skip if needed)

---

## 6. Error Handling and Logging (10%)

| Aspect | Implementation |
|--------|----------------|
| Global exception handler | `GlobalExceptionHandler` – `@ControllerAdvice` |
| Consistent error format | `timestamp`, `status`, `error`, `message` in JSON |
| Handled exceptions | `ResourceNotFoundException`, `BadRequestException`, `MethodArgumentNotValidException`, `Exception` |
| Logging in handler | `log.warn` for 4xx, `log.error` for 5xx (with stack trace) |
| Service-level logging | `AuthService`, `OrderService`, `EmailService` – `@Slf4j` + `log.info` / `log.error` |

---

## 7. Deployment and Documentation (10%)

| Aspect | Implementation |
|--------|----------------|
| README | Project overview, how to run, API docs, DB schema, email config |
| Postman collection | `ECommerce_Postman_Collection.json` – all endpoints |
| SQL script | `scripts/init-schema.sql` for manual schema setup |
| Docker Compose | `docker-compose.yml` for MySQL |
| Swagger UI | `http://localhost:8080/swagger-ui/index.html` |
| Environment variables | DB_HOST, DB_PORT, JWT_SECRET, MAIL_* documented |

---

## Quick Checklist for Instructor

- [x] All core requirements implemented (users, products, cart, orders, payment sim, inventory, email)
- [x] Layered architecture with DTOs
- [x] JWT + Spring Security + role-based access
- [x] Pagination, sorting, indexes
- [x] Unit tests for main services
- [x] Global exception handler with logging
- [x] README, Postman, SQL script, Docker Compose
