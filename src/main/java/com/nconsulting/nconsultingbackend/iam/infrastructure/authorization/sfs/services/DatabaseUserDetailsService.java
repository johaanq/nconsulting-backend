package com.nconsulting.nconsultingbackend.iam.infrastructure.authorization.sfs.services;

import com.nconsulting.nconsultingbackend.iam.domain.model.aggregates.IamUser;
import com.nconsulting.nconsultingbackend.iam.infrastructure.persistence.jpa.repositories.IamUserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final IamUserRepository iamUserRepository;

    public DatabaseUserDetailsService(IamUserRepository iamUserRepository) {
        this.iamUserRepository = iamUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        IamUser u = iamUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
        List<String> roleNames = iamUserRepository.findRoleNamesByUsername(username);
        var authorities = roleNames.stream()
                .map(n -> (GrantedAuthority) new SimpleGrantedAuthority(n))
                .toList();
        return User.builder()
                .username(u.getUsername())
                .password(u.getPasswordHash())
                .authorities(authorities)
                .disabled(!u.isEnabled())
                .build();
    }
}
