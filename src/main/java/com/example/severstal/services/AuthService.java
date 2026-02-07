package com.example.severstal.services;


import com.example.severstal.controllers.dto.AuthRequest;
import com.example.severstal.controllers.dto.AuthResponse;
import com.example.severstal.controllers.dto.RegisterRequest;
import com.example.severstal.exceptions.BadRequestException;
import com.example.severstal.exceptions.NotFoundException;
import com.example.severstal.models.entites.Supplier;
import com.example.severstal.models.entites.User;
import com.example.severstal.models.enums.Role;
import com.example.severstal.repository.SupplierRepository;
import com.example.severstal.repository.UserRepository;
import com.example.severstal.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;


@Service
@RequiredArgsConstructor
public class AuthService {


    private final UserRepository userRepository;
    private final SupplierRepository supplierRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;


    @Transactional
    public AuthResponse registerSupplier(RegisterRequest req) {

        if (userRepository.existsByUsername(req.getUsername())) {
            throw new BadRequestException("Username already exists");
        }

        // create supplier
        Supplier supplier = Supplier.builder()
                .name(req.getSupplierName())
                .contactInfo(req.getContactInfo())
                .build();

        supplierRepository.save(supplier);

        // create user
        User user = User.builder()
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .supplier(supplier)
                .roles(Set.of(Role.ROLE_SUPPLIER))
                .build();

        userRepository.save(user);

        // jwt
        String token = jwtTokenProvider.createToken(
                user.getUsername(),
                user.getRoles().stream().map(Enum::name).collect(java.util.stream.Collectors.toSet())
        );

        return new AuthResponse(token);
    }



    public AuthResponse login(AuthRequest req) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
        User user = userRepository.findByUsername(req.getUsername()).orElseThrow(() -> new NotFoundException("User not found"));


        String token = jwtTokenProvider.createToken(user.getUsername(), user.getRoles().stream().map(Enum::name).collect(java.util.stream.Collectors.toSet()));
        return new AuthResponse(token);
    }
}