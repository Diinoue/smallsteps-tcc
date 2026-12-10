package com.smallsteps.smallsteps.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.smallsteps.smallsteps.dto.ProfileDTOResponse;
import com.smallsteps.smallsteps.dto.UpdateProfileDTORequest;
import com.smallsteps.smallsteps.dto.UserDTO;
import com.smallsteps.smallsteps.entity.Usuario;
import com.smallsteps.smallsteps.repository.GoalRepository;
import com.smallsteps.smallsteps.repository.TagRepository;
import com.smallsteps.smallsteps.repository.TagUsuarioRepository;
import com.smallsteps.smallsteps.repository.UserRepository;
import com.smallsteps.smallsteps.security.AuthenticatedUserService;
import com.smallsteps.smallsteps.service.TagService;
import com.smallsteps.smallsteps.service.UserService;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private GoalRepository goalRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private TagUsuarioRepository tagUsuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private TagService tagService;
    private UserService userService;
    private AuthenticatedUserService authenticatedUserService;
    private UserController userController;
    private Usuario usuarioTeste;
    private Authentication authentication;

    @BeforeEach
    void setUp() {
        tagService = new TagService(tagRepository);
        userService = new UserService(userRepository, goalRepository, tagService, tagUsuarioRepository, passwordEncoder);
        authenticatedUserService = new AuthenticatedUserService(userRepository);
        userController = new UserController(userService, authenticatedUserService);

        usuarioTeste = new Usuario();
        usuarioTeste.setId(1);
        usuarioTeste.setNome("Lagarto Voador");
        usuarioTeste.setEmail("teste@email.com");
        usuarioTeste.setDescricao("Bio de teste");
        usuarioTeste.setStreakNum(127);

        authentication = new TestingAuthenticationToken("teste@email.com", "password", "read");
    }

    @Test
    @DisplayName("GET /users/profile deve retornar perfil do usuario autenticado")
    void deveRetornarPerfilUsuarioLogado() {
        when(userRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuarioTeste));

        ProfileDTOResponse response = userController.getMyProfile(authentication);

        assertNotNull(response);
        assertEquals("Lagarto Voador", response.name);
        assertEquals(127, response.streakCount);
    }

    @Test
    @DisplayName("PUT /users/profile deve atualizar perfil do usuario autenticado")
    void deveAtualizarPerfilUsuarioLogado() {
        when(userRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuarioTeste));
        when(userRepository.save(any(Usuario.class))).thenReturn(usuarioTeste);

        UpdateProfileDTORequest request = new UpdateProfileDTORequest();
        request.name = "Novo Nome";

        ProfileDTOResponse response = userController.updateMyProfile(authentication, request);

        assertNotNull(response);
        assertEquals("Novo Nome", usuarioTeste.getNome());
    }

    @Test
    @DisplayName("GET /users/{id} deve retornar perfil por ID")
    void deveRetornarPerfilPorId() {
        when(userRepository.findById(1)).thenReturn(Optional.of(usuarioTeste));

        ProfileDTOResponse response = userController.getProfileById(1);

        assertNotNull(response);
        assertEquals(1, response.id);
        assertEquals("Lagarto Voador", response.name);
    }

    @Test
    @DisplayName("POST /users deve delegar criacao de usuario para a service")
    void deveCriarUsuario() {
        UserDTO dto = new UserDTO();
        dto.setName("  Novo Usuario  ");
        dto.setEmail("  Novo@Email.COM  ");
        dto.setPassword("senha123");

        when(userRepository.findByEmail("novo@email.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("senha123")).thenReturn("hash_senha123");
        when(userRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario criado = userController.create(dto);

        assertNotNull(criado);
        assertEquals("Novo Usuario", criado.getNome());
        assertEquals("novo@email.com", criado.getEmail());
        assertEquals("hash_senha123", criado.getSenha());
    }

    @Test
    @DisplayName("POST /users deve retornar 400 quando dados obrigatorios estiverem ausentes")
    void deveRetornar400QuandoDadosInvalidos() {
        UserDTO dto = new UserDTO();
        dto.setName("Novo Usuario");
        dto.setEmail("");
        dto.setPassword("senha123");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> userController.create(dto));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    @DisplayName("POST /users deve retornar 409 quando email ja estiver cadastrado")
    void deveRetornar409QuandoEmailDuplicado() {
        UserDTO dto = new UserDTO();
        dto.setName("Novo Usuario");
        dto.setEmail("teste@email.com");
        dto.setPassword("senha123");

        when(userRepository.findByEmail("teste@email.com")).thenReturn(Optional.of(usuarioTeste));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> userController.create(dto));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    @DisplayName("GET /users/{id} deve retornar 404 quando usuario nao existir")
    void deveRetornar404QuandoPerfilPorIdNaoExistir() {
        when(userRepository.findById(99)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> userController.getProfileById(99));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("GET /users/profile deve retornar 404 quando usuario logado nao existir no banco")
    void deveRetornar404QuandoMeuPerfilNaoExistir() {
        when(userRepository.findByEmail("teste@email.com")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> userController.getMyProfile(authentication));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    @DisplayName("PUT /users/profile deve retornar 400 quando corpo for nulo")
    void deveRetornar400QuandoAtualizarPerfilComBodyNulo() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> userController.updateMyProfile(authentication, null));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }
}
