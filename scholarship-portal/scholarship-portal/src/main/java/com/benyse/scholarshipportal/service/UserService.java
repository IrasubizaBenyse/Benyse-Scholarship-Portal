
package com.benyse.scholarshipportal.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.benyse.scholarshipportal.entity.User;
import com.benyse.scholarshipportal.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerStudent(String fullName,
                                String email,
                                String password) {
        return registerAccount(fullName, email, password, "STUDENT");
    }

    public User registerAccount(String fullName,
                                String email,
                                String password,
                                String role) {

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                "This email is already registered."
            );
        }

        if (!role.equals("STUDENT") && !role.equals("OFFICER")) {
            throw new IllegalArgumentException("Invalid account role.");
        }

        User user = new User(
            fullName,
            email,
            passwordEncoder.encode(password),
            role
        );

        return userRepository.save(user);
    }

    // Test whether a password matches the saved Officer password.
    public boolean checkOfficerPassword(String rawPassword) {

        User officer = userRepository.findByEmail(
            "benyseishimwe03@gmail.com"
        );

        if (officer == null) {
            return false;
        }

        return passwordEncoder.matches(
            rawPassword,
            officer.getPassword()
        );
    }
}
