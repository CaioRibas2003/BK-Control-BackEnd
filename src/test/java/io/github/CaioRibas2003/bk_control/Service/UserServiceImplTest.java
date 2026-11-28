package io.github.CaioRibas2003.bk_control.Service;

import io.github.CaioRibas2003.bk_control.DTO.Request.UserRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Request.UserUpdateRequestDTO;
import io.github.CaioRibas2003.bk_control.Exception.BusinessRuleException;
import io.github.CaioRibas2003.bk_control.Exception.DuplicateResourceException;
import io.github.CaioRibas2003.bk_control.Model.User;
import io.github.CaioRibas2003.bk_control.Model.UserRole;
import io.github.CaioRibas2003.bk_control.Repository.UserRepository;
import io.github.CaioRibas2003.bk_control.Service.Impl.UserServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import jakarta.validation.Validation;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {
    @Mock UserRepository repository;
    @Mock PasswordEncoder passwordEncoder;

    @ParameterizedTest
    @NullAndEmptySource
    void atualizaDadosSemAlterarSenha(String password) {
        User user = usuario(1L, "antigo@teste.com", UserRole.COLABORADOR);
        var dto = new UserUpdateRequestDTO(
                "Novo Nome", "novo@teste.com", "52998224725", password, UserRole.COLABORADOR);
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(dto).isEmpty());
        }
        when(repository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(user));
        when(repository.save(user)).thenReturn(user);

        var response = new UserServiceImpl(repository, passwordEncoder).atualizar(1L, dto).orElseThrow();

        assertEquals("novo@teste.com", response.email());
        assertEquals("antiga", user.getPassword());
        org.mockito.Mockito.verifyNoInteractions(passwordEncoder);
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc123", "abcdefgh", "12345678", "        "})
    void rejeitaNovaSenhaForaDoPadrao(String password) {
        var dto = new UserUpdateRequestDTO(
                "Nome", "usuario@teste.com", "52998224725", password, UserRole.COLABORADOR);
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(dto).stream()
                    .anyMatch(violation -> violation.getPropertyPath().toString().equals("password")));
        }
    }

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void atualizaUsuarioESenha() {
        User user = usuario(1L, "antigo@teste.com", UserRole.COLABORADOR);
        UserUpdateRequestDTO dto = new UserUpdateRequestDTO(
                "Novo Nome", "novo@teste.com", "52998224725", "senha123", UserRole.ADMINISTRADOR);
        when(repository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("senha123")).thenReturn("hash");
        when(repository.save(user)).thenReturn(user);

        var response = new UserServiceImpl(repository, passwordEncoder).atualizar(1L, dto).orElseThrow();

        assertEquals("novo@teste.com", response.email());
        assertEquals("hash", user.getPassword());
        assertEquals(UserRole.ADMINISTRADOR, response.role());
    }

    @Test
    void criaUsuarioMarcadoParaPrimeiroAcesso() {
        UserRequestDTO dto = new UserRequestDTO(
                "Novo Usuario", "novo@teste.com", "52998224725", "senha123", UserRole.COLABORADOR);
        when(passwordEncoder.encode("senha123")).thenReturn("hash");
        when(repository.save(org.mockito.ArgumentMatchers.any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = new UserServiceImpl(repository, passwordEncoder).salvar(dto);

        assertTrue(response.firstAccess());
        verify(repository).save(org.mockito.ArgumentMatchers.argThat(User::isFirstAccess));
    }

    @Test
    void rejeitaEmailDuplicadoNaAtualizacao() {
        var dto = new UserUpdateRequestDTO(
                "Nome", "duplicado@teste.com", "52998224725", null, UserRole.COLABORADOR);
        when(repository.existsByEmailAndIdNot("duplicado@teste.com", 1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> new UserServiceImpl(repository, passwordEncoder).atualizar(1L, dto));
    }

    @Test
    void impedeInativarProprioUsuario() {
        User user = usuario(1L, "admin@teste.com", UserRole.ADMINISTRADOR);
        when(repository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(user));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin@teste.com", null));

        assertThrows(BusinessRuleException.class,
                () -> new UserServiceImpl(repository, passwordEncoder).deletar(1L));
        verify(repository, never()).save(user);
    }

    @Test
    void impedeInativarUltimoAdministrador() {
        User user = usuario(1L, "admin@teste.com", UserRole.ADMINISTRADOR);
        when(repository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(user));
        when(repository.countByRoleAndActiveTrue(UserRole.ADMINISTRADOR)).thenReturn(1L);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("outro@teste.com", null));

        assertThrows(BusinessRuleException.class,
                () -> new UserServiceImpl(repository, passwordEncoder).deletar(1L));
    }

    private User usuario(Long id, String email, UserRole role) {
        User user = new User();
        user.setId(id);
        user.setName("Usuario");
        user.setEmail(email);
        user.setCpf("52998224725");
        user.setPassword("antiga");
        user.setRole(role);
        user.setActive(true);
        return user;
    }
}
