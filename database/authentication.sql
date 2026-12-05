USE mini_loan_origination;

CREATE TABLE IF NOT EXISTS BRANCH (

    branch_id BIGINT AUTO_INCREMENT PRIMARY KEY,

    branch_code VARCHAR(20) NOT NULL UNIQUE,

    branch_name VARCHAR(100) NOT NULL,

    address VARCHAR(255),

    city VARCHAR(100),

    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP

);

CREATE TABLE IF NOT EXISTS ROLE (

    role_id INT AUTO_INCREMENT PRIMARY KEY,

    role_name VARCHAR(30) NOT NULL UNIQUE,

    description VARCHAR(255)

);

INSERT IGNORE INTO ROLE (role_name, description)
VALUES
('ADMIN', 'System administrator'),
('EMPLOYEE', 'Bank employee'),
('CUSTOMER', 'Loan applicant and customer');

CREATE TABLE IF NOT EXISTS DESIGNATION (

    designation_id INT AUTO_INCREMENT PRIMARY KEY,

    designation_code VARCHAR(40) NOT NULL UNIQUE,

    designation_name VARCHAR(100) NOT NULL,

    description VARCHAR(255)

);

INSERT IGNORE INTO DESIGNATION
(designation_code, designation_name, description)
VALUES

('BRANCH_OFFICER',
 'Branch Officer',
 'Handles customer registration and loan applications'),

('REVIEWER',
 'Reviewer',
 'Reviews submitted loan applications'),

('CREDIT_MANAGER',
 'Credit Manager',
 'Handles credit approval'),

('OPERATIONS_OFFICER',
 'Operations Officer',
 'Handles loan disbursement');
 
 CREATE TABLE IF NOT EXISTS PERMISSION (

    permission_id INT AUTO_INCREMENT PRIMARY KEY,

    permission_code VARCHAR(60) NOT NULL UNIQUE,

    permission_name VARCHAR(100) NOT NULL,

    description VARCHAR(255)

);

INSERT IGNORE INTO PERMISSION
(permission_code, permission_name)
VALUES

('USER_MANAGE', 'Manage Users'),

('BRANCH_MANAGE', 'Manage Branches'),

('PRODUCT_RULE_MANAGE', 'Manage Product Rules'),

('SYSTEM_SETTINGS_MANAGE', 'Manage System Settings'),

('UTILITY_RUN', 'Run Background Utilities'),

('UTILITY_VIEW', 'View Utility Logs'),

('REPORT_VIEW', 'View Reports'),

('AUDIT_VIEW', 'View Audit History'),

('CUSTOMER_CREATE', 'Create Customers'),

('CUSTOMER_SEARCH', 'Search Customers'),

('CUSTOMER_PROFILE_VIEW', 'View Own Profile'),

('CUSTOMER_PROFILE_UPDATE', 'Update Own Profile'),

('EMI_CALCULATE', 'Calculate EMI'),

('LOAN_CREATE', 'Create Loan Applications'),

('LOAN_EDIT', 'Edit Draft Applications'),

('LOAN_SUBMIT', 'Submit Loan Applications'),

('REVIEW_VIEW', 'View Review Queue'),

('REVIEW_APPROVE', 'Approve Applications at Review'),

('REVIEW_REJECT', 'Reject Applications at Review'),

('CREDIT_APPROVE', 'Perform Credit Approval'),

('DISBURSE', 'Disburse Loans'),

('OWN_LOAN_APPLY', 'Apply for Own Loan'),

('OWN_APPLICATIONS_VIEW', 'View Own Applications'),

('OWN_PAYOUT_VIEW', 'View Own Payout Details');

CREATE TABLE IF NOT EXISTS ROLE_PERMISSION (

    role_id INT NOT NULL,

    permission_id INT NOT NULL,

    PRIMARY KEY (role_id, permission_id),

    FOREIGN KEY (role_id)
        REFERENCES ROLE(role_id),

    FOREIGN KEY (permission_id)
        REFERENCES PERMISSION(permission_id)

);

INSERT IGNORE INTO ROLE_PERMISSION
(role_id, permission_id)

SELECT
    r.role_id,
    p.permission_id

FROM ROLE r
CROSS JOIN PERMISSION p

WHERE r.role_name = 'ADMIN';

INSERT IGNORE INTO ROLE_PERMISSION
(role_id, permission_id)

SELECT
    r.role_id,
    p.permission_id

FROM ROLE r

JOIN PERMISSION p
ON p.permission_code IN (

    'CUSTOMER_PROFILE_VIEW',
    'CUSTOMER_PROFILE_UPDATE',
    'EMI_CALCULATE',
    'OWN_LOAN_APPLY',
    'OWN_APPLICATIONS_VIEW',
    'OWN_PAYOUT_VIEW'

)

WHERE r.role_name = 'CUSTOMER';

CREATE TABLE IF NOT EXISTS DESIGNATION_PERMISSION (

    designation_id INT NOT NULL,

    permission_id INT NOT NULL,

    PRIMARY KEY (designation_id, permission_id),

    FOREIGN KEY (designation_id)
        REFERENCES DESIGNATION(designation_id),

    FOREIGN KEY (permission_id)
        REFERENCES PERMISSION(permission_id)

);

INSERT IGNORE INTO DESIGNATION_PERMISSION

SELECT d.designation_id, p.permission_id

FROM DESIGNATION d

CROSS JOIN PERMISSION p

WHERE d.designation_code = 'BRANCH_OFFICER'

AND p.permission_code IN (

    'CUSTOMER_CREATE',
    'CUSTOMER_SEARCH',
    'LOAN_CREATE',
    'LOAN_EDIT',
    'LOAN_SUBMIT',
    'REPORT_VIEW'

);

INSERT IGNORE INTO DESIGNATION_PERMISSION

SELECT d.designation_id, p.permission_id

FROM DESIGNATION d

CROSS JOIN PERMISSION p

WHERE d.designation_code = 'REVIEWER'

AND p.permission_code IN (

    'REVIEW_VIEW',
    'REVIEW_APPROVE',
    'REVIEW_REJECT',
    'REPORT_VIEW'

);

INSERT IGNORE INTO DESIGNATION_PERMISSION

SELECT d.designation_id, p.permission_id

FROM DESIGNATION d

CROSS JOIN PERMISSION p

WHERE d.designation_code = 'CREDIT_MANAGER'

AND p.permission_code IN (

    'CREDIT_APPROVE',
    'REPORT_VIEW'

);

INSERT IGNORE INTO DESIGNATION_PERMISSION

SELECT d.designation_id, p.permission_id

FROM DESIGNATION d

CROSS JOIN PERMISSION p

WHERE d.designation_code = 'OPERATIONS_OFFICER'

AND p.permission_code IN (

    'DISBURSE',
    'OWN_PAYOUT_VIEW',
    'REPORT_VIEW'

);

CREATE TABLE IF NOT EXISTS APP_USER (

    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,

    username VARCHAR(50) NOT NULL UNIQUE,

    password_hash VARCHAR(60) NOT NULL,

    full_name VARCHAR(100) NOT NULL,

    role_id INT NOT NULL,

    designation_id INT,

    branch_id BIGINT,

    customer_id BIGINT UNIQUE,

    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    failed_login_attempts INT NOT NULL DEFAULT 0,

    locked_until DATETIME,

    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    last_login_at DATETIME,

    FOREIGN KEY (role_id)
        REFERENCES ROLE(role_id),

    FOREIGN KEY (designation_id)
        REFERENCES DESIGNATION(designation_id),

    FOREIGN KEY (branch_id)
        REFERENCES BRANCH(branch_id),

    FOREIGN KEY (customer_id)
        REFERENCES CUSTOMER(customer_id),

    CONSTRAINT chk_failed_attempts
        CHECK (failed_login_attempts >= 0),

    INDEX idx_user_role (role_id),

    INDEX idx_user_designation (designation_id)

);


USE mini_loan_origination;

ALTER TABLE CUSTOMER
ADD COLUMN branch_id BIGINT NULL AFTER customer_id;

ALTER TABLE CUSTOMER
ADD INDEX idx_customer_branch (branch_id);

ALTER TABLE CUSTOMER
ADD CONSTRAINT fk_customer_branch
FOREIGN KEY (branch_id)
REFERENCES BRANCH(branch_id);

INSERT INTO PERMISSION
(permission_code, permission_name, description)
VALUES
(
    'CUSTOMER_UPDATE',
    'Update Customer Profile',
    'Allows employees to update customer information'
),
(
    'KYC_UPDATE',
    'Update Customer KYC',
    'Allows authorized employees to update customer KYC details'
)
ON DUPLICATE KEY UPDATE
permission_name = VALUES(permission_name),
description = VALUES(description);


INSERT INTO ROLE_PERMISSION (role_id, permission_id)
SELECT 1, p.permission_id
FROM PERMISSION p
WHERE p.permission_code IN ('CUSTOMER_UPDATE', 'KYC_UPDATE')
AND NOT EXISTS (
    SELECT 1
    FROM ROLE_PERMISSION rp
    WHERE rp.role_id = 1
      AND rp.permission_id = p.permission_id
);


INSERT INTO DESIGNATION_PERMISSION (designation_id, permission_id)
SELECT 1, p.permission_id
FROM PERMISSION p
WHERE p.permission_code IN ('CUSTOMER_UPDATE', 'KYC_UPDATE')
AND NOT EXISTS (
    SELECT 1
    FROM DESIGNATION_PERMISSION dp
    WHERE dp.designation_id = 1
      AND dp.permission_id = p.permission_id
);



