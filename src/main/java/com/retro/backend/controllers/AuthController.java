package com.retro.backend.controllers;

import com.retro.backend.models.User;
import com.retro.backend.payload.request.LoginRequest;
import com.retro.backend.payload.request.SignupRequest;
import com.retro.backend.payload.response.MessageResponse;
import com.retro.backend.payload.response.UserInfoResponse;
import com.retro.backend.repository.UserRepository;
import com.retro.backend.security.jwt.JwtUtils;
import com.retro.backend.services.LocationService;
import com.retro.backend.services.UserDetailsImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor
public class AuthController {
    AuthenticationManager authenticationManager;
    UserRepository userRepository;
    PasswordEncoder encoder;
    JwtUtils jwtUtils;
    LocationService locationService;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            User user = userRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new RuntimeException("Error: User not found."));

            Authentication authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(user.getUsername(), loginRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);

            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

            // Generate JWT token and cookie
            ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(userDetails);
            String jwtToken = jwtUtils.generateTokenFromUsername(userDetails.getUsername());

            List<String> roles = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();

            // Fetch user entity to get location information
            User userEntity = userRepository.findById(userDetails.getId()).orElse(null);
            
            UserInfoResponse userInfoResponse;
            if (userEntity != null) {
                userInfoResponse = new UserInfoResponse(
                    userDetails.getId(),
                    userDetails.getUsername(),
                    userDetails.getEmail(),
                    roles,
                    userEntity.getCountry(),
                    userEntity.getCity(),
                    userEntity.getRegion(),
                    userEntity.getTimezone(),
                    userEntity.getLatitude(),
                    userEntity.getLongitude()
                );
            } else {
                userInfoResponse = new UserInfoResponse(
                    userDetails.getId(),
                    userDetails.getUsername(),
                    userDetails.getEmail(),
                    roles
                );
            }
            
            // Add JWT token to response
            userInfoResponse.setToken(jwtToken);

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                    .body(userInfoResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                new MessageResponse("Signin failed: " + e.getMessage())
            );
        }
    }

    @PostMapping("/signup")
    @Transactional
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest, HttpServletRequest request) {
        try {
            // Check existing users with direct repository calls
            if (userRepository.existsByUsername(signUpRequest.getUsername())) {
                return ResponseEntity.badRequest().body(new MessageResponse("Error: Username is already taken!"));
            }

            if (userRepository.existsByEmail(signUpRequest.getEmail())) {
                return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
            }

            // Get real IP address and fetch comprehensive location data
            String realIP = locationService.getRealIPAddress(request);
            com.retro.backend.models.Location userLocation = locationService.getLocationFromIP(realIP);

            // Create user with automatically detected location information
            User user = User.builder()
                    .username(signUpRequest.getUsername())
                    .email(signUpRequest.getEmail())
                    .password(encoder.encode(signUpRequest.getPassword()))
                    .country(userLocation.getCountryCode())
                    .city(userLocation.getCity())
                    .region(userLocation.getRegionName())
                    .timezone(userLocation.getTimezone())
                    .latitude(userLocation.getLat())
                    .longitude(userLocation.getLon())
                    .build();

            // Save user with direct repository call
            User savedUser = userRepository.save(user);

            // Generate JWT token for the new user
            String jwtToken = jwtUtils.generateTokenFromUsername(savedUser.getUsername());
            ResponseCookie jwtCookie = jwtUtils.generateJwtCookie(
                UserDetailsImpl.build(savedUser)
            );

            // Create user info response with location and token
            UserInfoResponse userInfoResponse = new UserInfoResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                List.of("USER"), // Default role
                savedUser.getCountry(),
                savedUser.getCity(),
                savedUser.getRegion(),
                savedUser.getTimezone(),
                savedUser.getLatitude(),
                savedUser.getLongitude()
            );
            userInfoResponse.setToken(jwtToken);

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                    .body(userInfoResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(
                new MessageResponse("Registration failed: " + e.getMessage())
            );
        }
    }

    @PostMapping("/signout")
    public ResponseEntity<?> logoutUser() {
        ResponseCookie cookie = jwtUtils.getCleanJwtCookie();
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new MessageResponse("You've been signed out!"));
    }
}
