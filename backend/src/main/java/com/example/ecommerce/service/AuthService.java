package com.example.ecommerce.service;

import com.example.ecommerce.dto.AuthRequest;
import com.example.ecommerce.dto.AuthResponse;
import com.example.ecommerce.dto.OtpRequest;
import com.example.ecommerce.dto.OtpVerifyRequest;
import com.example.ecommerce.dto.SignupRequest;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.UserRepository;
import com.example.ecommerce.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    private final Map<String, String> otpStore = new ConcurrentHashMap<>();

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse signup(SignupRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already in use");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.getRoles().add("ROLE_USER");

        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthResponse(token);
    }

    public AuthResponse login(AuthRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (BadCredentialsException ex) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(request.getEmail());
        return new AuthResponse(token);
    }

    public void requestOtp(OtpRequest request) {
        String otp = generateOtp();
        otpStore.put(request.getIdentifier(), otp);
        // In a real implementation, send this OTP via SMS/Email.
        log.info("OTP for {}: {}", request.getIdentifier(), otp);
    }

    public AuthResponse verifyOtp(OtpVerifyRequest request) {
        String expected = otpStore.get(request.getIdentifier());
        if (expected == null || !expected.equals(request.getOtp())) {
            throw new IllegalArgumentException("Invalid or expired OTP");
        }

        otpStore.remove(request.getIdentifier());

        User user = userRepository.findByEmail(request.getIdentifier())
                .or(() -> userRepository.findByPhone(request.getIdentifier()))
                .orElseGet(() -> {
                    User newUser = new User();
                    if (request.getIdentifier().contains("@")) {
                        newUser.setEmail(request.getIdentifier());
                    } else {
                        newUser.setPhone(request.getIdentifier());
                    }
                    newUser.getRoles().add("ROLE_USER");
                    return userRepository.save(newUser);
                });

        String token = jwtUtil.generateToken(getTokenSubject(user));
        return new AuthResponse(token);
    }

    private String getTokenSubject(User user) {
        if (user.getEmail() != null) {
            return user.getEmail();
        }
        if (user.getPhone() != null) {
            return user.getPhone();
        }
        return user.getId();
    }

    private String generateOtp() {
        SecureRandom random = new SecureRandom();
        int value = 100000 + random.nextInt(900000);
        return String.valueOf(value);
    }
}
