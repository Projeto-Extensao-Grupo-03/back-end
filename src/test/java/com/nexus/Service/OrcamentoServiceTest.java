package com.nexus.Service;

import com.nexus.Entity.CheckIn;
import com.nexus.Entity.Cliente;
import com.nexus.Entity.ItemCheckIn;
import com.nexus.Entity.ItemOrcamento;
import com.nexus.Entity.Orcamento;
import com.nexus.Entity.StatusOrcamento;
import com.nexus.Entity.Veiculo;
import com.nexus.Exceptions.CheckInNaoEncontrado;
import com.nexus.Exceptions.OrcamentoInvalido;
import com.nexus.Exceptions.OrcamentoJaCadastrado;
import com.nexus.Exceptions.OrcamentoNaoEncontrado;
import com.nexus.Exceptions.OrcamentoNaoPodeSerAlterado;
import com.nexus.Repository.CheckInRepository;
import com.nexus.Repository.ClienteRepository;
import com.nexus.Repository.ItemCheckInRepository;
import com.nexus.Repository.ItemOrcamentoRepository;
import com.nexus.Repository.OrcamentoRepository;
import com.nexus.Repository.VeiculoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrcamentoServiceTest {

    @Mock
    private OrcamentoRepository orcamentoRepository;
    @Mock
    private ItemOrcamentoRepository itemOrcamentoRepository;
    @Mock
    private CheckInRepository checkInRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private VeiculoRepository veiculoRepository;
    @Mock
    private ItemCheckInRepository itemCheckInRepository;

    @InjectMocks
    private OrcamentoService orcamentoService;

    private Cliente cliente;
    private Veiculo veiculo;
    private CheckIn checkIn;

    @BeforeEach
    void configurarDados() {
        cliente = new Cliente();
        cliente.setId(10);
        cliente.setCpf("529.982.247-25");

        veiculo = new Veiculo();
        veiculo.setId(20);
        veiculo.setPlaca("ABC-1234");
        veiculo.setCliente(cliente);

        checkIn = new CheckIn();
        checkIn.setId(30);
        checkIn.setCpfCliente("52998224725");
        checkIn.setPlacaVeiculo("abc 1234");
    }

    @Nested
    @DisplayName("Busca de orçamento")
    class BuscarTestes {

        @Test
        @DisplayName("Deve retornar o orçamento encontrado pelo id")
        void deveBuscarPorId() {
            Orcamento esperado = criarOrcamento(1, StatusOrcamento.PENDENTE);
            when(orcamentoRepository.findById(1)).thenReturn(Optional.of(esperado));

            Orcamento encontrado = orcamentoService.buscarPorId(1);

            assertSame(esperado, encontrado);
            verify(orcamentoRepository).findById(1);
        }

        @Test
        @DisplayName("Deve lançar exceção quando o orçamento não existir")
        void deveFalharAoBuscarIdInexistente() {
            when(orcamentoRepository.findById(1)).thenReturn(Optional.empty());

            assertThrows(OrcamentoNaoEncontrado.class, () -> orcamentoService.buscarPorId(1));
        }

        @Test
        @DisplayName("Deve buscar os itens após confirmar que o orçamento existe")
        void deveBuscarItensDoOrcamento() {
            when(orcamentoRepository.findById(1)).thenReturn(Optional.of(criarOrcamento(1, StatusOrcamento.PENDENTE)));
            List<ItemOrcamento> itens = List.of(criarItem("Troca de óleo", 1, 50.0));
            when(itemOrcamentoRepository.findByOrcamento_IdOrderByIdAsc(1)).thenReturn(itens);

            assertSame(itens, orcamentoService.buscarItens(1));
            verify(itemOrcamentoRepository).findByOrcamento_IdOrderByIdAsc(1);
        }

        @Test
        @DisplayName("Não deve buscar itens quando o orçamento não existir")
        void deveFalharAoBuscarItensDeOrcamentoInexistente() {
            when(orcamentoRepository.findById(1)).thenReturn(Optional.empty());

            assertThrows(OrcamentoNaoEncontrado.class, () -> orcamentoService.buscarItens(1));
            verifyNoInteractions(itemOrcamentoRepository);
        }

        @Test
        @DisplayName("Deve listar todos os orçamentos")
        void deveListarOrcamentos() {
            List<Orcamento> orcamentos = List.of(criarOrcamento(1, StatusOrcamento.PENDENTE));
            when(orcamentoRepository.findAll()).thenReturn(orcamentos);

            assertSame(orcamentos, orcamentoService.listar());
        }
    }

    @Nested
    @DisplayName("Cadastro de orçamento")
    class CadastrarTestes {

        @Test
        @DisplayName("Deve cadastrar orçamento, validar itens e calcular valores com duas casas decimais")
        void deveCadastrarComSucesso() {
            ItemCheckIn itemOrigem = new ItemCheckIn();
            itemOrigem.setId(40);
            itemOrigem.setCheckIn(checkIn);
            itemOrigem.setTemProblema(true);

            ItemOrcamento item1 = criarItem("Serviço", 3, 3.333);
            item1.setItemCheckIn(new ItemCheckIn());
            item1.getItemCheckIn().setId(40);
            ItemOrcamento item2 = criarItem("Peça", 2, 4.0);
            List<ItemOrcamento> itens = new ArrayList<>(List.of(item1, item2));

            when(checkInRepository.findById(30)).thenReturn(Optional.of(checkIn));
            when(orcamentoRepository.existsByCheckIn_Id(30)).thenReturn(false);
            when(clienteRepository.findById(10)).thenReturn(Optional.of(cliente));
            when(veiculoRepository.findById(20)).thenReturn(Optional.of(veiculo));
            when(itemCheckInRepository.findById(40)).thenReturn(Optional.of(itemOrigem));
            when(orcamentoRepository.save(any(Orcamento.class))).thenAnswer(invocacao -> {
                Orcamento salvo = invocacao.getArgument(0);
                salvo.setId(50);
                return salvo;
            });

            Orcamento salvo = orcamentoService.cadastrar(30, 10, 20, itens);

            assertEquals(18.0, salvo.getTotal());
            assertEquals(StatusOrcamento.PENDENTE, salvo.getStatus());
            assertNotNull(salvo.getDataCriacao());
            assertEquals(checkIn, salvo.getCheckIn());
            assertEquals(cliente, salvo.getCliente());
            assertEquals(veiculo, salvo.getVeiculo());
            assertEquals(10.0, item1.getPrecoFinal());
            assertEquals(8.0, item2.getPrecoFinal());
            assertSame(itemOrigem, item1.getItemCheckIn());
            assertSame(salvo, item1.getOrcamento());
            assertSame(salvo, item2.getOrcamento());
            verify(itemOrcamentoRepository).saveAll(itens);
        }

        @Test
        @DisplayName("Deve lançar exceção quando o check-in não existir")
        void deveFalharQuandoCheckInNaoExiste() {
            when(checkInRepository.findById(30)).thenReturn(Optional.empty());

            assertThrows(CheckInNaoEncontrado.class,
                    () -> orcamentoService.cadastrar(30, 10, 20, List.of()));
            verifyNoInteractions(clienteRepository, veiculoRepository, itemOrcamentoRepository);
        }

        @Test
        @DisplayName("Deve impedir mais de um orçamento para o mesmo check-in")
        void deveFalharQuandoCheckInJaPossuiOrcamento() {
            when(checkInRepository.findById(30)).thenReturn(Optional.of(checkIn));
            when(orcamentoRepository.existsByCheckIn_Id(30)).thenReturn(true);

            assertThrows(OrcamentoJaCadastrado.class,
                    () -> orcamentoService.cadastrar(30, 10, 20, List.of()));
            verifyNoInteractions(clienteRepository, veiculoRepository, itemOrcamentoRepository);
        }

        @Test
        @DisplayName("Deve lançar exceção quando o cliente não existir")
        void deveFalharQuandoClienteNaoExiste() {
            prepararCheckInSemOrcamento();
            when(clienteRepository.findById(10)).thenReturn(Optional.empty());

            assertThrows(OrcamentoInvalido.class,
                    () -> orcamentoService.cadastrar(30, 10, 20, List.of()));
        }

        @Test
        @DisplayName("Deve lançar exceção quando o veículo não existir")
        void deveFalharQuandoVeiculoNaoExiste() {
            prepararCheckInSemOrcamento();
            when(clienteRepository.findById(10)).thenReturn(Optional.of(cliente));
            when(veiculoRepository.findById(20)).thenReturn(Optional.empty());

            assertThrows(OrcamentoInvalido.class,
                    () -> orcamentoService.cadastrar(30, 10, 20, List.of()));
        }

        @Test
        @DisplayName("Deve rejeitar veículo que pertence a outro cliente")
        void deveFalharQuandoVeiculoPertenceAOutroCliente() {
            Cliente outroCliente = new Cliente();
            outroCliente.setId(11);
            Veiculo outroVeiculo = new Veiculo();
            outroVeiculo.setId(20);
            outroVeiculo.setPlaca("ABC-1234");
            outroVeiculo.setCliente(outroCliente);
            prepararCheckInSemOrcamento();
            when(clienteRepository.findById(10)).thenReturn(Optional.of(cliente));
            when(veiculoRepository.findById(20)).thenReturn(Optional.of(outroVeiculo));

            assertThrows(OrcamentoInvalido.class,
                    () -> orcamentoService.cadastrar(30, 10, 20, List.of()));
        }

        @Test
        @DisplayName("Deve rejeitar CPF de cliente diferente do CPF informado no check-in")
        void deveFalharQuandoCpfNaoCorresponde() {
            checkIn.setCpfCliente("11111111111");
            prepararCadastroValido();

            assertThrows(OrcamentoInvalido.class,
                    () -> orcamentoService.cadastrar(30, 10, 20, List.of()));
        }

        @Test
        @DisplayName("Deve rejeitar placa de veículo diferente da placa informada no check-in")
        void deveFalharQuandoPlacaNaoCorresponde() {
            checkIn.setPlacaVeiculo("ZZZ-9999");
            prepararCadastroValido();

            assertThrows(OrcamentoInvalido.class,
                    () -> orcamentoService.cadastrar(30, 10, 20, List.of()));
        }

        @Test
        @DisplayName("Deve rejeitar item de check-in que não existe")
        void deveFalharQuandoItemDeCheckInNaoExiste() {
            ItemOrcamento item = criarItem("Serviço", 1, 10.0);
            ItemCheckIn referencia = new ItemCheckIn();
            referencia.setId(40);
            item.setItemCheckIn(referencia);
            prepararCadastroValido();
            when(itemCheckInRepository.findById(40)).thenReturn(Optional.empty());

            assertThrows(OrcamentoInvalido.class,
                    () -> orcamentoService.cadastrar(30, 10, 20, List.of(item)));
        }

        @Test
        @DisplayName("Deve rejeitar item de check-in pertencente a outro check-in")
        void deveFalharQuandoItemPertenceAOutroCheckIn() {
            CheckIn outroCheckIn = new CheckIn();
            outroCheckIn.setId(31);
            ItemCheckIn origem = criarItemDeCheckIn(40, outroCheckIn, true);
            ItemOrcamento item = criarItemComReferencia(40);
            prepararCadastroValido();
            when(itemCheckInRepository.findById(40)).thenReturn(Optional.of(origem));

            assertThrows(OrcamentoInvalido.class,
                    () -> orcamentoService.cadastrar(30, 10, 20, List.of(item)));
        }

        @Test
        @DisplayName("Deve rejeitar item de check-in sem problema marcado")
        void deveFalharQuandoItemNaoEstaMarcadoComoProblema() {
            ItemCheckIn origem = criarItemDeCheckIn(40, checkIn, false);
            ItemOrcamento item = criarItemComReferencia(40);
            prepararCadastroValido();
            when(itemCheckInRepository.findById(40)).thenReturn(Optional.of(origem));

            assertThrows(OrcamentoInvalido.class,
                    () -> orcamentoService.cadastrar(30, 10, 20, List.of(item)));
        }

        private void prepararCheckInSemOrcamento() {
            when(checkInRepository.findById(30)).thenReturn(Optional.of(checkIn));
            when(orcamentoRepository.existsByCheckIn_Id(30)).thenReturn(false);
        }

        private void prepararCadastroValido() {
            prepararCheckInSemOrcamento();
            when(clienteRepository.findById(10)).thenReturn(Optional.of(cliente));
            when(veiculoRepository.findById(20)).thenReturn(Optional.of(veiculo));
        }
    }

    @Nested
    @DisplayName("Atualização de orçamento")
    class AtualizarTestes {

        @Test
        @DisplayName("Deve substituir os itens e recalcular o total do orçamento pendente")
        void deveAtualizarOrcamentoPendente() {
            Orcamento existente = criarOrcamento(1, StatusOrcamento.PENDENTE);
            ItemOrcamento antigo = criarItem("Antigo", 1, 5.0);
            ItemOrcamento novo = criarItem("Novo", 2, 12.345);
            List<ItemOrcamento> novosItens = new ArrayList<>(List.of(novo));
            when(orcamentoRepository.findById(1)).thenReturn(Optional.of(existente));
            when(itemOrcamentoRepository.findByOrcamento_IdOrderByIdAsc(1)).thenReturn(List.of(antigo));
            when(orcamentoRepository.save(existente)).thenReturn(existente);

            Orcamento atualizado = orcamentoService.atualizar(1, 30, 10, 20, novosItens);

            assertSame(existente, atualizado);
            assertEquals(24.69, atualizado.getTotal());
            assertEquals(24.69, novo.getPrecoFinal());
            assertSame(existente, novo.getOrcamento());
            verify(itemOrcamentoRepository).deleteAll(List.of(antigo));
            verify(itemOrcamentoRepository).saveAll(novosItens);
        }

        @Test
        @DisplayName("Deve impedir edição quando o orçamento não estiver pendente")
        void deveFalharAoEditarOrcamentoNaoPendente() {
            Orcamento existente = criarOrcamento(1, StatusOrcamento.EM_ANDAMENTO);
            when(orcamentoRepository.findById(1)).thenReturn(Optional.of(existente));

            assertThrows(OrcamentoNaoPodeSerAlterado.class,
                    () -> orcamentoService.atualizar(1, 30, 10, 20, List.of()));
            verifyNoInteractions(itemOrcamentoRepository);
        }

        @Test
        @DisplayName("Deve impedir alteração do check-in, cliente ou veículo associados")
        void deveFalharAoTrocarAssociacoes() {
            Orcamento existente = criarOrcamento(1, StatusOrcamento.PENDENTE);
            when(orcamentoRepository.findById(1)).thenReturn(Optional.of(existente));

            assertThrows(OrcamentoInvalido.class,
                    () -> orcamentoService.atualizar(1, 31, 10, 20, List.of()));
            verifyNoInteractions(itemOrcamentoRepository);
        }

        @Test
        @DisplayName("Deve propagar exceção quando o orçamento não existir")
        void deveFalharAoAtualizarOrcamentoInexistente() {
            when(orcamentoRepository.findById(1)).thenReturn(Optional.empty());

            assertThrows(OrcamentoNaoEncontrado.class,
                    () -> orcamentoService.atualizar(1, 30, 10, 20, List.of()));
        }
    }

    @Nested
    @DisplayName("Atualização de status")
    class AtualizarStatusTestes {

        @Test
        @DisplayName("Deve avançar o status de pendente para em andamento")
        void deveAvancarParaEmAndamento() {
            Orcamento existente = criarOrcamento(1, StatusOrcamento.PENDENTE);
            when(orcamentoRepository.findById(1)).thenReturn(Optional.of(existente));
            when(orcamentoRepository.save(existente)).thenReturn(existente);

            Orcamento atualizado = orcamentoService.atualizarStatus(1, StatusOrcamento.EM_ANDAMENTO);

            assertEquals(StatusOrcamento.EM_ANDAMENTO, atualizado.getStatus());
            verify(orcamentoRepository).save(existente);
        }

        @Test
        @DisplayName("Deve avançar de em andamento para finalizado e depois para entregue")
        void deveAvancarAteEntregue() {
            Orcamento emAndamento = criarOrcamento(1, StatusOrcamento.EM_ANDAMENTO);
            Orcamento finalizado = criarOrcamento(1, StatusOrcamento.FINALIZADO);
            when(orcamentoRepository.findById(1)).thenReturn(Optional.of(emAndamento), Optional.of(finalizado));
            when(orcamentoRepository.save(emAndamento)).thenReturn(emAndamento);
            when(orcamentoRepository.save(finalizado)).thenReturn(finalizado);

            assertEquals(StatusOrcamento.FINALIZADO,
                    orcamentoService.atualizarStatus(1, StatusOrcamento.FINALIZADO).getStatus());
            assertEquals(StatusOrcamento.ENTREGUE,
                    orcamentoService.atualizarStatus(1, StatusOrcamento.ENTREGUE).getStatus());
        }

        @Test
        @DisplayName("Deve permitir cancelamento de orçamento pendente ou em andamento")
        void deveCancelarOrcamentoAtivo() {
            Orcamento pendente = criarOrcamento(1, StatusOrcamento.PENDENTE);
            Orcamento emAndamento = criarOrcamento(1, StatusOrcamento.EM_ANDAMENTO);
            when(orcamentoRepository.findById(1)).thenReturn(Optional.of(pendente), Optional.of(emAndamento));
            when(orcamentoRepository.save(pendente)).thenReturn(pendente);
            when(orcamentoRepository.save(emAndamento)).thenReturn(emAndamento);

            assertEquals(StatusOrcamento.CANCELADO,
                    orcamentoService.atualizarStatus(1, StatusOrcamento.CANCELADO).getStatus());
            assertEquals(StatusOrcamento.CANCELADO,
                    orcamentoService.atualizarStatus(1, StatusOrcamento.CANCELADO).getStatus());
        }

        @Test
        @DisplayName("Deve rejeitar transição de status não permitida")
        void deveFalharEmTransicaoInvalida() {
            Orcamento existente = criarOrcamento(1, StatusOrcamento.PENDENTE);
            when(orcamentoRepository.findById(1)).thenReturn(Optional.of(existente));

            assertThrows(OrcamentoInvalido.class,
                    () -> orcamentoService.atualizarStatus(1, StatusOrcamento.ENTREGUE));
            verify(orcamentoRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve lançar exceção ao atualizar status de orçamento inexistente")
        void deveFalharAoAtualizarStatusDeOrcamentoInexistente() {
            when(orcamentoRepository.findById(1)).thenReturn(Optional.empty());

            assertThrows(OrcamentoNaoEncontrado.class,
                    () -> orcamentoService.atualizarStatus(1, StatusOrcamento.EM_ANDAMENTO));
        }
    }

    private Orcamento criarOrcamento(Integer id, StatusOrcamento status) {
        Orcamento orcamento = new Orcamento();
        orcamento.setId(id);
        orcamento.setCheckIn(checkIn);
        orcamento.setCliente(cliente);
        orcamento.setVeiculo(veiculo);
        orcamento.setStatus(status);
        orcamento.setDataCriacao(LocalDateTime.now());
        orcamento.setTotal(0.0);
        return orcamento;
    }

    private ItemOrcamento criarItem(String descricao, Integer quantidade, Double precoUnitario) {
        ItemOrcamento item = new ItemOrcamento();
        item.setDescricao(descricao);
        item.setQuantidade(quantidade);
        item.setPrecoUnitario(precoUnitario);
        return item;
    }

    private ItemOrcamento criarItemComReferencia(Integer itemCheckInId) {
        ItemOrcamento item = criarItem("Serviço", 1, 10.0);
        ItemCheckIn referencia = new ItemCheckIn();
        referencia.setId(itemCheckInId);
        item.setItemCheckIn(referencia);
        return item;
    }

    private ItemCheckIn criarItemDeCheckIn(Integer id, CheckIn checkIn, Boolean temProblema) {
        ItemCheckIn item = new ItemCheckIn();
        item.setId(id);
        item.setCheckIn(checkIn);
        item.setTemProblema(temProblema);
        return item;
    }
}
