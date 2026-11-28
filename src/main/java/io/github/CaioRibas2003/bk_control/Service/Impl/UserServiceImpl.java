package io.github.CaioRibas2003.bk_control.Service.Impl;

import io.github.CaioRibas2003.bk_control.DTO.Request.UserRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Request.UserUpdateRequestDTO;
import io.github.CaioRibas2003.bk_control.DTO.Response.UserResponseDTO;
import io.github.CaioRibas2003.bk_control.Exception.BusinessRuleException;
import io.github.CaioRibas2003.bk_control.Exception.DuplicateResourceException;
import io.github.CaioRibas2003.bk_control.Exception.ResourceNotFoundException;
import io.github.CaioRibas2003.bk_control.Model.User;
import io.github.CaioRibas2003.bk_control.Model.UserRole;
import io.github.CaioRibas2003.bk_control.Repository.UserRepository;
import io.github.CaioRibas2003.bk_control.Util.CpfValidator;
import io.github.CaioRibas2003.bk_control.Service.Interfaces.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<UserResponseDTO> listarUsuarios() {
        return userRepository.findByActiveTrue()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    public List<UserResponseDTO> listarUsuariosInativos() {
        return userRepository.findByActiveFalse()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    public Optional<UserResponseDTO> buscarPorId(Long id) {
        return userRepository.findByIdAndActiveTrue(id)
                .map(this::toResponseDTO);
    }

    @Override
    public UserResponseDTO salvar(UserRequestDTO dto) {
        validarDadosUnicos(dto);

        User user = new User();
        user.setName(dto.name());
        user.setEmail(dto.email());
        user.setCpf(dto.cpf());
        user.setPassword(passwordEncoder.encode(dto.password()));
        user.setRole(dto.role());
        user.setActive(true);
        user.setFirstAccess(true);

        User novoUsuario = userRepository.save(user);

        return toResponseDTO(novoUsuario);
    }

    @Override
    public Optional<UserResponseDTO> atualizar(Long id, UserUpdateRequestDTO dto) {
        if (!CpfValidator.isValid(dto.cpf())) {
            throw new BusinessRuleException("CPF invalido");
        }
        if (userRepository.existsByEmailAndIdNot(dto.email(), id)) {
            throw new DuplicateResourceException("Email ja cadastrado");
        }
        if (userRepository.existsByCpfAndIdNot(dto.cpf(), id)) {
            throw new DuplicateResourceException("CPF ja cadastrado");
        }

        return userRepository.findByIdAndActiveTrue(id).map(user -> {
            impedirRemocaoDoUltimoAdministrador(user, dto.role());
            user.setName(dto.name());
            user.setEmail(dto.email());
            user.setCpf(dto.cpf());
            user.setRole(dto.role());
            if (dto.password() != null && !dto.password().isBlank()) {
                user.setPassword(passwordEncoder.encode(dto.password()));
            }
            return toResponseDTO(userRepository.save(user));
        });
    }

    @Override
    public Optional<UserResponseDTO> reativar(Long id) {
        return userRepository.findByIdAndActiveFalse(id)
                .map(user -> {
                    user.setActive(true);
                    user.setDeletedAt(null);

                    User usuarioReativado = userRepository.save(user);

                    return toResponseDTO(usuarioReativado);
                });
    }

    @Override
    public void deletar(Long id) {
        User user = userRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && user.getEmail().equals(authentication.getName())) {
            throw new BusinessRuleException("Nao e permitido inativar o proprio usuario");
        }
        impedirRemocaoDoUltimoAdministrador(user, null);

        user.setActive(false);
        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    private void impedirRemocaoDoUltimoAdministrador(User user, UserRole novaRole) {
        boolean deixaDeSerAdministrador = user.getRole() == UserRole.ADMINISTRADOR
                && novaRole != UserRole.ADMINISTRADOR;
        if (deixaDeSerAdministrador
                && userRepository.countByRoleAndActiveTrue(UserRole.ADMINISTRADOR) <= 1) {
            throw new BusinessRuleException("Deve existir ao menos um administrador ativo");
        }
    }

    private void validarDadosUnicos(UserRequestDTO dto) {
        if (!CpfValidator.isValid(dto.cpf())) {
            throw new BusinessRuleException("CPF invalido");
        }

        if (userRepository.existsByEmail(dto.email())) {
            throw new DuplicateResourceException("Email ja cadastrado");
        }

        if (userRepository.existsByCpf(dto.cpf())) {
            throw new DuplicateResourceException("CPF ja cadastrado");
        }
    }

    private UserResponseDTO toResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCpf(),
                user.getRole(),
                user.isActive(),
                user.isFirstAccess(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getDeletedAt()
        );
    }
}
