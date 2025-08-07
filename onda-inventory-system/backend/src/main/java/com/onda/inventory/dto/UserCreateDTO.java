package com.onda.inventory.dto;

import com.onda.inventory.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserCreateDTO {
    private String username;
    private String email;
    private String password; // Frontend sends "password", we'll map it to passwordHash
    private String firstName;
    private String lastName;
    private String role;
    private String department;
    private String phone;
    private Boolean isActive;

    // Convert DTO to User entity
    public User toUser() {
        User user = new User();
        user.setUsername(this.username);
        user.setEmail(this.email);
        user.setPasswordHash(this.password); // Map password to passwordHash
        user.setFirstName(this.firstName);
        user.setLastName(this.lastName);
        
        // Handle role conversion
        if (this.role != null) {
            try {
                user.setRole(User.Role.valueOf(this.role.toUpperCase()));
            } catch (IllegalArgumentException e) {
                user.setRole(User.Role.USER); // Default to USER if invalid role
            }
        }
        
        user.setDepartment(this.department);
        user.setPhone(this.phone);
        user.setIsActive(this.isActive != null ? this.isActive : true);
        
        return user;
    }
}
