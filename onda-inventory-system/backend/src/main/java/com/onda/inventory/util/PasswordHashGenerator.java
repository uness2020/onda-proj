package com.onda.inventory.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // Generate hash for common passwords
        System.out.println("Hash for 'admin123': " + encoder.encode("admin123"));
        System.out.println("Hash for 'admin': " + encoder.encode("admin"));
        System.out.println("Hash for 'password': " + encoder.encode("password"));
        
        // Test if existing hash matches
        String existingHash = "$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi";
        System.out.println("Does existing hash match 'admin123'? " + encoder.matches("admin123", existingHash));
        System.out.println("Does existing hash match 'admin'? " + encoder.matches("admin", existingHash));
    }
}
