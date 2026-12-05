package com.nexus.Service;

import com.nexus.Entity.Mecanico;
import com.nexus.Exceptions.ClienteNaoExiste;
import com.nexus.Exceptions.EmailJaUtilizado;
import com.nexus.Exceptions.MecanicoJaCadastrado;
import com.nexus.Exceptions.MecanicoNaoExiste;
import com.nexus.Repository.MecanicoRepositoy;
import jakarta.validation.constraints.Null;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MecanicoServiceTest {

    @Mock
    private MecanicoRepositoy mecanicoRepository;

    @InjectMocks
    private MecanicoService mecanicoService;

    private Mecanico criarMecanicoPadrao(Integer id) {
        Mecanico mecanico = new Mecanico();
        mecanico.setId(id);
        mecanico.setAtivo(1);
        mecanico.setCodigo("CAD12");
        mecanico.setCpf("12916069801");
        mecanico.setDataNascimento(LocalDate.of(2007, 1, 28));
        mecanico.setEmail("cardoso@email.com");
        mecanico.setNome("Cardoso");
        mecanico.setNumeroTelefone("11969735742");
        return mecanico;
    }

    @Nested
    @DisplayName("Testes de buscar um mecânico especifico")
    class BuscarPorIdTestes {



        @Test
        @DisplayName("Deve retornar com sucesso um mecânico especifico")
        void deveRetornarMecanicoComSucesso() {
            //Given
            Integer mecanicoId = 1;
            Mecanico mecanico = criarMecanicoPadrao(mecanicoId);

            Optional<Mecanico> mecanicoOp = Optional.of(mecanico);

            //When
            Mockito.when(mecanicoRepository.findById(mecanicoId)).thenReturn(mecanicoOp);
            Mecanico mecanicoEncontrado = mecanicoService.buscarPorId(mecanicoId);

            //Then
            Assertions.assertEquals(mecanicoEncontrado, mecanico);
            Mockito.verify(mecanicoRepository, Mockito.times(1)).findById(mecanicoId);
        }


        @Test
        @DisplayName("Deve lançar exception quando id não exitir")
        void deveLancarExceptionQuandoIdNotFound() {
            //Given
            Integer mecanicoId = 1;

            Optional<Mecanico> mecanicoOp = Optional.empty();

            //When
            Mockito.when(mecanicoRepository.findById(mecanicoId)).thenReturn(mecanicoOp);

            //Then
            Assertions.assertThrows(MecanicoNaoExiste.class, () -> mecanicoService.buscarPorId(mecanicoId));
        }

        @Test
        @DisplayName("Deve lançar exception quando id for nulo")
        void deveLancarExceptionQuandoIdNull() {
            //Given
            Integer mecanicoId = null;

            Optional<Mecanico> mecanicoOp = Optional.empty();

            //When
            Mockito.when(mecanicoRepository.findById(mecanicoId)).thenReturn(mecanicoOp);

            //Then
            Assertions.assertThrows(NullPointerException.class, () -> mecanicoService.buscarPorId(mecanicoId));
        }

    }

    @Nested
    @DisplayName("Testes buscar pelo código do funcionário")
    class BuscarPorCodigoTestes {
        @Test
        @DisplayName("Deve retornar com sucesso um mecânico especifico")
        void deveRetornarMecanicoComSucesso() {
            //Given
            Integer mecanicoId = 1;
            Mecanico mecanico = criarMecanicoPadrao(mecanicoId);

            Optional<Mecanico> mecanicoOp = Optional.of(mecanico);

            //When
            Mockito.when(mecanicoRepository.findByCodigo(mecanico.getCodigo())).thenReturn(mecanicoOp);
            Mecanico mecanicoEncontrado = mecanicoService.buscarPorCodigo(mecanico.getCodigo());

            //Then
            Assertions.assertEquals(mecanicoEncontrado, mecanico);
            Mockito.verify(mecanicoRepository, Mockito.times(1)).findByCodigo(mecanico.getCodigo());
        }


        @Test
        @DisplayName("Deve lançar exception quando código não exitir")
        void deveLancarExceptionQuandoCodigoNotFound() {
            //Given
            String codigo = "CAD12";

            Optional<Mecanico> mecanicoOp = Optional.empty();

            //When
            Mockito.when(mecanicoRepository.findByCodigo(codigo)).thenReturn(mecanicoOp);

            //Then
            Assertions.assertThrows(MecanicoNaoExiste.class, () -> mecanicoService.buscarPorCodigo(codigo));
        }

        @Test
        @DisplayName("Deve lançar exception quando código for nulo")
        void deveLancarExceptionQuandoCodigoForNulo() {
            //Given
            String codigo = null;

            Optional<Mecanico> mecanicoOp = Optional.empty();

            //When
            Mockito.when(mecanicoRepository.findByCodigo(codigo)).thenReturn(mecanicoOp);

            //Then
            Assertions.assertThrows(NullPointerException.class, () -> mecanicoService.buscarPorCodigo(codigo));
        }
    }

    @Nested
    @DisplayName("Testes de listar todos os mecânicos")
    class ListarTodosTestes {

        @Test
        @DisplayName("Deve retornar com sucesso todos os mecânicos, quando estiver algum cadastrado")
        void deveListarTodosQuandoHouverMecanicosCadastrados() {

            //Given
            List<Mecanico> mecanicoList = new ArrayList<>();

            Integer mecanicoId1 = 1;
            Mecanico mecanico1 = criarMecanicoPadrao(mecanicoId1);

            Integer mecanicoId2 = 2;
            Mecanico mecanico2 = criarMecanicoPadrao(mecanicoId2);

            mecanicoList.add(mecanico1);
            mecanicoList.add(mecanico2);

            Optional<List<Mecanico>> mecanicoListOp = Optional.of(mecanicoList);

            //When
            Mockito.when(mecanicoRepository.findAll()).thenReturn(mecanicoListOp.get());
            List<Mecanico> encontrados = mecanicoService.listar();

            //Then
            Assertions.assertEquals(encontrados, mecanicoList);

        }

        @Test
        @DisplayName("Deve retornar lista vazia quando não hover nenhum mecânico cadastrado")
        void deveListarTodosQuandoNAOHouverMecanicosCadastrados() {

            //Given
            List<Mecanico> mecanicoList = new ArrayList<>();

            Optional<List<Mecanico>> mecanicoListOp = Optional.of(mecanicoList);

            //When
            Mockito.when(mecanicoRepository.findAll()).thenReturn(mecanicoListOp.get());
            List<Mecanico> encontrados = mecanicoService.listar();

            //Then
            Assertions.assertEquals(encontrados, mecanicoList);

        }
    }

    @Nested
    @DisplayName("Testes do cadastro do mecânico")
    class CadastrarMecanicoTestes {

        @Test
        @DisplayName("Deve cadastrar um mecânico com sucesso")
        void deveCadastrarComSucessoOMecanico() {
            Mecanico mecanico = criarMecanicoPadrao(1);

            Mockito.when(mecanicoRepository.existsByEmailOrCpf(mecanico.getEmail(), mecanico.getCpf())).thenReturn(false);
            Mockito.when(mecanicoRepository.existsByCodigo(Mockito.anyString())).thenReturn(false);
            Mockito.when(mecanicoRepository.save(mecanico)).thenReturn(mecanico);

            Mecanico mecanicoSalvo = mecanicoService.cadastrar(mecanico);

            Assertions.assertEquals(mecanico, mecanicoSalvo);
            Assertions.assertNotNull(mecanicoSalvo.getCodigo());
            Mockito.verify(mecanicoRepository, Mockito.times(1)).save(mecanico);
        }

        @Test
        @DisplayName("Deve gerar novo código caso o primeiro código gerado já exista no banco")
        void deveGerarNovoCodigoQuandoCodigoJaExistir() {
            Mecanico mecanico = criarMecanicoPadrao(1);

            Mockito.when(mecanicoRepository.existsByEmailOrCpf(mecanico.getEmail(), mecanico.getCpf())).thenReturn(false);
            Mockito.when(mecanicoRepository.existsByCodigo(Mockito.anyString())).thenReturn(true, false);
            Mockito.when(mecanicoRepository.save(mecanico)).thenReturn(mecanico);

            Mecanico mecanicoSalvo = mecanicoService.cadastrar(mecanico);

            Assertions.assertNotNull(mecanicoSalvo);
            Mockito.verify(mecanicoRepository, Mockito.times(2)).existsByCodigo(Mockito.anyString());
            Mockito.verify(mecanicoRepository, Mockito.times(1)).save(mecanico);
        }

        @Test
        @DisplayName("Deve lançar exception quando e-mail ou CPF já estiverem cadastrados")
        void deveLancarExceptionQuandoEmailOuCpfJaCadastrado() {
            Mecanico mecanico = criarMecanicoPadrao(1);

            Mockito.when(mecanicoRepository.existsByEmailOrCpf(mecanico.getEmail(), mecanico.getCpf())).thenReturn(true);

            Assertions.assertThrows(MecanicoJaCadastrado.class, () -> mecanicoService.cadastrar(mecanico));
            Mockito.verify(mecanicoRepository, Mockito.never()).save(Mockito.any());
        }
    }

    @Nested
    @DisplayName("Testes de atualização do mecânico")
    class AtualizarMecanicoTestes {

        @Test
        @DisplayName("Deve atualizar um mecânico com sucesso mantendo o código original")
        void deveAtualizarMecanicoComSucesso() {
            Integer mecanicoId = 1;
            Mecanico mecanicoExistente = criarMecanicoPadrao(mecanicoId);
            mecanicoExistente.setCodigo("COD99");

            Mecanico dadosNovos = new Mecanico();
            dadosNovos.setNome("Cardoso Atualizado");
            dadosNovos.setAtivo(0);
            dadosNovos.setCpf("99988877766");
            dadosNovos.setDataNascimento(LocalDate.of(2000, 5, 10));
            dadosNovos.setEmail("novo@email.com");
            dadosNovos.setNumeroTelefone("11988887777");

            Mockito.when(mecanicoRepository.findById(mecanicoId)).thenReturn(Optional.of(mecanicoExistente));
            Mockito.when(mecanicoRepository.existsByEmailAndIdNot(dadosNovos.getEmail(), mecanicoId)).thenReturn(false);
            Mockito.when(mecanicoRepository.save(Mockito.any(Mecanico.class))).thenAnswer(invocation -> invocation.getArgument(0));

            Mecanico resultado = mecanicoService.atualizar(mecanicoId, dadosNovos);

            ArgumentCaptor<Mecanico> captor = ArgumentCaptor.forClass(Mecanico.class);
            Mockito.verify(mecanicoRepository, Mockito.times(1)).save(captor.capture());

            Mecanico salvo = captor.getValue();
            Assertions.assertEquals(mecanicoId, salvo.getId());
            Assertions.assertEquals("COD99", salvo.getCodigo());
            Assertions.assertEquals("Cardoso Atualizado", salvo.getNome());
            Assertions.assertEquals("novo@email.com", salvo.getEmail());
            Assertions.assertEquals(0, salvo.getAtivo());
            Assertions.assertEquals(salvo, resultado);
        }

        @Test
        @DisplayName("Deve lançar exception ao tentar atualizar mecânico inexistente")
        void deveLancarExceptionQuandoMecanicoNaoExistirAoAtualizar() {
            Integer mecanicoId = 99;
            Mecanico dadosNovos = criarMecanicoPadrao(mecanicoId);

            Mockito.when(mecanicoRepository.findById(mecanicoId)).thenReturn(Optional.empty());

            Assertions.assertThrows(MecanicoNaoExiste.class,
                    () -> mecanicoService.atualizar(mecanicoId, dadosNovos));
            Mockito.verify(mecanicoRepository, Mockito.never()).save(Mockito.any());
        }

        @Test
        @DisplayName("Deve lançar exception quando o novo e-mail já estiver em uso por outro mecânico")
        void deveLancarExceptionQuandoEmailJaUtilizadoAoAtualizar() {
            Integer mecanicoId = 1;
            Mecanico mecanicoExistente = criarMecanicoPadrao(mecanicoId);
            Mecanico dadosNovos = criarMecanicoPadrao(mecanicoId);
            dadosNovos.setEmail("emuso@email.com");

            Mockito.when(mecanicoRepository.findById(mecanicoId)).thenReturn(Optional.of(mecanicoExistente));
            Mockito.when(mecanicoRepository.existsByEmailAndIdNot(dadosNovos.getEmail(), mecanicoId)).thenReturn(true);

            Assertions.assertThrows(EmailJaUtilizado.class, () -> mecanicoService.atualizar(mecanicoId, dadosNovos));
            Mockito.verify(mecanicoRepository, Mockito.never()).save(Mockito.any());
        }
    }

    @Nested
    @DisplayName("Testes de deleção do mecânico")
    class DeletarMecanicoTestes {

        @Test
        @DisplayName("Deve deletar um mecânico com sucesso")
        void deveDeletarMecanicoComSucesso() {
            Integer mecanicoId = 1;
            Mockito.when(mecanicoRepository.existsById(mecanicoId)).thenReturn(true);

            Assertions.assertDoesNotThrow(() -> mecanicoService.deletar(mecanicoId));
            Mockito.verify(mecanicoRepository, Mockito.times(1)).deleteById(mecanicoId);
        }

        @Test
        @DisplayName("Deve lançar exception ao tentar deletar mecânico inexistente")
        void deveLancarExceptionQuandoMecanicoNaoExistirAoDeletar() {
            Integer mecanicoId = 99;
            Mockito.when(mecanicoRepository.existsById(mecanicoId)).thenReturn(false);

            Assertions.assertThrows(MecanicoNaoExiste.class, () -> mecanicoService.deletar(mecanicoId));
            Mockito.verify(mecanicoRepository, Mockito.never()).deleteById(Mockito.any());
        }

    }
}


