package com.newgen.lending.console;

import java.util.Scanner;

import com.newgen.lending.security.Session;

public class DashboardRouter {

    public static void route(
            Session session,
            Scanner scanner) {

        if (session.isAdmin()) {

            new AdminDashboard(scanner).show(session);

        } else if (session.isEmployee()) {

            new EmployeeDashboard(scanner).show(session);

        } else if (session.isCustomer()) {

            new CustomerDashboard(scanner).show(session);

        } else {

            System.out.println("Unknown user role.");
        }
    }
}
