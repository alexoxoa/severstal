package com.example.severstal.security;

import com.example.severstal.exceptions.NotFoundException;
import com.example.severstal.exceptions.UnauthorizedException;
import com.example.severstal.models.entites.Supplier;
import com.example.severstal.models.entites.User;
import com.example.severstal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;


@Component
@RequiredArgsConstructor
public class CurrentUserService {


    private final UserRepository userRepository;


    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new UnauthorizedException("No authenticated user");
        }
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new NotFoundException("Authenticated user not found: " + auth.getName()));
    }


    public boolean isSupplier() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        Set<String> roles = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
        return roles.contains("ROLE_SUPPLIER");
    }


    public boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        Set<String> roles = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.toSet());
        return roles.contains("ROLE_ADMIN");
    }


    public Supplier getSupplier() {
        User user = getCurrentUser();
        if (user.getSupplier() == null) {
            throw new UnauthorizedException("Current user is not linked to a supplier");
        }
        return user.getSupplier();
    }
}