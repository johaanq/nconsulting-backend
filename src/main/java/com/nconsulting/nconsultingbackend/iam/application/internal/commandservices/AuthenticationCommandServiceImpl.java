package com.nconsulting.nconsultingbackend.iam.application.internal.commandservices;

import com.nconsulting.nconsultingbackend.iam.domain.exception.UsernameAlreadyTakenException;
import com.nconsulting.nconsultingbackend.iam.domain.model.AuthenticationResult;
import com.nconsulting.nconsultingbackend.iam.domain.model.IamRoleNames;
import com.nconsulting.nconsultingbackend.iam.domain.model.aggregates.IamUser;
import com.nconsulting.nconsultingbackend.iam.domain.model.aggregates.IamUserProfile;
import com.nconsulting.nconsultingbackend.iam.domain.model.aggregates.Role;
import com.nconsulting.nconsultingbackend.iam.domain.model.commands.SignInCommand;
import com.nconsulting.nconsultingbackend.iam.domain.model.commands.SignUpCommand;
import com.nconsulting.nconsultingbackend.iam.domain.services.AuthenticationCommandService;
import com.nconsulting.nconsultingbackend.iam.infrastructure.persistence.jpa.repositories.IamUserProfileRepository;
import com.nconsulting.nconsultingbackend.iam.infrastructure.persistence.jpa.repositories.IamUserRepository;
import com.nconsulting.nconsultingbackend.iam.infrastructure.persistence.jpa.repositories.RoleRepository;
import com.nconsulting.nconsultingbackend.iam.infrastructure.tokens.jjwt.JwtTokenService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthenticationCommandServiceImpl implements AuthenticationCommandService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final IamUserRepository iamUserRepository;
    private final IamUserProfileRepository iamUserProfileRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthenticationCommandServiceImpl(
            AuthenticationManager authenticationManager,
            JwtTokenService jwtTokenService,
            IamUserRepository iamUserRepository,
            IamUserProfileRepository iamUserProfileRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
        this.iamUserRepository = iamUserRepository;
        this.iamUserProfileRepository = iamUserProfileRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public AuthenticationResult signIn(SignInCommand command) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(command.username(), command.password()));
        IamUser user = iamUserRepository.findByUsernameWithRoles(command.username().trim())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return buildAuthResult(user);
    }

    @Override
    @Transactional
    public AuthenticationResult register(SignUpCommand command) {
        String user = command.username().trim();
        if (iamUserRepository.existsByUsername(user)) {
            throw new UsernameAlreadyTakenException(user);
        }
        Role roleDeveloper = roleRepository.findByName(IamRoleNames.DEVELOPER)
                .orElseGet(() -> roleRepository.save(new Role(IamRoleNames.DEVELOPER)));

        IamUser entity = new IamUser();
        entity.setUsername(user);
        entity.setPasswordHash(passwordEncoder.encode(command.password()));
        entity.setEnabled(true);
        entity.getRoles().add(roleDeveloper);
        entity = iamUserRepository.save(entity);

        String fn = command.fullName().trim();
        String em = command.email().trim();
        IamUserProfile profile = new IamUserProfile();
        profile.setUser(entity);
        profile.setFullName(fn);
        profile.setEmail(em);
        iamUserProfileRepository.save(profile);

        return buildAuthResult(
                iamUserRepository.findByUsernameWithRoles(user)
                        .orElseThrow(() -> new IllegalStateException("Usuario recién creado no encontrado")));
    }

    private AuthenticationResult buildAuthResult(IamUser user) {
        List<String> roleNames = iamUserRepository.findRoleNamesByUsername(user.getUsername());
        String token = jwtTokenService.generateToken(user.getUsername(), roleNames);
        var profileOpt = iamUserProfileRepository.findByUser_Id(user.getId());
        String fullName = profileOpt.map(IamUserProfile::getFullName).orElse("");
        String email = profileOpt.map(IamUserProfile::getEmail).orElse("");
        return new AuthenticationResult(
                token,
                jwtTokenService.getExpirationSeconds(),
                user.getUsername(),
                fullName != null ? fullName : "",
                email != null ? email : "",
                roleNames
        );
    }
}
