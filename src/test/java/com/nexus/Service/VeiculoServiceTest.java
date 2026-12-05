package com.nexus.Service;

import com.nexus.Entity.Cliente;
import com.nexus.Entity.Veiculo;
import com.nexus.Exceptions.ClienteNaoExiste;
import com.nexus.Exceptions.VeiculoDuplicado;
import com.nexus.Exceptions.VeiculoNaoEncontrado;
import com.nexus.Repository.ClienteRepository;
import com.nexus.Repository.VeiculoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class VeiculoServiceTest {

    @Mock
    private VeiculoRepository veiculoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private VeiculoService veiculoService;

    private Cliente criarClientePadrao(Integer id) {
        Cliente cliente = new Cliente();
        cliente.setId(id);
        return cliente;
    }

    private Veiculo criarVeiculoPadrao(Integer id, Cliente cliente) {
        Veiculo veiculo = new Veiculo();
        veiculo.setId(id);
        veiculo.setPlaca("ABC1D23");
        veiculo.setKm(50000);
        veiculo.setCliente(cliente);
        return veiculo;
    }

    @Nested
    @DisplayName("Testes de listar todos os veículos")
    class ListarTodosTestes {

        @Test
        @DisplayName("Deve retornar com sucesso todos os veículos quando houver algum cadastrado")
        void deveListarTodosQuandoHouverVeiculosCadastrados() {
            // Given
            Cliente cliente = criarClientePadrao(1);
            Veiculo veiculo1 = criarVeiculoPadrao(1, cliente);
            Veiculo veiculo2 = criarVeiculoPadrao(2, cliente);
            veiculo2.setPlaca("XYZ9W87");

            List<Veiculo> veiculoList = List.of(veiculo1, veiculo2);

            // When
            Mockito.when(veiculoRepository.findAll()).thenReturn(veiculoList);
            List<Veiculo> encontrados = veiculoService.listar();

            // Then
            Assertions.assertEquals(veiculoList, encontrados);
            Mockito.verify(veiculoRepository, Mockito.times(1)).findAll();
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando não houver nenhum veículo cadastrado")
        void deveListarTodosQuandoNAOHouverVeiculosCadastrados() {
            // Given
            List<Veiculo> veiculoList = new ArrayList<>();

            // When
            Mockito.when(veiculoRepository.findAll()).thenReturn(veiculoList);
            List<Veiculo> encontrados = veiculoService.listar();

            // Then
            Assertions.assertTrue(encontrados.isEmpty());
            Mockito.verify(veiculoRepository, Mockito.times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("Testes de buscar um veículo específico por ID")
    class BuscarPorIdTestes {

        @Test
        @DisplayName("Deve retornar com sucesso um veículo específico")
        void deveRetornarVeiculoComSucesso() {
            // Given
            Integer veiculoId = 1;
            Cliente cliente = criarClientePadrao(1);
            Veiculo veiculo = criarVeiculoPadrao(veiculoId, cliente);

            // When
            Mockito.when(veiculoRepository.findById(veiculoId)).thenReturn(Optional.of(veiculo));
            Veiculo veiculoEncontrado = veiculoService.buscarPorId(veiculoId);

            // Then
            Assertions.assertEquals(veiculo, veiculoEncontrado);
            Mockito.verify(veiculoRepository, Mockito.times(1)).findById(veiculoId);
        }

        @Test
        @DisplayName("Deve lançar exception quando id não existir")
        void deveLancarExceptionQuandoIdNotFound() {
            // Given
            Integer veiculoId = 1;

            // When
            Mockito.when(veiculoRepository.findById(veiculoId)).thenReturn(Optional.empty());

            // Then
            Assertions.assertThrows(VeiculoNaoEncontrado.class, () -> veiculoService.buscarPorId(veiculoId));
        }
    }

    @Nested
    @DisplayName("Testes do cadastro do veículo")
    class CadastrarVeiculoTestes {

        @Test
        @DisplayName("Deve cadastrar um veículo com sucesso")
        void deveCadastrarComSucessoOVeiculo() {
            // Given
            Integer clienteId = 1;
            Cliente cliente = criarClientePadrao(clienteId);
            Veiculo veiculo = criarVeiculoPadrao(1, null);

            // When
            Mockito.when(clienteRepository.findById(clienteId)).thenReturn(Optional.of(cliente));
            Mockito.when(veiculoRepository.existsByPlacaAndCliente(veiculo.getPlaca(), cliente)).thenReturn(false);
            Mockito.when(veiculoRepository.save(veiculo)).thenReturn(veiculo);

            Veiculo veiculoSalvo = veiculoService.cadastrar(veiculo, clienteId);

            // Then
            Assertions.assertEquals(veiculo, veiculoSalvo);
            Assertions.assertEquals(cliente, veiculoSalvo.getCliente());
            Mockito.verify(veiculoRepository, Mockito.times(1)).save(veiculo);
        }

        @Test
        @DisplayName("Deve lançar exception quando o cliente não existir")
        void deveLancarExceptionQuandoClienteNaoExistir() {
            // Given
            Integer clienteId = 99;
            Veiculo veiculo = criarVeiculoPadrao(1, null);

            // When
            Mockito.when(clienteRepository.findById(clienteId)).thenReturn(Optional.empty());

            // Then
            Assertions.assertThrows(ClienteNaoExiste.class, () -> veiculoService.cadastrar(veiculo, clienteId));
            Mockito.verify(veiculoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve lançar exception quando a placa já estiver cadastrada para o mesmo cliente")
        void deveLancarExceptionQuandoVeiculoDuplicado() {
            // Given
            Integer clienteId = 1;
            Cliente cliente = criarClientePadrao(clienteId);
            Veiculo veiculo = criarVeiculoPadrao(1, null);

            // When
            Mockito.when(clienteRepository.findById(clienteId)).thenReturn(Optional.of(cliente));
            Mockito.when(veiculoRepository.existsByPlacaAndCliente(veiculo.getPlaca(), cliente)).thenReturn(true);

            // Then
            Assertions.assertThrows(VeiculoDuplicado.class, () -> veiculoService.cadastrar(veiculo, clienteId));
            Mockito.verify(veiculoRepository, Mockito.never()).save(Mockito.any());
        }
    }

    @Nested
    @DisplayName("Testes de atualização do veículo")
    class AtualizarVeiculoTestes {

        @Test
        @DisplayName("Deve atualizar um veículo com sucesso")
        void deveAtualizarVeiculoComSucesso() {
            // Given
            Integer veiculoId = 1;
            Integer clienteId = 1;
            Cliente cliente = criarClientePadrao(clienteId);
            Veiculo veiculoAtualizar = criarVeiculoPadrao(null, null);
            veiculoAtualizar.setPlaca("NEW1A23");
            veiculoAtualizar.setKm(65000);

            // When
            Mockito.when(clienteRepository.findById(clienteId)).thenReturn(Optional.of(cliente));
            Mockito.when(veiculoRepository.existsById(veiculoId)).thenReturn(true);
            Mockito.when(veiculoRepository.existsByPlacaAndClienteAndIdNot(veiculoAtualizar.getPlaca(), cliente, veiculoId)).thenReturn(false);
            Mockito.when(veiculoRepository.save(veiculoAtualizar)).thenReturn(veiculoAtualizar);

            Veiculo resultado = veiculoService.atualizar(veiculoAtualizar, veiculoId, clienteId);

            // Then
            Assertions.assertEquals(veiculoId, resultado.getId());
            Assertions.assertEquals(cliente, resultado.getCliente());
            Assertions.assertEquals("NEW1A23", resultado.getPlaca());
            Mockito.verify(veiculoRepository, Mockito.times(1)).save(veiculoAtualizar);
        }

        @Test
        @DisplayName("Deve lançar exception quando o cliente não existir ao atualizar")
        void deveLancarExceptionQuandoClienteNaoExistirAoAtualizar() {
            // Given
            Integer veiculoId = 1;
            Integer clienteId = 99;
            Veiculo veiculoAtualizar = criarVeiculoPadrao(veiculoId, null);

            // When
            Mockito.when(clienteRepository.findById(clienteId)).thenReturn(Optional.empty());

            // Then
            Assertions.assertThrows(ClienteNaoExiste.class,
                    () -> veiculoService.atualizar(veiculoAtualizar, veiculoId, clienteId));
            Mockito.verify(veiculoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve lançar exception quando o veículo não existir ao atualizar")
        void deveLancarExceptionQuandoVeiculoNaoExistirAoAtualizar() {
            // Given
            Integer veiculoId = 99;
            Integer clienteId = 1;
            Cliente cliente = criarClientePadrao(clienteId);
            Veiculo veiculoAtualizar = criarVeiculoPadrao(veiculoId, null);

            // When
            Mockito.when(clienteRepository.findById(clienteId)).thenReturn(Optional.of(cliente));
            Mockito.when(veiculoRepository.existsById(veiculoId)).thenReturn(false);

            // Then
            Assertions.assertThrows(VeiculoNaoEncontrado.class,
                    () -> veiculoService.atualizar(veiculoAtualizar, veiculoId, clienteId));
            Mockito.verify(veiculoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve lançar exception quando já existir outro veículo com a mesma placa para o cliente")
        void deveLancarExceptionQuandoVeiculoDuplicadoAoAtualizar() {
            // Given
            Integer veiculoId = 1;
            Integer clienteId = 1;
            Cliente cliente = criarClientePadrao(clienteId);
            Veiculo veiculoAtualizar = criarVeiculoPadrao(veiculoId, null);

            // When
            Mockito.when(clienteRepository.findById(clienteId)).thenReturn(Optional.of(cliente));
            Mockito.when(veiculoRepository.existsById(veiculoId)).thenReturn(true);
            Mockito.when(veiculoRepository.existsByPlacaAndClienteAndIdNot(veiculoAtualizar.getPlaca(), cliente, veiculoId)).thenReturn(true);

            // Then
            Assertions.assertThrows(VeiculoDuplicado.class,
                    () -> veiculoService.atualizar(veiculoAtualizar, veiculoId, clienteId));
            Mockito.verify(veiculoRepository, Mockito.never()).save(Mockito.any());
        }
    }

    @Nested
    @DisplayName("Testes de atualização de quilometragem do veículo")
    class AtualizarKmTestes {

        @Test
        @DisplayName("Deve atualizar a quilometragem do veículo com sucesso")
        void deveAtualizarKmComSucesso() {
            // Given
            Integer veiculoId = 1;
            Integer novaKm = 75000;
            Cliente cliente = criarClientePadrao(1);
            Veiculo veiculo = criarVeiculoPadrao(veiculoId, cliente);

            // When
            Mockito.when(veiculoRepository.findById(veiculoId)).thenReturn(Optional.of(veiculo));
            Mockito.when(veiculoRepository.save(veiculo)).thenReturn(veiculo);

            Veiculo resultado = veiculoService.AtualizarKm(veiculoId, novaKm);

            // Then
            Assertions.assertEquals(novaKm, resultado.getKm());
            Mockito.verify(veiculoRepository, Mockito.times(1)).save(veiculo);
        }

        @Test
        @DisplayName("Deve lançar exception quando o veículo não existir ao atualizar quilometragem")
        void deveLancarExceptionQuandoVeiculoNaoExistirAoAtualizarKm() {
            // Given
            Integer veiculoId = 99;
            Integer novaKm = 75000;

            // When
            Mockito.when(veiculoRepository.findById(veiculoId)).thenReturn(Optional.empty());

            // Then
            Assertions.assertThrows(VeiculoNaoEncontrado.class, () -> veiculoService.AtualizarKm(veiculoId, novaKm));
            Mockito.verify(veiculoRepository, Mockito.never()).save(Mockito.any());
        }
    }

}