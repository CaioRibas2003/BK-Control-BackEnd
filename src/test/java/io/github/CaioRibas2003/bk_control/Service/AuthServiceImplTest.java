package io.github.CaioRibas2003.bk_control.Service;

import io.github.CaioRibas2003.bk_control.DTO.Request.ChangePasswordRequestDTO;
import io.github.CaioRibas2003.bk_control.Model.User;
import io.github.CaioRibas2003.bk_control.Repository.UserRepository;
import io.github.CaioRibas2003.bk_control.Security.JwtService;
import io.github.CaioRibas2003.bk_control.Service.Impl.AuthServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {
    @Mock AuthenticationManager authenticationManager;
    @Mock UserRepository repository;
    @Mock JwtService jwtService;
    @Mock PasswordEncoder passwordEncoder;

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void trocaSenhaEDesmarcaPrimeiroAcesso() {
        User user = new User();
        user.setEmail("usuario@teste.com");
        user.setPassword("hash-temporario");
        user.setFirstAccess(true);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "usuario@teste.com", null, AuthorityUtils.NO_AUTHORITIES));
        when(repository.findByEmailAndActiveTrue("usuario@teste.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("novaSenha123", "hash-temporario")).thenReturn(false);
        when(passwordEncoder.encode("novaSenha123")).thenReturn("hash-novo");

        new AuthServiceImpl(authenticationManager, repository, jwtService, passwordEncoder)
                .alterarSenhaPrimeiroAcesso(new ChangePasswordRequestDTO("novaSenha123"));

        assertEquals("hash-novo", user.getPassword());
        assertFalse(user.isFirstAccess());
        verify(repository).save(user);
    }
}
