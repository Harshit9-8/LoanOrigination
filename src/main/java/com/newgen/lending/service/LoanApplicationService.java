package com.newgen.lending.service;
import java.math.BigDecimal;
import java.util.List;
import java.math.MathContext;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.UUID;
import com.newgen.lending.config.LoanProductConfig;
import com.newgen.lending.dao.BranchDAO;
import com.newgen.lending.dao.LoanApplicationDAO;
import com.newgen.lending.model.Branch;
import com.newgen.lending.model.LoanApplication;
import com.newgen.lending.security.Session;
import java.time.LocalDate;
import java.time.Period;
import com.newgen.lending.dao.CustomerDAO;
import com.newgen.lending.model.Customer;

public class LoanApplicationService {

    private final LoanApplicationDAO loanApplicationDAO;
    private final BranchDAO branchDAO;
    private final CustomerDAO customerDAO;

    // Maximum permitted FOIR percentage
    private static final BigDecimal MAX_FOIR_PERCENTAGE =
            new BigDecimal("50.00");

    public LoanApplicationService() {
        this.loanApplicationDAO = new LoanApplicationDAO();
        this.branchDAO = new BranchDAO();
        this.customerDAO = new CustomerDAO();
    }

    // =====================================================
    // 1. CREATE A NEW DRAFT LOAN APPLICATION
    // =====================================================

    public long createDraft(
            Session session,
            String product,
            BigDecimal requestedAmount,
            int tenureMonths,
            BigDecimal monthlyIncome,
            BigDecimal existingMonthlyObligations)
            throws SQLException {

        // Check customer session
        if (session == null || !session.isCustomer()) {
            throw new SecurityException(
                    "Only customers can create loan applications.");
        }

        Long customerId = session.getUser().getCustomerId();

        if (customerId == null) {
            throw new SecurityException(
                    "Customer account is not linked properly.");
        }

        // Validate product and loan details
        validateLoanDetails(
                product,
                requestedAmount,
                tenureMonths,
                monthlyIncome,
                existingMonthlyObligations);

        product = product.toUpperCase();

        // Get product-specific interest rate
        BigDecimal interestRate = getInterestRate(product);

        // Fetch customer's assigned branch
        Branch branch = branchDAO.findByCustomerId(customerId)
                .orElseThrow(() -> new IllegalStateException(
                        "No active branch is assigned to this customer."));

        // Prepare application
        LoanApplication application = new LoanApplication();

        application.setApplicationNumber(generateApplicationNumber());
        application.setCustomerId(customerId);
        application.setProduct(product);

        application.setBranchCode(branch.getBranchCode());
        application.setBranchName(branch.getBranchName());

        application.setRequestedAmount(requestedAmount);
        application.setTenureMonths(tenureMonths);
        application.setMonthlyIncome(monthlyIncome);

        application.setExistingMonthlyObligations(
                existingMonthlyObligations);

        application.setAnnualInterestRate(interestRate);

        // Calculate EMI, FOIR and eligibility
        calculateAndSetEligibility(application);

        // Initial application status
        application.setStatus("DRAFT");

        // Save application
        return loanApplicationDAO.createDraft(application);
    }


    // =====================================================
    // 2. UPDATE AN EXISTING DRAFT APPLICATION
    // =====================================================

    public boolean updateDraft(
            Session session,
            long applicationId,
            String product,
            BigDecimal requestedAmount,
            int tenureMonths,
            BigDecimal monthlyIncome,
            BigDecimal existingMonthlyObligations)
            throws SQLException {

        // Verify customer session
        if (session == null || !session.isCustomer()) {
            throw new SecurityException(
                    "Only customers can edit loan applications.");
        }

        Long customerId = session.getUser().getCustomerId();

        if (customerId == null) {
            throw new SecurityException(
                    "Customer account is not linked properly.");
        }

        // Verify application belongs to customer
        LoanApplication application =
                loanApplicationDAO.findById(applicationId, customerId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Loan application not found."));

        // Only DRAFT applications can be edited
        if (!"DRAFT".equals(application.getStatus())) {
            throw new IllegalStateException(
                    "Only DRAFT applications can be edited.");
        }

        // Validate updated details
        validateLoanDetails(
                product,
                requestedAmount,
                tenureMonths,
                monthlyIncome,
                existingMonthlyObligations);

        product = product.toUpperCase();

        // Update application details
        application.setProduct(product);
        application.setRequestedAmount(requestedAmount);
        application.setTenureMonths(tenureMonths);
        application.setMonthlyIncome(monthlyIncome);

        application.setExistingMonthlyObligations(
                existingMonthlyObligations);

        application.setAnnualInterestRate(
                getInterestRate(product));

        // Recalculate EMI, FOIR and eligibility
        calculateAndSetEligibility(application);

        // Save updated application
        return loanApplicationDAO.updateDraft(
                application, customerId);
    }


    // =====================================================
    // 3. VALIDATE LOAN DETAILS
    // =====================================================

    private void validateLoanDetails(
            String product,
            BigDecimal requestedAmount,
            int tenureMonths,
            BigDecimal monthlyIncome,
            BigDecimal existingMonthlyObligations) {

        // Validate product
        if (!LoanProductConfig.isValidProduct(product)) {
            throw new IllegalArgumentException(
                    "Invalid loan product selected.");
        }

        // Validate loan amount
        if (requestedAmount == null ||
                requestedAmount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Loan amount must be greater than zero.");
        }

        // Validate monthly income
        if (monthlyIncome == null ||
                monthlyIncome.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Monthly income must be greater than zero.");
        }

        // Validate existing obligations
        if (existingMonthlyObligations == null ||
                existingMonthlyObligations.compareTo(
                        BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Existing obligations cannot be negative.");
        }

        // Validate tenure
        if (tenureMonths <= 0) {
            throw new IllegalArgumentException(
                    "Tenure must be greater than zero.");
        }

        product = product.toUpperCase();

        BigDecimal minAmount;
        BigDecimal maxAmount;
        BigDecimal minIncome;

        int minTenure;
        int maxTenure;

        // Personal loan rules
        if (product.equals("PERSONAL")) {

            minAmount = LoanProductConfig.PERSONAL_MIN_AMOUNT;
            maxAmount = LoanProductConfig.PERSONAL_MAX_AMOUNT;
            minIncome = LoanProductConfig.PERSONAL_MIN_INCOME;

            minTenure = LoanProductConfig.PERSONAL_MIN_TENURE;
            maxTenure = LoanProductConfig.PERSONAL_MAX_TENURE;

        }

        // Education loan rules
        else {

            minAmount = LoanProductConfig.EDUCATION_MIN_AMOUNT;
            maxAmount = LoanProductConfig.EDUCATION_MAX_AMOUNT;
            minIncome = LoanProductConfig.EDUCATION_MIN_INCOME;

            minTenure = LoanProductConfig.EDUCATION_MIN_TENURE;
            maxTenure = LoanProductConfig.EDUCATION_MAX_TENURE;
        }

        // Amount validation
        if (requestedAmount.compareTo(minAmount) < 0 ||
                requestedAmount.compareTo(maxAmount) > 0) {

            throw new IllegalArgumentException(
                    "Loan amount must be between " +
                    minAmount + " and " + maxAmount + ".");
        }

        // Income validation
        if (monthlyIncome.compareTo(minIncome) < 0) {

            throw new IllegalArgumentException(
                    "Minimum monthly income required is " +
                    minIncome + ".");
        }

        // Tenure validation
        if (tenureMonths < minTenure ||
                tenureMonths > maxTenure) {

            throw new IllegalArgumentException(
                    "Loan tenure must be between " +
                    minTenure + " and " + maxTenure + " months.");
        }
    }


    // =====================================================
    // 4. GET INTEREST RATE
    // =====================================================

    private BigDecimal getInterestRate(String product) {

        if (product.equals("PERSONAL")) {
            return LoanProductConfig.PERSONAL_INTEREST_RATE;
        }

        return LoanProductConfig.EDUCATION_INTEREST_RATE;
    }


    // =====================================================
    // 5. CALCULATE EMI
    // =====================================================

    private BigDecimal calculateEMI(
            BigDecimal principal,
            BigDecimal annualInterestRate,
            int tenureMonths) {

        // Monthly interest rate = Annual rate / 1200
        BigDecimal monthlyRate = annualInterestRate.divide(
                new BigDecimal("1200"),
                MathContext.DECIMAL128);

        // (1 + R)^N
        BigDecimal onePlusRate =
                BigDecimal.ONE.add(monthlyRate);

        BigDecimal power = onePlusRate.pow(
                tenureMonths,
                MathContext.DECIMAL128);

        // EMI numerator
        BigDecimal numerator = principal
                .multiply(monthlyRate)
                .multiply(power);

        // EMI denominator
        BigDecimal denominator =
                power.subtract(BigDecimal.ONE);

        // Final EMI rounded to 2 decimal places
        return numerator.divide(
                denominator,
                2,
                RoundingMode.HALF_UP);
    }


    // =====================================================
    // 6. CALCULATE FOIR
    // =====================================================

    private BigDecimal calculateFOIR(
            BigDecimal monthlyIncome,
            BigDecimal existingObligations,
            BigDecimal proposedEMI) {

        BigDecimal totalObligations =
                existingObligations.add(proposedEMI);

        return totalObligations
                .multiply(new BigDecimal("100"))
                .divide(
                        monthlyIncome,
                        2,
                        RoundingMode.HALF_UP);
    }


    // =====================================================
    // 7. CALCULATE EMI, FOIR AND ELIGIBILITY
    // =====================================================

    private void calculateAndSetEligibility(
            LoanApplication application) {

        // Calculate proposed EMI
        BigDecimal emi = calculateEMI(
                application.getRequestedAmount(),
                application.getAnnualInterestRate(),
                application.getTenureMonths());

        application.setProposedEmi(emi);

        // Calculate FOIR
        BigDecimal foir = calculateFOIR(
                application.getMonthlyIncome(),
                application.getExistingMonthlyObligations(),
                emi);

        application.setFoirPercentage(foir);

        // Determine eligibility
        boolean eligible =
                foir.compareTo(MAX_FOIR_PERCENTAGE) <= 0;

        application.setEligible(eligible);

        // Store eligibility reasons as JSON
        if (eligible) {

            application.setEligibilityReasons("[]");

        } else {

            application.setEligibilityReasons(
                    "[\"FOIR exceeds 50%\"]");
        }
    }
 // =====================================================
 // VALIDATE CUSTOMER AGE AT LOAN SUBMISSION
 // =====================================================

	private void validateCustomerAge(long customerId) throws SQLException {
	
	     // Fetch customer details
	     Customer customer =
	             customerDAO.findByCustomerId(customerId);
	
	     if (customer == null) {
	         throw new IllegalArgumentException(
	                 "Customer record not found.");
	     }
	
	     LocalDate dob = customer.getDateOfBirth();
	
	     // Check missing DOB
	     if (dob == null) {
	         throw new IllegalArgumentException(
	                 "Date of birth is required.");
	     }
	
	     LocalDate today = LocalDate.now();
	
	     // Reject future DOB
	     if (dob.isAfter(today)) {
	         throw new IllegalArgumentException(
	                 "Date of birth cannot be in the future.");
	     }
	
	     // Calculate completed age
	     int age = Period.between(dob, today).getYears();
	
	     // Validate age between 21 and 60
	     if (age < 21 || age > 60) {
	         throw new IllegalArgumentException(
	                 "You must be between 21 and 60 years old "
	                 + "to apply for a loan. Your current age is "
	                 + age + ".");
	     }
	}
	public boolean submitApplication(
	        Session session,
	        long applicationId)
	        throws SQLException {
	
	    // 1. Verify customer session
	    if (session == null || !session.isCustomer()) {
	        throw new SecurityException(
	                "Only customers can submit loan applications.");
	    }
	
	    Long customerId = session.getUser().getCustomerId();
	
	    if (customerId == null) {
	        throw new SecurityException(
	                "Customer account is not linked properly.");
	    }
	
	    // 2. Fetch customer's application
	    LoanApplication application =
	            loanApplicationDAO.findById(applicationId, customerId)
	                    .orElseThrow(() -> new IllegalArgumentException(
	                            "Loan application not found."));
	    // 2a. Validate customer's age at submission
	    	validateCustomerAge(customerId);
	
	    // 3. Check application status
	    if (!"DRAFT".equals(application.getStatus())) {
	        throw new IllegalStateException(
	                "Only DRAFT applications can be submitted.");
	    }
	
	    // 4. Check eligibility
	    if (!Boolean.TRUE.equals(application.getEligible())) {
	        throw new IllegalStateException(
	                "Application is not eligible. Please review your loan details.");
	    }
	
	    // 5. Submit application
	    boolean submitted = loanApplicationDAO.submitDraft(
	            applicationId, customerId);
	
	    if (!submitted) {
	        throw new IllegalStateException(
	                "Application submission failed. Please try again.");
	    }
	
	    return true;
	}



    // =====================================================
    // 8. GENERATE UNIQUE APPLICATION NUMBER
    // =====================================================

    private String generateApplicationNumber() {

        return "LN" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 20)
                .toUpperCase();
    }
    public List<LoanApplication> getMyApplications(Session session)
            throws SQLException {

        if (session == null || !session.isCustomer()) {
            throw new SecurityException(
                    "Only customers can view their loan applications."
            );
        }

        Long customerId = session.getUser().getCustomerId();

        if (customerId == null) {
            throw new SecurityException(
                    "Customer account is not linked properly."
            );
        }

        return loanApplicationDAO.getByCustomerId(customerId);
    }


    public LoanApplication getMyApplication(
            Session session,
            long applicationId) throws SQLException {

        if (session == null || !session.isCustomer()) {
            throw new SecurityException(
                    "Only customers can access their loan applications."
            );
        }

        Long customerId = session.getUser().getCustomerId();

        if (customerId == null) {
            throw new SecurityException(
                    "Customer account is not linked properly."
            );
        }

        return loanApplicationDAO.findById(applicationId, customerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Loan application not found."
                ));
    }
}