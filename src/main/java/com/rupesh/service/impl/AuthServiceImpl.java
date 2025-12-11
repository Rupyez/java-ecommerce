

package com.rupesh.service.impl;

import com.rupesh.configuration.JwtProvider;
import com.rupesh.domain.User_Role;
import com.rupesh.modal.Seller;
import com.rupesh.modal.User; // your User entity
import com.rupesh.modal.VerificationCode;
import com.rupesh.repository.SellerRepository;
import com.rupesh.repository.UserRepository;
import com.rupesh.response.SignUpRequest;
import com.rupesh.repository.VerificationCodeRepository;
import com.rupesh.response.UserResponse;
import com.rupesh.service.AuthService;

import com.rupesh.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final SellerRepository sellerRepository;
    private final PasswordEncoder passwordEncoder;
    private final VerificationCodeRepository verificationCodeRepository;
    private final EmailService emailService;
    private final JwtProvider jwtProvider;

    private static final String SELLER_PREFIX = "seller_";

    private static final String OTP_SUBJECT = "Your Signup OTP";
    private static final String OTP_TEXT = "Your OTP is: %s";

    // --------------------------------------------------
    // IMPLEMENT registerUser() because AuthService requires it
    // --------------------------------------------------


    //    Request otp
    public void sendOtp(String email){
        String otp = String.format("%06d", new Random().nextInt(999999));

        //save otp in db
        VerificationCode code = verificationCodeRepository.findByEmail(email);
        if(code == null){
            code = new VerificationCode();
            code.setEmail(email);
        }
        code.setOtp(otp);
        verificationCodeRepository.save(code);

        //send email
        emailService.sendVerificationOtpEmail(email, otp, OTP_SUBJECT, String.format(OTP_TEXT, otp));
    }



    @Override
    public UserResponse registerUser(SignUpRequest request) {

        VerificationCode verificationCode = verificationCodeRepository.findByEmail(request.getEmail());

        if (verificationCode == null) {
            throw new RuntimeException("OTP not generated for this email");
        }
        if (!verificationCode.getOtp().equals(request.getOtp())) {
            throw new RuntimeException("Invalid OTP");
        }


        // Check duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Create normal user
        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(User_Role.ROLE_CUSTOMER);
        user.setMobile(request.getMobile());

        User saved = userRepository.save(user);


        //optionally delete otp after successful signup
        verificationCodeRepository.delete(verificationCode);


        //Build JWT for immediate login
        List<GrantedAuthority> authorityList = new ArrayList<>();
        authorityList.add(new SimpleGrantedAuthority("ROLE_" + saved.getRole().name()));

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(saved.getEmail(), saved.getPassword(), authorityList);
        String jwt = jwtProvider.generateToken(new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(userDetails.getUsername(), null, authorityList));

        // Return response
        return UserResponse.builder()
                .id(saved.getId())
                .fullName(saved.getFullName())
                .email(saved.getEmail())
                .jwt(jwt)
                .role(saved.getRole())
                .build();
    }

    // --------------------------------------------------
    // LOAD USER OR SELLER
    // --------------------------------------------------

    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // If username starts with seller_
        if (username.startsWith(SELLER_PREFIX)) {

            String actualUsername = username.substring(SELLER_PREFIX.length());
            Seller seller = sellerRepository.findByEmail(actualUsername);

            if (seller != null) {
                return buildUserDetails(
                        seller.getEmail(),
                        seller.getPassword(),
                        seller.getRole()
                );
            }

        } else {
            // Normal user login
            User user = userRepository.findByEmail(username);

            if (user != null) {
                return buildUserDetails(
                        user.getEmail(),
                        user.getPassword(),
                        user.getRole()
                );
            }
        }

        throw new UsernameNotFoundException(
                "User or seller not found with email - " + username
        );
    }

    // --------------------------------------------------
    // COMMON METHOD TO BUILD SPRING SECURITY USERDETAILS
    // --------------------------------------------------
    private UserDetails buildUserDetails(String email, String password, User_Role role) {

        if (role == null) {
            role = User_Role.ROLE_CUSTOMER;
        }

        List<GrantedAuthority> authorityList = new ArrayList<>();
        authorityList.add(new SimpleGrantedAuthority("ROLE_" + role.name()));

        return new org.springframework.security.core.userdetails.User(
                email,
                password,
                authorityList
        );
    }
}
