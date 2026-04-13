package com.campus.config;

import com.campus.model.Role;
import com.campus.model.User;
import com.campus.model.Profile;
import com.campus.repository.RoleRepository;
import com.campus.repository.UserRepository;
import com.campus.repository.ProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ProfileRepository profileRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println("🔧 DataInitializer: Starting data initialization...");
        
        // Create default roles if not exists
        createRoles();
        
        // Create admin user if not exists
        createAdminUser();
        
        System.out.println("✅ DataInitializer: Data initialization completed!");
    }
    
    private void createRoles() {
        if (roleRepository.count() == 0) {
            System.out.println("📌 Creating default roles...");
            
            Role userRole = new Role("USER", "Regular user role");
            Role adminRole = new Role("ADMIN", "Administrator role");
            Role facultyRole = new Role("FACULTY", "Faculty member role");
            
            roleRepository.save(userRole);
            roleRepository.save(adminRole);
            roleRepository.save(facultyRole);
            
            System.out.println("✅ Roles created: USER, ADMIN, FACULTY");
        } else {
            System.out.println("✅ Roles already exist");
        }
    }
    
    private void createAdminUser() {
        // Check if admin already exists
        if (userRepository.findByEmail("sahu2408saurabh@bbdu.ac.in").isPresent()) {
            System.out.println("✅ Admin user already exists");
            return;
        }
        
        System.out.println("📌 Creating admin user...");
        
        try {
            // Create admin user
            User adminUser = new User();
            adminUser.setFullName("Saurabh Sahu");
            adminUser.setUsername("saurabh24");
            adminUser.setEmail("sahu2408saurabh@bbdu.ac.in");
            adminUser.setPassword(passwordEncoder.encode("sahu@24"));
            adminUser.setPhoneNumber("9876543210");
            adminUser.setDepartment("Computer Science");
            adminUser.setSemester(8);
            adminUser.setActive(true);
            adminUser.setEmailVerified(true);
            
            // Assign ADMIN and USER roles
            Set<Role> roles = new HashSet<>();
            Role adminRole = roleRepository.findByName("ADMIN")
                    .orElseThrow(() -> new RuntimeException("ADMIN role not found"));
            Role userRole = roleRepository.findByName("USER")
                    .orElseThrow(() -> new RuntimeException("USER role not found"));
            
            roles.add(adminRole);
            roles.add(userRole);
            adminUser.setRoles(roles);
            
            User savedAdmin = userRepository.save(adminUser);
            
            // Create profile for admin
            Profile profile = new Profile();
            profile.setUser(savedAdmin);
            profile.setBio("System Administrator");
            profile.setSkills("Java, Spring Boot, React, MySQL");
            profileRepository.save(profile);
            
            System.out.println("✅ Admin user created successfully!");
            System.out.println("   Email: sahu2408saurabh@bbdu.ac.in");
            System.out.println("   Password: sahu@24");
            System.out.println("   Roles: ADMIN, USER");
            
        } catch (Exception e) {
            System.err.println("❌ Error creating admin user: " + e.getMessage());
            e.printStackTrace();
        }
    }
}