# Entity-Relationship (ER) Diagram

## Mermaid ER Diagram
```mermaid
erDiagram
    USERS {
        BIGINT user_id PK
        VARCHAR username UK
        VARCHAR password_hash
        VARCHAR salt
        VARCHAR full_name
        ENUM role
        VARCHAR user_code UK
        BOOLEAN active
        DATETIME created_at
    }

    CUSTOMER {
        BIGINT customer_id PK
        VARCHAR name
        DATE date_of_birth
        CHAR mobile UK
        VARCHAR address
        VARCHAR kyc_type
        VARCHAR kyc_number
        DATETIME created_at
    }

    LOAN_APPLICATION {
        BIGINT application_id PK
        VARCHAR application_number UK
        BIGINT customer_id FK
        ENUM product
        VARCHAR branch_code
        VARCHAR branch_name
        DECIMAL requested_amount
        INT tenure_months
        DECIMAL monthly_income
        DECIMAL existing_monthly_obligations
        BOOLEAN has_co_borrower
        DECIMAL annual_interest_rate
        DECIMAL proposed_emi
        DECIMAL foir_percentage
        BOOLEAN eligible
        TEXT eligibility_reasons
        ENUM status
        DATETIME created_at
        DATETIME submitted_at
        DATETIME decided_at
        VARCHAR reviewer_code
        VARCHAR decision_reason
        DATETIME approved_at
        VARCHAR approver_code
        VARCHAR application_form_path
    }

    DISBURSEMENT {
        BIGINT disbursement_id PK
        BIGINT application_id FK, UK
        VARCHAR reference_number UK
        DECIMAL amount
        DATETIME disbursed_at
        VARCHAR disbursed_by
    }

    APPLICATION_HISTORY {
        BIGINT history_id PK
        BIGINT application_id FK
        VARCHAR action
        VARCHAR old_status
        VARCHAR new_status
        VARCHAR performed_by
        DATETIME performed_at
        VARCHAR remarks
    }

    SYSTEM_ALERTS {
        BIGINT alert_id PK
        BIGINT application_id FK
        VARCHAR alert_type
        DATETIME created_at
        VARCHAR alert_message
    }

    UTILITY_RUN {
        BIGINT run_id PK
        VARCHAR utility_name
        DATETIME started_at
        DATETIME completed_at
        VARCHAR result
        INT applications_processed
        INT alerts_created
        TEXT error_message
    }

    NG_CORE_BANKING {
        BIGINT core_id PK
        BIGINT customer_id FK
        BIGINT application_id FK, UK
        VARCHAR customer_name
        VARCHAR address
        DATE dob
        VARCHAR kyc_details
        DECIMAL approved_amount
        DECIMAL disbursed_amount
        DATETIME disbursed_date
        DATETIME pushed_at
    }

    CUSTOMER ||--o{ LOAN_APPLICATION : "applies for"
    LOAN_APPLICATION ||--o| DISBURSEMENT : "disbursed once"
    LOAN_APPLICATION ||--o{ APPLICATION_HISTORY : "tracks audit trail"
    LOAN_APPLICATION ||--o{ SYSTEM_ALERTS : "raises unique alerts"
    CUSTOMER ||--o{ NG_CORE_BANKING : "core customer ref"
    LOAN_APPLICATION ||--o| NG_CORE_BANKING : "pushed once to core"
```

## Key Database Constraints
- `customer.mobile`: `UNIQUE` + `CHECK (mobile REGEXP '^[0-9]{10}$')`
- `loan_application.application_number`: `UNIQUE`
- `disbursement.application_id`: `UNIQUE` (enforces max one disbursement per application)
- `disbursement.reference_number`: `UNIQUE` (enforces globally unique disbursement reference)
- `system_alerts(application_id, alert_type)`: Composite `UNIQUE` (enforces idempotent `REVIEW_OVERDUE` alert creation)
- `NG_CORE_BANKING.application_id`: `UNIQUE` (guarantees zero duplicate Core Banking pushes)
