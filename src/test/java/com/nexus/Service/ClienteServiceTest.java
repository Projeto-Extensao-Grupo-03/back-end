package com.nexus.Service;

import com.nexus.DTO.ClienteRequest;
import com.nexus.DTO.ClienteResponse;
import com.nexus.Entity.Cliente;
import com.nexus.Exceptions.ClienteJaCadastrado;
import com.nexus.Exceptions.ClienteNaoExiste;
import com.nexus.Repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    private Cliente cliente;
    private ClienteRequest request;

    @BeforeEach
    void configurarDados() {
        cliente = criarCliente(1, "Cardoso", "52998224725", "cardoso@email.com");
        request = criarRequest("Aline", "12345678909", "aline@email.com");
    }

    @Nested
    @DisplayName("Busca de cliente")
    class ProcurarTestes {

        @Test
        @DisplayName("Deve retornar os dados do cliente encontrado")
        void deveProcurarComSucesso() {
            when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente));

            ClienteResponse response = clienteService.procurar(1);

            assertClienteResponse(response, cliente);
            verify(clienteRepository).findById(1);
        }

        @Test
        @DisplayName("Deve lançar exceção quando o cliente não existir")
        void deveFalharAoProcurarClienteInexistente() {
            when(clienteRepository.findById(1)).thenReturn(Optional.empty());

            assertThrows(ClienteNaoExiste.class, () -> clienteService.procurar(1));
        }
    }

    @Nested
    @DisplayName("Cadastro de cliente")
    class CadastrarTestes {

        @Test
        @DisplayName("Deve cadastrar o cliente e retornar seus dados")
        void deveCadastrarComSucesso() {
            when(clienteRepository.existsByEmailOrCpf(request.getEmail(), request.getCpf())).thenReturn(false);

            ClienteResponse response = clienteService.cadastrar(request);

            assertClienteResponse(response, request);
            ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
            verify(clienteRepository).save(captor.capture());
            assertCliente(captor.getValue(), request);
        }

        @Test
        @DisplayName("Deve impedir cadastro com e-mail ou CPF já utilizados")
        void deveFalharQuandoClienteJaCadastrado() {
            when(clienteRepository.existsByEmailOrCpf(request.getEmail(), request.getCpf())).thenReturn(true);

            assertThrows(ClienteJaCadastrado.class, () -> clienteService.cadastrar(request));
            verify(clienteRepository, never()).save(any(Cliente.class));
        }
    }

    @Nested
    @DisplayName("Listagem de clientes")
    class ListarTestes {

        @Test
        @DisplayName("Deve retornar todos os clientes convertidos para response")
        void deveListarClientes() {
            Cliente segundoCliente = criarCliente(2, "Aline", "12345678909", "aline@email.com");
            when(clienteRepository.findAll()).thenReturn(List.of(cliente, segundoCliente));

            List<ClienteResponse> responses = clienteService.listar();

            assertEquals(2, responses.size());
            assertClienteResponse(responses.get(0), cliente);
            assertClienteResponse(responses.get(1), segundoCliente);
            verify(clienteRepository).findAll();
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando não houver clientes")
        void deveListarListaVazia() {
            when(clienteRepository.findAll()).thenReturn(List.of());

            assertTrue(clienteService.listar().isEmpty());
        }
    }

    @Nested
    @DisplayName("Atualização de cliente")
    class AtualizarTestes {

        @Test
        @DisplayName("Deve atualizar o cliente mantendo o id informado")
        void deveAtualizarComSucesso() {
            when(clienteRepository.existsById(1)).thenReturn(true);

            ClienteResponse response = clienteService.att(1, request);

            assertClienteResponse(response, request);
            ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
            verify(clienteRepository).save(captor.capture());
            assertEquals(1, captor.getValue().getId());
            assertCliente(captor.getValue(), request);
        }

        @Test
        @DisplayName("Deve lançar exceção ao atualizar cliente inexistente")
        void deveFalharAoAtualizarClienteInexistente() {
            when(clienteRepository.existsById(1)).thenReturn(false);

            assertThrows(ClienteNaoExiste.class, () -> clienteService.att(1, request));
            verify(clienteRepository, never()).save(any(Cliente.class));
        }
    }

    @Nested
    @DisplayName("Exclusão de cliente")
    class DeletarTestes {

        @Test
        @DisplayName("Deve excluir o cliente existente")
        void deveDeletarComSucesso() {
            when(clienteRepository.existsById(1)).thenReturn(true);

            clienteService.deletar(1);

            verify(clienteRepository).deleteById(1);
        }

        @Test
        @DisplayName("Deve lançar exceção ao excluir cliente inexistente")
        void deveFalharAoDeletarClienteInexistente() {
            when(clienteRepository.existsById(1)).thenReturn(false);

            assertThrows(ClienteNaoExiste.class, () -> clienteService.deletar(1));
            verify(clienteRepository, never()).deleteById(anyInt());
        }
    }

    private Cliente criarCliente(Integer id, String nome, String cpf, String email) {
        return new Cliente(id, nome, cpf, LocalDate.of(1995, 5, 20), email, 11969735742L);
    }

    private ClienteRequest criarRequest(String nome, String cpf, String email) {
        return new ClienteRequest(nome, cpf, LocalDate.of(2000, 3, 15), email, 11988887777L);
    }

    private void assertClienteResponse(ClienteResponse response, Cliente esperado) {
        assertEquals(esperado.getNome(), response.getNome());
        assertEquals(esperado.getCpf(), response.getCpf());
        assertEquals(esperado.getDataNascimento(), response.getDataNascimento());
        assertEquals(esperado.getEmail(), response.getEmail());
        assertEquals(esperado.getNumeroTelefone(), response.getNumeroTelefone());
    }

    private void assertClienteResponse(ClienteResponse response, ClienteRequest esperado) {
        assertEquals(esperado.getNome(), response.getNome());
        assertEquals(esperado.getCpf(), response.getCpf());
        assertEquals(esperado.getDataNascimento(), response.getDataNascimento());
        assertEquals(esperado.getEmail(), response.getEmail());
        assertEquals(esperado.getNumeroTelefone(), response.getNumeroTelefone());
    }

    private void assertCliente(Cliente cliente, ClienteRequest esperado) {
        assertEquals(esperado.getNome(), cliente.getNome());
        assertEquals(esperado.getCpf(), cliente.getCpf());
        assertEquals(esperado.getDataNascimento(), cliente.getDataNascimento());
        assertEquals(esperado.getEmail(), cliente.getEmail());
        assertEquals(esperado.getNumeroTelefone(), cliente.getNumeroTelefone());
    }
}
