package com.nexus.LoginJWT.service;

import com.nexus.LoginJWT.config.GerenciadorTokenJwt;
import com.nexus.LoginJWT.dto.UsuarioListarDto;
import com.nexus.LoginJWT.dto.UsuarioTokenDto;
import com.nexus.LoginJWT.entity.Usuario;
import com.nexus.LoginJWT.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private GerenciadorTokenJwt gerenciadorTokenJwt;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private UsuarioService usuarioService;

    @AfterEach
    void limparContextoSeguranca() {
        SecurityContextHolder.clearContext();
    }

    private Usuario criarUsuarioPadrao() {
        Usuario usuario = new Usuario();
        usuario.setEmail("cardoso@email.com");
        usuario.setSenha("senha123");
        return usuario;
    }

    @Nested
    @DisplayName("Testes de criação de usuário")
    class CriarUsuarioTestes {

        @Test
        @DisplayName("Deve criptografar a senha e salvar o usuário com sucesso")
        void deveCriarUsuarioComSucesso() {
            // Given
            Usuario novoUsuario = criarUsuarioPadrao();
            String senhaCriptografada = "$2a$10$senhaCriptografadaHash";

            Mockito.when(passwordEncoder.encode("senha123")).thenReturn(senhaCriptografada);
            Mockito.when(usuarioRepository.save(novoUsuario)).thenReturn(novoUsuario);

            // When
            usuarioService.criar(novoUsuario);

            // Then
            Assertions.assertEquals(senhaCriptografada, novoUsuario.getSenha());
            Mockito.verify(passwordEncoder, Mockito.times(1)).encode("senha123");
            Mockito.verify(usuarioRepository, Mockito.times(1)).save(novoUsuario);
        }
    }

    @Nested
    @DisplayName("Testes de autenticação de usuário")
    class AutenticarUsuarioTestes {

        @Test
        @DisplayName("Deve autenticar o usuário e retornar o DTO com token JWT gerado")
        void deveAutenticarComSucesso() {
            // Given
            Usuario usuario = criarUsuarioPadrao();
            String tokenEsperado = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.token";
            Authentication authentication = Mockito.mock(Authentication.class);

            Mockito.when(authenticationManager.authenticate(Mockito.any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(authentication);
            Mockito.when(usuarioRepository.findByEmail(usuario.getEmail()))
                    .thenReturn(Optional.of(usuario));
            Mockito.when(gerenciadorTokenJwt.generateToken(authentication))
                    .thenReturn(tokenEsperado);

            // When
            UsuarioTokenDto resultado = usuarioService.autenticar(usuario);

            // Then
            Assertions.assertNotNull(resultado);
            Assertions.assertEquals(tokenEsperado, resultado.getToken());
            Assertions.assertEquals(usuario.getEmail(), resultado.getEmail());
            Assertions.assertEquals(authentication, SecurityContextHolder.getContext().getAuthentication());
            Mockito.verify(gerenciadorTokenJwt, Mockito.times(1)).generateToken(authentication);
        }

        @Test
        @DisplayName("Deve lançar ResponseStatusException 404 quando e-mail não estiver cadastrado")
        void deveLancarExceptionQuandoEmailNaoCadastrado() {
            // Given
            Usuario usuario = criarUsuarioPadrao();
            Authentication authentication = Mockito.mock(Authentication.class);

            Mockito.when(authenticationManager.authenticate(Mockito.any(UsernamePasswordAuthenticationToken.class)))
                    .thenReturn(authentication);
            Mockito.when(usuarioRepository.findByEmail(usuario.getEmail()))
                    .thenReturn(Optional.empty());

            // When & Then
            ResponseStatusException exception = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> usuarioService.autenticar(usuario)
            );

            Assertions.assertEquals(404, exception.getStatusCode().value());
            Assertions.assertEquals("Email do usuário não cadastrado", exception.getReason());
            Mockito.verify(gerenciadorTokenJwt, Mockito.never()).generateToken(Mockito.any());
        }

        @Test
        @DisplayName("Deve propagar exception quando as credenciais forem inválidas")
        void deveLancarExceptionQuandoCredenciaisInvalidas() {
            // Given
            Usuario usuario = criarUsuarioPadrao();

            Mockito.when(authenticationManager.authenticate(Mockito.any(UsernamePasswordAuthenticationToken.class)))
                    .thenThrow(new BadCredentialsException("Credenciais inválidas"));

            // When & Then
            Assertions.assertThrows(BadCredentialsException.class, () -> usuarioService.autenticar(usuario));

            Mockito.verify(usuarioRepository, Mockito.never()).findByEmail(Mockito.anyString());
            Mockito.verify(gerenciadorTokenJwt, Mockito.never()).generateToken(Mockito.any());
        }
    }

    @Nested
    @DisplayName("Testes de listagem de usuários")
    class ListarTodosTestes {

        @Test
        @DisplayName("Deve retornar lista de UsuarioListarDto quando houver usuários cadastrados")
        void deveListarTodosQuandoHouverUsuariosCadastrados() {
            // Given
            Usuario usuario1 = criarUsuarioPadrao();
            Usuario usuario2 = criarUsuarioPadrao();
            usuario2.setEmail("aline@email.com");

            List<Usuario> usuarios = List.of(usuario1, usuario2);
            Mockito.when(usuarioRepository.findAll()).thenReturn(usuarios);

            // When
            List<UsuarioListarDto> encontrados = usuarioService.listarTodos();

            // Then
            Assertions.assertEquals(2, encontrados.size());
            Assertions.assertEquals("cardoso@email.com", encontrados.get(0).getEmail());
            Assertions.assertEquals("aline@email.com", encontrados.get(1).getEmail());
            Mockito.verify(usuarioRepository, Mockito.times(1)).findAll();
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando não houver usuários cadastrados")
        void deveListarTodosQuandoNaoHouverUsuariosCadastrados() {
            // Given
            Mockito.when(usuarioRepository.findAll()).thenReturn(new ArrayList<>());

            // When
            List<UsuarioListarDto> encontrados = usuarioService.listarTodos();

            // Then
            Assertions.assertTrue(encontrados.isEmpty());
            Mockito.verify(usuarioRepository, Mockito.times(1)).findAll();
        }
    }
}