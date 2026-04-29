package com.payroll.auth;

import com.payroll.dao.AdminDAO;

import java.sql.SQLException;
import java.util.Scanner;

public class AdminAuth {

    private final AdminDAO adminDAO = new AdminDAO();

    public boolean login(Scanner sc) {
        System.out.println("\n========== ADMIN LOGIN ==========");
        for (int attempt = 1; attempt <= 3; attempt++) {
            System.out.print("Username: ");
            String u = sc.nextLine().trim();
            System.out.print("Password: ");
            String p = sc.nextLine().trim();
            try {
                if (adminDAO.validate(u, p)) {
                    System.out.println("Login successful. Welcome, " + u + "!");
                    return true;
                }
            } catch (SQLException ex) {
                System.out.println("Database error: " + ex.getMessage());
                return false;
            }
            System.out.println("Invalid credentials. Attempts remaining: " + (3 - attempt));
        }
        System.out.println("Too many failed attempts. Exiting.");
        return false;
    }
}
