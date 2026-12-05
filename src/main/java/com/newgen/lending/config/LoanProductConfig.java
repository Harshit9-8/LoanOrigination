package com.newgen.lending.config;

import java.math.BigDecimal;

public final class LoanProductConfig {

    private LoanProductConfig() {
        // Prevent object creation
    }

    // PERSONAL LOAN RULES

    public static final BigDecimal PERSONAL_MIN_AMOUNT =
            new BigDecimal("50000");

    public static final BigDecimal PERSONAL_MAX_AMOUNT =
            new BigDecimal("500000");

    public static final int PERSONAL_MIN_TENURE = 12;

    public static final int PERSONAL_MAX_TENURE = 60;

    public static final BigDecimal PERSONAL_MIN_INCOME =
            new BigDecimal("20000");

    public static final BigDecimal PERSONAL_INTEREST_RATE =
            new BigDecimal("12.00");


    // EDUCATION LOAN RULES

    public static final BigDecimal EDUCATION_MIN_AMOUNT =
            new BigDecimal("100000");

    public static final BigDecimal EDUCATION_MAX_AMOUNT =
            new BigDecimal("1000000");

    public static final int EDUCATION_MIN_TENURE = 12;

    public static final int EDUCATION_MAX_TENURE = 84;

    public static final BigDecimal EDUCATION_MIN_INCOME =
            new BigDecimal("15000");

    public static final BigDecimal EDUCATION_INTEREST_RATE =
            new BigDecimal("10.00");


    // PRODUCT VALIDATION

    public static boolean isValidProduct(String product) {

        return "PERSONAL".equalsIgnoreCase(product)
                || "EDUCATION".equalsIgnoreCase(product);
    }
}
