package com.nexus.Service;

import com.nexus.Entity.CheckIn;
import com.nexus.Entity.ItemCheckIn;
import com.nexus.Entity.Mecanico;
import com.nexus.Exceptions.CheckInNaoEncontrado;
import com.nexus.Exceptions.CheckInVinculado;
import com.nexus.Exceptions.MecanicoNaoExiste;
import com.nexus.Repository.CheckInRepository;
import com.nexus.Repository.ItemCheckInRepository;
import com.nexus.Repository.MecanicoRepositoy;
import com.nexus.Repository.OrcamentoRepository;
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
class CheckInServiceTest {

    @Mock
    private CheckInRepository checkInRepository;
    @Mock
    private ItemCheckInRepository itemCheckInRepository;
    @Mock
    private MecanicoRepositoy mecanicoRepository;
    @Mock
    private OrcamentoRepository orcamentoRepository;

    @InjectMocks
    private CheckInService checkInService;

    private CheckIn checkIn;
    private Mecanico mecanico;

    @BeforeEach
    void configurarDados() {
        checkIn = criarCheckIn(1);
        mecanico = new Mecanico();
        mecanico.setId(10);
        mecanico.setNome("Cardoso");
    }

    @Nested
    @DisplayName("Busca de check-in")
    class BuscarTestes {

        @Test
        @DisplayName("Deve retornar o check-in encontrado pelo id")
        void deveBuscarPorId() {
            when(checkInRepository.findById(1)).thenReturn(Optional.of(checkIn));

            CheckIn encontrado = checkInService.buscarPorId(1);

            assertSame(checkIn, encontrado);
            verify(checkInRepository).findById(1);
        }

        @Test
        @DisplayName("Deve lançar exceção quando o check-in não existir")
        void deveFalharAoBuscarIdInexistente() {
            when(checkInRepository.findById(1)).thenReturn(Optional.empty());

            assertThrows(CheckInNaoEncontrado.class, () -> checkInService.buscarPorId(1));
        }

        @Test
        @DisplayName("Deve buscar os itens após confirmar que o check-in existe")
        void deveBuscarItens() {
            List<ItemCheckIn> itens = List.of(criarItem(1, true));
            when(checkInRepository.findById(1)).thenReturn(Optional.of(checkIn));
            when(itemCheckInRepository.findByCheckIn_IdOrderByNumeroItemAsc(1)).thenReturn(itens);

            assertSame(itens, checkInService.buscarItens(1));
            verify(itemCheckInRepository).findByCheckIn_IdOrderByNumeroItemAsc(1);
        }

        @Test
        @DisplayName("Não deve buscar itens quando o check-in não existir")
        void deveFalharAoBuscarItensDeCheckInInexistente() {
            when(checkInRepository.findById(1)).thenReturn(Optional.empty());

            assertThrows(CheckInNaoEncontrado.class, () -> checkInService.buscarItens(1));
            verifyNoInteractions(itemCheckInRepository);
        }

        @Test
        @DisplayName("Deve listar todos os check-ins")
        void deveListarCheckIns() {
            List<CheckIn> checkIns = List.of(checkIn);
            when(checkInRepository.findAll()).thenReturn(checkIns);

            assertSame(checkIns, checkInService.listar());
            verify(checkInRepository).findAll();
        }
    }

    @Nested
    @DisplayName("Cadastro de check-in")
    class CadastrarTestes {

        @Test
        @DisplayName("Deve cadastrar o check-in, vincular o mecânico e salvar os itens")
        void deveCadastrarComSucesso() {
            List<ItemCheckIn> itens = new ArrayList<>(List.of(criarItem(1, true), criarItem(2, false)));
            when(mecanicoRepository.findById(10)).thenReturn(Optional.of(mecanico));
            when(checkInRepository.save(checkIn)).thenReturn(checkIn);

            CheckIn salvo = checkInService.cadastrar(checkIn, 10, itens);

            assertSame(checkIn, salvo);
            assertSame(mecanico, salvo.getMecanico());
            assertNotNull(salvo.getDataInspecao());
            assertSame(salvo, itens.get(0).getCheckIn());
            assertSame(salvo, itens.get(1).getCheckIn());
            verify(checkInRepository).save(checkIn);
            verify(itemCheckInRepository).saveAll(itens);
        }

        @Test
        @DisplayName("Deve lançar exceção quando o mecânico não existir")
        void deveFalharQuandoMecanicoNaoExiste() {
            when(mecanicoRepository.findById(10)).thenReturn(Optional.empty());

            assertThrows(MecanicoNaoExiste.class,
                    () -> checkInService.cadastrar(checkIn, 10, List.of()));
            verifyNoInteractions(checkInRepository, itemCheckInRepository);
        }
    }

    @Nested
    @DisplayName("Atualização de check-in")
    class AtualizarTestes {

        @Test
        @DisplayName("Deve atualizar os dados, mecânico e itens do check-in")
        void deveAtualizarComSucesso() {
            CheckIn dados = criarCheckIn(99);
            dados.setNomeCliente("Aline");
            dados.setCpfCliente("12345678901");
            dados.setPlacaVeiculo("DEF-5678");
            dados.setModeloVeiculo("Sedan");
            dados.setKmVeiculo(50000);
            List<ItemCheckIn> itensAntigos = List.of(criarItem(1, false));
            List<ItemCheckIn> itensNovos = new ArrayList<>(List.of(criarItem(3, true)));

            when(checkInRepository.findById(1)).thenReturn(Optional.of(checkIn));
            when(orcamentoRepository.existsByCheckIn_Id(1)).thenReturn(false);
            when(mecanicoRepository.findById(10)).thenReturn(Optional.of(mecanico));
            when(itemCheckInRepository.findByCheckIn_IdOrderByNumeroItemAsc(1)).thenReturn(itensAntigos);
            when(checkInRepository.save(checkIn)).thenReturn(checkIn);

            CheckIn atualizado = checkInService.atualizar(dados, 1, 10, itensNovos);

            assertSame(checkIn, atualizado);
            assertEquals("Aline", atualizado.getNomeCliente());
            assertEquals("12345678901", atualizado.getCpfCliente());
            assertEquals("DEF-5678", atualizado.getPlacaVeiculo());
            assertEquals("Sedan", atualizado.getModeloVeiculo());
            assertEquals(50000, atualizado.getKmVeiculo());
            assertSame(mecanico, atualizado.getMecanico());
            assertSame(atualizado, itensNovos.get(0).getCheckIn());
            verify(itemCheckInRepository).deleteAll(itensAntigos);
            verify(checkInRepository).save(checkIn);
            verify(itemCheckInRepository).saveAll(itensNovos);
        }

        @Test
        @DisplayName("Deve impedir atualização quando o check-in estiver vinculado a orçamento")
        void deveFalharQuandoCheckInVinculado() {
            when(checkInRepository.findById(1)).thenReturn(Optional.of(checkIn));
            when(orcamentoRepository.existsByCheckIn_Id(1)).thenReturn(true);

            assertThrows(CheckInVinculado.class,
                    () -> checkInService.atualizar(checkIn, 1, 10, List.of()));
            verifyNoInteractions(mecanicoRepository, itemCheckInRepository);
            verify(checkInRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve lançar exceção quando o mecânico da atualização não existir")
        void deveFalharQuandoMecanicoDaAtualizacaoNaoExiste() {
            when(checkInRepository.findById(1)).thenReturn(Optional.of(checkIn));
            when(orcamentoRepository.existsByCheckIn_Id(1)).thenReturn(false);
            when(mecanicoRepository.findById(10)).thenReturn(Optional.empty());

            assertThrows(MecanicoNaoExiste.class,
                    () -> checkInService.atualizar(checkIn, 1, 10, List.of()));
            verifyNoInteractions(itemCheckInRepository);
        }

        @Test
        @DisplayName("Deve propagar exceção quando o check-in não existir")
        void deveFalharAoAtualizarCheckInInexistente() {
            when(checkInRepository.findById(1)).thenReturn(Optional.empty());

            assertThrows(CheckInNaoEncontrado.class,
                    () -> checkInService.atualizar(checkIn, 1, 10, List.of()));
            verifyNoInteractions(orcamentoRepository, mecanicoRepository, itemCheckInRepository);
        }
    }

    @Nested
    @DisplayName("Exclusão de check-in")
    class DeletarTestes {

        @Test
        @DisplayName("Deve excluir os itens e o check-in quando não houver orçamento vinculado")
        void deveDeletarComSucesso() {
            List<ItemCheckIn> itens = List.of(criarItem(1, true));
            when(checkInRepository.findById(1)).thenReturn(Optional.of(checkIn));
            when(itemCheckInRepository.findByCheckIn_IdOrderByNumeroItemAsc(1)).thenReturn(itens);
            when(orcamentoRepository.existsByCheckIn_Id(1)).thenReturn(false);

            checkInService.deletar(1);

            verify(itemCheckInRepository).deleteAll(itens);
            verify(checkInRepository).delete(checkIn);
        }

        @Test
        @DisplayName("Deve impedir exclusão quando o check-in estiver vinculado a orçamento")
        void deveFalharAoDeletarCheckInVinculado() {
            when(checkInRepository.findById(1)).thenReturn(Optional.of(checkIn));
            when(itemCheckInRepository.findByCheckIn_IdOrderByNumeroItemAsc(1)).thenReturn(List.of());
            when(orcamentoRepository.existsByCheckIn_Id(1)).thenReturn(true);

            assertThrows(CheckInVinculado.class, () -> checkInService.deletar(1));
            verify(itemCheckInRepository, never()).deleteAll(any());
            verify(checkInRepository, never()).delete(any(CheckIn.class));
        }

        @Test
        @DisplayName("Deve lançar exceção quando o check-in não existir")
        void deveFalharAoDeletarCheckInInexistente() {
            when(checkInRepository.findById(1)).thenReturn(Optional.empty());

            assertThrows(CheckInNaoEncontrado.class, () -> checkInService.deletar(1));
            verifyNoInteractions(itemCheckInRepository, orcamentoRepository);
        }
    }

    private CheckIn criarCheckIn(Integer id) {
        CheckIn checkIn = new CheckIn();
        checkIn.setId(id);
        checkIn.setNomeCliente("Cardoso");
        checkIn.setCpfCliente("52998224725");
        checkIn.setPlacaVeiculo("ABC-1234");
        checkIn.setModeloVeiculo("Hatch");
        checkIn.setKmVeiculo(10000);
        checkIn.setDataInspecao(LocalDateTime.of(2026, 1, 1, 10, 0));
        return checkIn;
    }

    private ItemCheckIn criarItem(Integer numeroItem, Boolean temProblema) {
        ItemCheckIn item = new ItemCheckIn();
        item.setId(numeroItem);
        item.setNumeroItem(numeroItem);
        item.setTemProblema(temProblema);
        item.setObservacao("Observação");
        return item;
    }
}
