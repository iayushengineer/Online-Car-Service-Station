package com.app.config;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenerateBCryptHash {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        System.out.println("==========================================");
        System.out.println("FRESH BCRYPT HASHES FOR YOUR APPLICATION");
        System.out.println("RUN THIS AND USE THE SQL BELOW IN H2 CONSOLE");
        System.out.println("==========================================");
        System.out.println();
        
        // Generate fresh hash for Admin@123
        String adminHash = encoder.encode("Admin@123");
        System.out.println("1. FOR Admin@123 (admin@cs.com):");
        System.out.println("Password: Admin@123");
        System.out.println("Hash: " + adminHash);
        System.out.println("Length: " + adminHash.length());
        System.out.println("Valid: " + adminHash.startsWith("$2a$10$"));
        System.out.println("SQL: UPDATE users SET password = '" + adminHash + "' WHERE email = 'admin@cs.com';");
        System.out.println();
        
        // Generate fresh hash for Vendor@123
        String vendorHash = encoder.encode("Vendor@123");
        System.out.println("2. FOR Vendor@123 (vendor@cs.com):");
        System.out.println("Password: Vendor@123");
        System.out.println("Hash: " + vendorHash);
        System.out.println("SQL: UPDATE users SET password = '" + vendorHash + "' WHERE email = 'vendor@cs.com';");
        System.out.println();
        
        // Generate fresh hash for Employee@123
        String employeeHash = encoder.encode("Employee@123");
        System.out.println("3. FOR Employee@123 (employee@cs.com):");
        System.out.println("Password: Employee@123");
        System.out.println("Hash: " + employeeHash);
        System.out.println("SQL: UPDATE users SET password = '" + employeeHash + "' WHERE email = 'employee@cs.com';");
        System.out.println();
        
        // Generate fresh hash for Customer@123
        String customerHash = encoder.encode("Customer@123");
        System.out.println("4. FOR Customer@123 (customer@cs.com):");
        System.out.println("Password: Customer@123");
        System.out.println("Hash: " + customerHash);
        System.out.println("SQL: UPDATE users SET password = '" + customerHash + "' WHERE email = 'customer@cs.com';");
        System.out.println();
        
        System.out.println("==========================================");
        System.out.println("COPY ALL 4 SQL COMMANDS ABOVE");
        System.out.println("RUN THEM IN H2 CONSOLE, THEN:");
        System.out.println("1. Run: COMMIT;");
        System.out.println("2. Change WebSecurityConfig back to BCryptPasswordEncoder");
        System.out.println("3. Restart application");
        System.out.println("4. Test login!");
        System.out.println("==========================================");
        
        // Verify all hashes work
        System.out.println();
        System.out.println("VERIFICATION TEST:");
        System.out.println("Admin@123 matches: " + encoder.matches("Admin@123", adminHash));
        System.out.println("Vendor@123 matches: " + encoder.matches("Vendor@123", vendorHash));
        System.out.println("Employee@123 matches: " + encoder.matches("Employee@123", employeeHash));
        System.out.println("Customer@123 matches: " + encoder.matches("Customer@123", customerHash));
    }
}