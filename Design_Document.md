# Design Document — Mini Loan Origination Application

## 1. Architecture Overview
The application follows a strict **5-layer Core Java SE architecture** without any web or Enterprise/Advanced Java frameworks:

1. **Console Presentation Layer (`com.newgen.lending.console`)**: Menu-driven CLI (`ConsoleApp`, `ConsoleHelper`) with input validation, role-based menu enforcement, and tabular output.
2. **Service Layer (`com.newgen.lending.service`)**: Encapsulates all business rules, EMI/FOIR math, state machine guards, authentication, and JDBC transaction boundaries (`commit`/`rollback`).
3. **DAO / Repository Layer (`com.newgen.lending.dao`)**: Pure JDBC `PreparedStatement` queries with zero SQL string concatenation, supporting both standalone reads and transaction-participating `Connection` overloads.
4. **Domain Model Layer (`com.newgen.lending.model`)**: Encapsulated POJOs and strongly typed enums (`ApplicationStatus`, `ProductType`, `Role`).
5. **Config & Utility Layer (`com.newgen.lending.config`, `com.newgen.lending.util`)**: Configurable properties (`application.properties`), Indian currency formatting (`##,##,###,###.##`), business-date timestamping, SHA-256 salted password hashing, Application Form generation, CSV export, and `ScheduledExecutorService` background workers.

---

## 2. Authentication & Role-Based Access Control (RBAC)
- Users authenticate against the `users` table using **SHA-256 + 16-byte random salt** (`PasswordUtil`).
- Every auditable action (`CREATE_DRAFT`, `EDIT_DRAFT`, `SUBMIT`, `REVIEW_APPROVE`, `REVIEW_REJECT`, `CREDIT_APPROVE`, `CREDIT_REJECT`, `DISBURSE`) automatically stamps the logged-in user's `user_code` in `application_history` and the respective reviewer/approver/disburser columns.

---

## 3. State Machine & Transition Control
Enforced centrally in `ApplicationStatus.canTransitionTo(ApplicationStatus)`:

| Current Stage | Allowed Transitions | Terminal? |
|---|---|---|
| `DRAFT` | `UNDER_REVIEW`, `REJECTED` | No |
| `UNDER_REVIEW` | `CREDIT_APPROVAL`, `REJECTED` | No |
| `CREDIT_APPROVAL` | `APPROVED`, `REJECTED` | No |
| `APPROVED` | `DISBURSED` | No |
| `DISBURSED` | `CORE_BANKING_PUSH` | No |
| `CORE_BANKING_PUSH` | `EXIT` | No |
| `REJECTED` | *(None)* | **Yes** |
| `EXIT` | *(None)* | **Yes** |

Any other transition throws `InvalidStateTransitionException` and rolls back.

---

## 4. Financial Formulas & Precision
- All monetary values use `java.math.BigDecimal` with `MathContext.DECIMAL128` for intermediate precision and `RoundingMode.HALF_UP` to 2 decimal places.
- **EMI Formula**: `EMI = P * r * (1 + r)^n / ((1 + r)^n - 1)`, where `r = annualRate / 12 / 100`.
- **FOIR Formula**: `FOIR = (existingMonthlyObligations + roundedEMI) / monthlyNetIncome * 100`. Eligible iff `FOIR <= 50.00%` and all other product/age rules pass.
- **Indian Numbering Format**: `CurrencyFormatter` formats all INR amounts as `##,##,###,###.##` (e.g., `1,00,000.00`).

---

## 5. Transactional Integrity
- `createDraft`, `editDraft`, `submitApplication`, `reviewApplication`, `performCreditApproval`, `disburseApplication`, and `CoreDataPushUtilityService.executeRun` execute inside explicit JDBC transactions (`conn.setAutoCommit(false)`).
- Any validation error, constraint violation, or runtime exception triggers `conn.rollback()`, leaving zero partial updates across `loan_application`, `disbursement`, `application_history`, or `NG_CORE_BANKING`.

---

## 6. Background Utilities & Idempotency
1. **Overdue Review Utility (`OverdueReviewUtilityService`)**:
   - Scheduled daily at `utility.overdue.daily.time` via `ScheduledExecutorService`, and invocable on-demand ("Run Overdue Review Utility NOW").
   - Flags `UNDER_REVIEW` applications with `daysWaiting > 2` using `INSERT IGNORE` against `UNIQUE(application_id, alert_type)` in `system_alerts` — guaranteeing zero duplicate alerts on repeated runs.
   - Exports all pending reviews to `output/reports/pending_reviews_YYYYMMDD.csv` with `OverdueFlag` (`Yes`/`No`).
2. **CoreDataPush Utility (`CoreDataPushUtilityService`)**:
   - Continuously runs every `utility.coredatapush.interval.seconds` seconds via `ScheduledExecutorService`, and invocable on-demand.
   - Picks up `CORE_BANKING_PUSH` (and any unpushed `DISBURSED`) applications, inserts into `NG_CORE_BANKING` (guarded by `UNIQUE(application_id)`), and transitions status to `EXIT` atomically.
