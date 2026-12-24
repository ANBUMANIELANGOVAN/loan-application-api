# Loan Application REST API

A production-structured Spring Boot backend API for submitting, auto-evaluating, filtering, updating, and managing loan applications with MySQL indexing optimizations and isolated unit + web-slice test suites.

## Tech Stack
* **Language & Framework:** Java, Spring Boot, Spring Web MVC, Spring Data JPA (Hibernate)
* **Database:** MySQL (InnoDB)
* **Validation & Error Handling:** Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@Pattern`), centralized `@RestControllerAdvice` (`GlobalExceptionHandler`)
* **Testing:** JUnit 5, Mockito (`@ExtendWith(MockitoExtension.class)`), Spring `@WebMvcTest` + `MockMvc` + `@MockitoBean`
* **Build Tool:** Maven Wrapper (`./mvnw` / `.\mvnw.cmd`)

## API Endpoints

| Method | Endpoint | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/loans` | Create a loan application (auto-approves if `loanAmount <= 5 * monthlyIncome`, else `PENDING`) | `201`, `400` |
| `GET` | `/api/loans` | Fetch paginated loans (`?status=APPROVED&page=0&size=5&sort=loanAmount,desc`) | `200` |
| `GET` | `/api/loans/{id}` | Fetch a single loan by ID | `200`, `400`, `404` |
| `PATCH` | `/api/loans/{id}/status` | Update status (`PENDING`, `APPROVED`, or `REJECTED`) | `200`, `400`, `404` |
| `DELETE` | `/api/loans/{id}` | Delete a loan application by ID | `204`, `404` |

## MySQL Query & Index Tuning (`EXPLAIN` Verified)
* **Composite B-Tree Index:** Codified `@Index(name = "idx_loan_status_amount", columnList = "status, loan_amount")` on `Loan`.
* **Avoiding Function-Based Index Bypass:** Replaced `findByStatusIgnoreCase` (`WHERE UPPER(status) = UPPER(?)`, which forced `type = ALL`) with Java-side normalization (`status.trim().toUpperCase()`) and `findByStatus`, restoring `type = ref`.
* **Eliminating Filesort:** Queries filtering by `status` and sorting by `loan_amount DESC` execute as a `Backward index scan` on `idx_loan_status_amount` with zero `Using filesort`.

## Running Tests (No Local MySQL Required)
```powershell
.\mvnw.cmd test -Dtest=LoanServiceTest,LoanControllerTest