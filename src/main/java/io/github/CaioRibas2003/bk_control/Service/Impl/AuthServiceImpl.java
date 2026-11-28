package io.github.CaioRibas2003.bk_control.Service.Impl;

import io.github.CaioRibas2003.bk_control.DTO.Request.LoginRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Request.ChangePasswordRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.LoginResponseDTO;
import io.github.CaioRibas2003.bk_control.Exception.BusinessRuleException;
import io.github.CaioRibas2003.bk_control.Exception.ResourceNotFoundException;
import io.github.CaioRibas2003.bk_control.Model.User;
import io.github.CaioRibas2003.bk_control.Repository.UserRepository;
import io.github.CaioRibas2003.bk_control.Security.JwtService;
import io.github.CaioRibas2003.bk_control.Service.Interfaces.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(AuthenticationManager authenticationManager, UserRepository userRepository,
                           JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.email(), dto.password())
        );

        User user = userRepository.findByEmailAndActiveTrue(dto.email())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado"));

        return new LoginResponseDTO(jwtService.generateToken(user), "Bearer", user.isFirstAccess());
    }

    @Override
    public void alterarSenhaPrimeiroAcesso(ChangePasswordRequestDTO dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessRuleException("Usuario nao autenticado");
        }

        User user = userRepository.findByEmailAndActiveTrue(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado"));

        if (!user.isFirstAccess()) {
            throw new BusinessRuleException("A troca de senha de primeiro acesso ja foi realizada");
        }
        if (passwordEncoder.matches(dto.newPassword(), user.getPassword())) {
            throw new BusinessRuleException("A nova senha deve ser diferente da senha temporaria");
        }

        user.setPassword(passwordEncoder.encode(dto.newPassword()));
        user.setFirstAccess(false);
        userRepository.save(user);
    }
}
