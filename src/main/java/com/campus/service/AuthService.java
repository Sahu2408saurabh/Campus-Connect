package com.campus.service;

import com.campus.dto.AuthRequest;
import com.campus.dto.AuthResponse;
import com.campus.dto.RegisterRequest;
import com.campus.model.Role;
import com.campus.model.User;
import com.campus.model.Profile;
import com.campus.repository.RoleRepository;
import com.campus.repository.UserRepository;
import com.campus.repository.ProfileRepository;
import com.campus.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private ProfileRepository profileRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public AuthResponse login(AuthRequest request) {
        System.out.println("=========================================");
        System.out.println("Login attempt for email: " + request.getEmail());
        
        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found with email: " + request.getEmail()));
        
        System.out.println("User found: " + user.getUsername());
        System.out.println("User active: " + user.isActive());
        System.out.println("User roles: " + user.getRoles().stream().map(Role::getName).collect(Collectors.toList()));
        
        // Authenticate with username
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(user.getUsername(), request.getPassword())
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtil.generateToken(authentication);
        
        Set<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
        
        System.out.println("Login successful! JWT generated");
        System.out.println("=========================================");
        
        return new AuthResponse(jwt, user.getId(), user.getUsername(), user.getEmail(), user.getFullName(), roles);
    }
    
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        System.out.println("=========================================");
        System.out.println("Registration attempt for email: " + request.getEmail());
        
        // Check if user exists
        if (userRepository.existsByUsername(request.getUsername())) {
            System.out.println("Username already taken: " + request.getUsername());
            throw new RuntimeException("Username is already taken!");
        }
        
        if (userRepository.existsByEmail(request.getEmail())) {
            System.out.println("Email already in use: " + request.getEmail());
            throw new RuntimeException("Email is already in use!");
        }
        
        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setEnrollmentNumber(request.getEnrollmentNumber());
        user.setDepartment(request.getDepartment());
        user.setSemester(request.getSemester());
        user.setActive(true);
        user.setEmailVerified(false);
        
        // Assign default role (USER)
        Set<Role> roles = new HashSet<>();
        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new RuntimeException("Default USER role not found"));
        roles.add(userRole);
        user.setRoles(roles);
        
        User savedUser = userRepository.save(user);
        System.out.println("User saved with ID: " + savedUser.getId());
        
        // Create empty profile
        Profile profile = new Profile();
        profile.setUser(savedUser);
        profileRepository.save(profile);
        System.out.println("Profile created for user");
        
        // Auto login after registration
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        String jwt = jwtUtil.generateToken(authentication);
        
        Set<String> roleStrings = savedUser.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
        
        System.out.println("Registration successful! JWT generated");
        System.out.println("=========================================");
        
        return new AuthResponse(jwt, savedUser.getId(), savedUser.getUsername(), savedUser.getEmail(), savedUser.getFullName(), roleStrings);
    }
    
    @Transactional
    public AuthResponse registerAdmin(RegisterRequest request) {
        System.out.println("=========================================");
        System.out.println("Admin Registration attempt for email: " + request.getEmail());
        
        // Check if user exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username is already taken!");
        }
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already in use!");
        }
        
        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        user.setEnrollmentNumber(request.getEnrollmentNumber());
        user.setDepartment(request.getDepartment());
        user.setSemester(request.getSemester());
        user.setActive(true);
        user.setEmailVerified(false);
        
        // Assign both USER and ADMIN roles
        Set<Role> roles = new HashSet<>();
        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new RuntimeException("USER role not found"));
        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new RuntimeException("ADMIN role not found"));
        roles.add(userRole);
        roles.add(adminRole);
        user.setRoles(roles);
        
        User savedUser = userRepository.save(user);
        System.out.println("Admin user saved with ID: " + savedUser.getId());
        
        // Create empty profile
        Profile profile = new Profile();
        profile.setUser(savedUser);
        profileRepository.save(profile);
        
        // Auto login after registration
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        String jwt = jwtUtil.generateToken(authentication);
        
        Set<String> roleStrings = savedUser.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
        
        System.out.println("Admin registration successful!");
        System.out.println("=========================================");
        
        return new AuthResponse(jwt, savedUser.getId(), savedUser.getUsername(), savedUser.getEmail(), savedUser.getFullName(), roleStrings);
    }
    
    public User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    
    @Transactional
    public User updateUserProfile(Long userId, User updatedUser) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (updatedUser.getFullName() != null) user.setFullName(updatedUser.getFullName());
        if (updatedUser.getPhoneNumber() != null) user.setPhoneNumber(updatedUser.getPhoneNumber());
        if (updatedUser.getDepartment() != null) user.setDepartment(updatedUser.getDepartment());
        if (updatedUser.getSemester() != null) user.setSemester(updatedUser.getSemester());
        
        return userRepository.save(user);
    }
}