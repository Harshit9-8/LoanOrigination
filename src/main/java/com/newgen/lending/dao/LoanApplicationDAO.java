package com.newgen.lending.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Types;
import java.util.Optional;
import com.newgen.lending.config.DBConnection;
import com.newgen.lending.model.LoanApplication;

public class LoanApplicationDAO {

    // 1. Create Draft Application


public long createDraft(LoanApplication application)
        throws SQLException {

    String sql = """
        INSERT INTO LOAN_APPLICATION (
            application_number,
            customer_id,
            product,
            branch_code,
            branch_name,
            requested_amount,
            tenure_months,
            monthly_income,
            existing_monthly_obligations,
            annual_interest_rate,
            proposed_emi,
            foir_percentage,
            eligible,
            eligibility_reasons,
            status
        )
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'DRAFT')
        """;

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

        ps.setString(1, application.getApplicationNumber());
        ps.setLong(2, application.getCustomerId());
        ps.setString(3, application.getProduct());
        ps.setString(4, application.getBranchCode());
        ps.setString(5, application.getBranchName());
        ps.setBigDecimal(6, application.getRequestedAmount());
        ps.setInt(7, application.getTenureMonths());
        ps.setBigDecimal(8, application.getMonthlyIncome());

        ps.setBigDecimal(
                9, application.getExistingMonthlyObligations());

        ps.setBigDecimal(10, application.getAnnualInterestRate());
        ps.setBigDecimal(11, application.getProposedEmi());
        ps.setBigDecimal(12, application.getFoirPercentage());

        if (application.getEligible() == null) {
            ps.setNull(13, Types.BOOLEAN);
        } else {
            ps.setBoolean(13, application.getEligible());
        }

        ps.setString(14, application.getEligibilityReasons());

        int rowsInserted = ps.executeUpdate();

        if (rowsInserted == 0) {
            throw new SQLException(
                    "Creating loan application failed.");
        }

        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                return rs.getLong(1);
            }
        }
    }

    throw new SQLException(
            "Creating loan application failed. No ID returned.");
}
    // 2. Update Existing Draft Application
	public boolean updateDraft(
	        LoanApplication application,
	        long customerId)
	        throws SQLException {
	
	    String sql = """
	        UPDATE LOAN_APPLICATION
	        SET product = ?,
	            requested_amount = ?,
	            tenure_months = ?,
	            monthly_income = ?,
	            existing_monthly_obligations = ?,
	            annual_interest_rate = ?,
	            proposed_emi = ?,
	            foir_percentage = ?,
	            eligible = ?,
	            eligibility_reasons = ?
	        WHERE application_id = ?
	          AND customer_id = ?
	          AND status = 'DRAFT'
	        """;
	
	    try (Connection con = DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(sql)) {
	
	        ps.setString(1, application.getProduct());
	        ps.setBigDecimal(2, application.getRequestedAmount());
	        ps.setInt(3, application.getTenureMonths());
	        ps.setBigDecimal(4, application.getMonthlyIncome());
	
	        ps.setBigDecimal(
	                5, application.getExistingMonthlyObligations());
	
	        ps.setBigDecimal(6, application.getAnnualInterestRate());
	        ps.setBigDecimal(7, application.getProposedEmi());
	        ps.setBigDecimal(8, application.getFoirPercentage());
	
	        if (application.getEligible() == null) {
	            ps.setNull(9, Types.BOOLEAN);
	        } else {
	            ps.setBoolean(9, application.getEligible());
	        }
	
	        ps.setString(10, application.getEligibilityReasons());
	
	        ps.setLong(11, application.getApplicationId());
	        ps.setLong(12, customerId);
	
	        return ps.executeUpdate() > 0;
	    }
	}

 // Find a loan application belonging to a particular customer
    public Optional<LoanApplication> findById(long applicationId, long customerId)
            throws SQLException {

        String sql = """
            SELECT *
            FROM LOAN_APPLICATION
            WHERE application_id = ?
              AND customer_id = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, applicationId);
            ps.setLong(2, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapApplication(rs));
                }
            }
        }

        return Optional.empty();
    }
 // Get all loan applications belonging to a customer
    public List<LoanApplication> getByCustomerId(long customerId)
            throws SQLException {

        List<LoanApplication> applications = new ArrayList<>();

        String sql = """
            SELECT *
            FROM LOAN_APPLICATION
            WHERE customer_id = ?
            ORDER BY created_at DESC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    applications.add(mapApplication(rs));
                }
            }
        }

        return applications;
    }
 // Convert ResultSet into LoanApplication object
    private LoanApplication mapApplication(ResultSet rs) throws SQLException {

        LoanApplication application = new LoanApplication();

        application.setApplicationId(rs.getLong("application_id"));
        application.setApplicationNumber(rs.getString("application_number"));
        application.setCustomerId(rs.getLong("customer_id"));
        application.setProduct(rs.getString("product"));

        application.setBranchCode(rs.getString("branch_code"));
        application.setBranchName(rs.getString("branch_name"));

        application.setRequestedAmount(rs.getBigDecimal("requested_amount"));
        application.setApprovedAmount(rs.getBigDecimal("approved_amount"));

        application.setTenureMonths(rs.getInt("tenure_months"));

        application.setMonthlyIncome(rs.getBigDecimal("monthly_income"));
        application.setExistingMonthlyObligations(
                rs.getBigDecimal("existing_monthly_obligations"));

        application.setAnnualInterestRate(
                rs.getBigDecimal("annual_interest_rate"));

        application.setProposedEmi(rs.getBigDecimal("proposed_emi"));
        application.setFoirPercentage(rs.getBigDecimal("foir_percentage"));

        boolean eligible = rs.getBoolean("eligible");

        if (rs.wasNull()) {
            application.setEligible(null);
        } else {
            application.setEligible(eligible);
        }

        application.setEligibilityReasons(rs.getString("eligibility_reasons"));
        application.setStatus(rs.getString("status"));

        application.setCreatedAt(
                rs.getTimestamp("created_at").toLocalDateTime());

        Timestamp submittedAt = rs.getTimestamp("submitted_at");
        if (submittedAt != null) {
            application.setSubmittedAt(submittedAt.toLocalDateTime());
        }

        Timestamp decidedAt = rs.getTimestamp("decided_at");
        if (decidedAt != null) {
            application.setDecidedAt(decidedAt.toLocalDateTime());
        }

        application.setReviewerCode(rs.getString("reviewer_code"));
        application.setDecisionReason(rs.getString("decision_reason"));

        return application;
    }

	public boolean submitDraft(long applicationId, long customerId)
	        throws SQLException {
	
	    String sql = """
	        UPDATE LOAN_APPLICATION
	        SET status = 'UNDER_REVIEW',
	            submitted_at = CURRENT_TIMESTAMP
	        WHERE application_id = ?
	          AND customer_id = ?
	          AND status = 'DRAFT'
	          AND eligible = TRUE
	        """;
	
	    try (Connection con = DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(sql)) {
	
	        ps.setLong(1, applicationId);
	        ps.setLong(2, customerId);
	
	        return ps.executeUpdate() > 0;
	    }
	}
}
