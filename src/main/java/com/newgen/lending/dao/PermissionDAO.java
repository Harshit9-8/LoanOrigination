package com.newgen.lending.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

import com.newgen.lending.config.DBConnection;

public class PermissionDAO {

    public Set<String> getPermissions(
            String roleName,
            String designationCode) throws SQLException {

        Set<String> permissions = new HashSet<>();

        String sql = """
            SELECT DISTINCT p.permission_code

            FROM PERMISSION p

            LEFT JOIN ROLE_PERMISSION rp
                ON p.permission_id = rp.permission_id
                AND rp.role_id = (
                SELECT role_id FROM ROLE
                WHERE role_name = ?
            )

            LEFT JOIN DESIGNATION_PERMISSION dp
                ON p.permission_id = dp.permission_id
                AND dp.designation_id =  (
                SELECT designation_id FROM DESIGNATION
                WHERE designation_code = ?
            )

            WHERE rp.permission_id IS NOT NULL
               OR dp.permission_id IS NOT NULL
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, roleName);

            if (designationCode == null) {
                ps.setNull(2, java.sql.Types.VARCHAR);
            } else {
                ps.setString(2, designationCode);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    permissions.add(rs.getString("permission_code"));
                }
            }
        }

        return permissions;
    }
}
