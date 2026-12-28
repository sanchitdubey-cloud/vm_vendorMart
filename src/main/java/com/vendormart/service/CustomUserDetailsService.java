package com.vendormart.service;

import com.vendormart.model.AdminPermission;
import com.vendormart.model.Role;
import com.vendormart.model.User;
import com.vendormart.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final AdminAccessService adminAccessService;

    public CustomUserDetailsService(UserRepository userRepository,
                                    AdminAccessService adminAccessService) {
        this.userRepository = userRepository;
        this.adminAccessService = adminAccessService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmailIgnoreCase(username.trim())
                .orElseThrow(() -> new UsernameNotFoundException("No account found with email: " + username));

        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));

        if (user.getRole() == Role.ADMIN) {
            if (user.isMainAdmin()) {
                authorities.add(new SimpleGrantedAuthority("ROLE_MAIN_ADMIN"));
            }
            Set<AdminPermission> permissions = adminAccessService.getPermissions(user);
            for (AdminPermission perm : permissions) {
                authorities.add(new SimpleGrantedAuthority("PERM_" + perm.name()));
            }
        }

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPasswordHash(),
                user.isEnabled(),
                true,
                true,
                true,
                authorities
        );
    }
}
