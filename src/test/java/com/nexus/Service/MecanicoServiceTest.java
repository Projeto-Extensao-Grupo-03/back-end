package com.nexus.Service;

import com.nexus.Entity.Mecanico;
import com.nexus.Exceptions.ClienteNaoExiste;
import com.nexus.Exceptions.MecanicoNaoExiste;
import com.nexus.Repository.MecanicoRepositoy;
import jakarta.validation.constraints.Null;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

    @Nested
    @DisplayName("Testes de buscar um mecânico especifico")
    class BuscarPorIdTestes{

        @Test
        @DisplayName("Deve retornar com sucesso um mecânico especifico")
        void deveRetornarMecanicoComSucesso(){
            //Given
            Integer mecanicoId = 1;
            Mecanico mecanico = new Mecanico();
            mecanico.setAtivo(1);
            mecanico.setCodigo("CAD12");
            mecanico.setCpf("12916069801");
            mecanico.setDataNascimento(LocalDate.of(2007,01,28));
            mecanico.setEmail("cardoso@email.com");
            mecanico.setNome("Cardoso");
            mecanico.setNumeroTelefone("11969735742");
            mecanico.setId(mecanicoId);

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
        void deveLancarExceptionQuandoIdNotFound(){
            //Given
            Integer mecanicoId = 1;

            Optional<Mecanico> mecanicoOp = Optional.empty();

            //When
            Mockito.when(mecanicoRepository.findById(mecanicoId)).thenReturn(mecanicoOp);

            //Then
            Assertions.assertThrows(MecanicoNaoExiste.class, ()-> mecanicoService.buscarPorId(mecanicoId));
        }

        @Test
        @DisplayName("Deve lançar exception quando id for nulo")
        void deveLancarExceptionQuandoIdNull(){
            //Given
            Integer mecanicoId = null;

            Optional<Mecanico> mecanicoOp = Optional.empty();

            //When
            Mockito.when(mecanicoRepository.findById(mecanicoId)).thenReturn(mecanicoOp);

            //Then
            Assertions.assertThrows(NullPointerException.class, ()-> mecanicoService.buscarPorId(mecanicoId));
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
            Mecanico mecanico = new Mecanico();
            mecanico.setAtivo(1);
            mecanico.setCodigo("CAD12");
            mecanico.setCpf("12916069801");
            mecanico.setDataNascimento(LocalDate.of(2007, 01, 28));
            mecanico.setEmail("cardoso@email.com");
            mecanico.setNome("Cardoso");
            mecanico.setNumeroTelefone("11969735742");
            mecanico.setId(mecanicoId);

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
        class ListarTodosTestes{

            @Test
            @DisplayName("Deve retornar com sucesso todos os mecânicos, quando estiver algum cadastrado")
            void deveListarTodosQuandoHouverMecanicosCadastrados(){

                //Given
                List<Mecanico> mecanicoList = new ArrayList<>();

                Integer mecanicoId1 = 1;
                Mecanico mecanico1 = new Mecanico();
                mecanico1.setAtivo(1);
                mecanico1.setCodigo("CAD12");
                mecanico1.setCpf("12916069801");
                mecanico1.setDataNascimento(LocalDate.of(2007,01,28));
                mecanico1.setEmail("cardoso@email.com");
                mecanico1.setNome("Cardoso");
                mecanico1.setNumeroTelefone("11969735742");
                mecanico1.setId(mecanicoId1);

                Integer mecanicoId2 = 2;
                Mecanico mecanico2 = new Mecanico();
                mecanico2.setAtivo(1);
                mecanico2.setCodigo("CAD12");
                mecanico2.setCpf("50001059823");
                mecanico2.setDataNascimento(LocalDate.of(2007,01,28));
                mecanico2.setEmail("aline@email.com");
                mecanico2.setNome("Aline");
                mecanico2.setNumeroTelefone("11969735742");
                mecanico2.setId(mecanicoId2);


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
            void deveListarTodosQuandoNAOHouverMecanicosCadastrados(){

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
        @DisplayName("Tesstes do cadastro do mecânico")
        class CadastrarMecanicoTestes{

            @Test
            @DisplayName("Deve cadastrar um mecânico com sucesso")
            void deveCadastrarComSucessoOMecanico(){

                Integer mecanicoId1 = 1;
                Mecanico mecanico1 = new Mecanico();
                mecanico1.setAtivo(1);
                mecanico1.setCodigo("CAD12");
                mecanico1.setCpf("12916069801");
                mecanico1.setDataNascimento(LocalDate.of(2007,01,28));
                mecanico1.setEmail("cardoso@email.com");
                mecanico1.setNome("Cardoso");
                mecanico1.setNumeroTelefone("11969735742");
                mecanico1.setId(mecanicoId1);

                Mockito.when(mecanicoRepository.save(mecanico1)).thenReturn(mecanico1);
                Mecanico mecanicoSalvo = mecanicoService.cadastrar(mecanico1);

                Assertions.assertEquals(mecanicoSalvo, mecanico1);
            }
        }
    }

