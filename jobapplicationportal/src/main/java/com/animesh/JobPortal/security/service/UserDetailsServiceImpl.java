package com.animesh.JobPortal.security.service;

import com.animesh.JobPortal.entity.Role;
import com.animesh.JobPortal.entity.User;
import com.animesh.JobPortal.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserDetailsServiceImpl  implements UserDetailsService {

    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        User user = userRepository.findByEmailIgnoreCaseAndIsActiveTrue(email)
                .orElseThrow(()-> new UsernameNotFoundException("User not found"));

        List<GrantedAuthority> authorities = getUserAuthorities(user);

        return new UserDetailsImpl(
                user.getId(),
                user.getEmail(),
                user.getPassword(),
                authorities

        );
    }

    private List<GrantedAuthority> getUserAuthorities(User user){

        List<GrantedAuthority> authorities = new ArrayList<>();

        List<Role> userRoles = user.getUserRoles();

        for (Role role : userRoles){

            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));
            authorities.add(new SimpleGrantedAuthority(role.getName()));

            List<SimpleGrantedAuthority> rolePermissions = role.getRolePermissions().stream()
                    .map(eachPermission -> new SimpleGrantedAuthority(eachPermission.getName()))
                    .toList();

            authorities.addAll(rolePermissions);
        }
        return authorities;
    }
}
