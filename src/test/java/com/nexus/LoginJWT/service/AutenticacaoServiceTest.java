package com.nexus.LoginJWT.service;

import com.nexus.LoginJWT.dto.UsuarioDetalhesDto;
import com.nexus.LoginJWT.entity.Usuario;
import com.nexus.LoginJWT.repository.UsuarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class AutenticacaoServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private AutenticacaoService autenticacaoService;

    private Usuario criarUsuarioPadrao() {
        Usuario usuario = new Usuario();
        usuario.setEmail("cardoso@email.com");
        usuario.setSenha("senha123");
        return usuario;
    }

    @Nested
    @DisplayName("Testes de buscar usuário por username (e-mail)")
    class LoadUserByUsernameTestes {

        @Test
        @DisplayName("Deve retornar UserDetails com sucesso quando o e-mail existir")
        void deveRetornarUserDetailsComSucesso() {
            // Given
            Usuario usuario = criarUsuarioPadrao();
            String username = usuario.getEmail();

            // When
            Mockito.when(usuarioRepository.findByEmail(username)).thenReturn(Optional.of(usuario));
            UserDetails resultado = autenticacaoService.loadUserByUsername(username);

            // Then
            Assertions.assertNotNull(resultado);
            Assertions.assertInstanceOf(UsuarioDetalhesDto.class, resultado);
            Assertions.assertEquals(usuario.getEmail(), resultado.getUsername());
            Assertions.assertEquals(usuario.getSenha(), resultado.getPassword());
            Mockito.verify(usuarioRepository, Mockito.times(1)).findByEmail(username);
        }

        @Test
        @DisplayName("Deve lançar UsernameNotFoundException quando o e-mail não existir")
        void deveLancarExceptionQuandoUsuarioNaoEncontrado() {
            // Given
            String username = "inexistente@email.com";

            // When
            Mockito.when(usuarioRepository.findByEmail(username)).thenReturn(Optional.empty());

            // Then
            UsernameNotFoundException exception = Assertions.assertThrows(
                    UsernameNotFoundException.class,
                    () -> autenticacaoService.loadUserByUsername(username)
            );

            Assertions.assertEquals("usuário: inexistente@email.com não encontrado", exception.getMessage());
            Mockito.verify(usuarioRepository, Mockito.times(1)).findByEmail(username);
        }
    }
}