package com.nexus.Controller;

import com.nexus.DTO.ItemOrcamentoRequest;
import com.nexus.DTO.OrcamentoRequest;
import com.nexus.DTO.OrcamentoResponse;
import com.nexus.DTO.StatusOrcamentoRequest;
import com.nexus.Entity.ItemOrcamento;
import com.nexus.Entity.Orcamento;
import com.nexus.Mapper.ItemOrcamentoMapper;
import com.nexus.Mapper.OrcamentoMapper;
import com.nexus.Service.OrcamentoImagemService;
import com.nexus.Service.OrcamentoService;
import com.nexus.Service.WhatsAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orcamentos")
@Tag(name = "Orçamentos", description = "Endpoints para criação, aprovação e gerenciamento de orçamentos e seus itens vinculados.")
public class OrcamentoController {
    private final OrcamentoService orcamentoService;
    private final OrcamentoImagemService imagemService;
    private final WhatsAppService whatsAppService;

    public OrcamentoController(
            OrcamentoService orcamentoService,
            OrcamentoImagemService imagemService,
            WhatsAppService whatsAppService
    ) {
        this.orcamentoService = orcamentoService;
        this.imagemService = imagemService;
        this.whatsAppService = whatsAppService;
    }

    @Operation(
            summary = "Lista todos os orçamentos",
            description = "Retorna uma lista completa com todos os orçamentos e seus respectivos itens de serviço/peças. Retorna status 204 (No Content) se a lista estiver vazia."
    )
    @GetMapping
    public ResponseEntity<List<OrcamentoResponse>> listarOrcamento(){
        List<Orcamento> orcamentos = orcamentoService.listar();

        if (orcamentos.isEmpty()){
            return ResponseEntity.status(204).build();
        }
        List<OrcamentoResponse> resposta = new ArrayList<>();

        for (Orcamento orcamento : orcamentos) {
            List<ItemOrcamento> itens = orcamentoService.buscarItens(orcamento.getId());
            resposta.add(OrcamentoMapper.toResponse(orcamento, itens));
        }
        return ResponseEntity.status(200).body(resposta);
    }

    @Operation(
            summary = "Busca orçamento por ID",
            description = "Retorna os detalhes de um orçamento específico, incluindo todos os itens, serviços e valores associados a ele."
    )
    @GetMapping("/{id}")
    public ResponseEntity<OrcamentoResponse> buscarPorId(@PathVariable Integer id) {
        Orcamento orcamento = orcamentoService.buscarPorId(id);
        List<ItemOrcamento> itens = orcamentoService.buscarItens(id);

        return ResponseEntity.ok(OrcamentoMapper.toResponse(orcamento, itens));
    }

    @Operation(
            summary = "Cadastra um novo orçamento",
            description = "Cria um novo orçamento vinculando-o a um Check-In, Cliente e Veículo, e salva todos os itens (peças e serviços) informados na requisição."
    )
    @PostMapping
    public ResponseEntity<OrcamentoResponse> cadastrar(@Valid @RequestBody OrcamentoRequest request) {
        List<ItemOrcamento> itens = new ArrayList<>();

        for (ItemOrcamentoRequest itemRequest : request.getItens()) {
            itens.add(ItemOrcamentoMapper.toEntity(itemRequest));
        }
        Orcamento orcamentoSalvo = orcamentoService.cadastrar(request.getCheckInId(), request.getClienteId(), request.getVeiculoId(), itens);
        List<ItemOrcamento> itensSalvos = orcamentoService.buscarItens(orcamentoSalvo.getId());

        return ResponseEntity.status(201).body(OrcamentoMapper.toResponse(orcamentoSalvo, itensSalvos));
    }

    @Operation(
            summary = "Atualiza um orçamento completo",
            description = "Substitui os dados principais do orçamento e recria ou atualiza a lista de itens vinculados a ele."
    )
    @PutMapping("/{id}")
    public ResponseEntity<OrcamentoResponse> atualizar(@PathVariable Integer id, @Valid @RequestBody OrcamentoRequest request) {
        List<ItemOrcamento> itens = new ArrayList<>();

        for (ItemOrcamentoRequest itemRequest : request.getItens()) {
            itens.add(ItemOrcamentoMapper.toEntity(itemRequest));
        }
        Orcamento orcamentoAtualizado = orcamentoService.atualizar(id, request.getCheckInId(), request.getClienteId(), request.getVeiculoId(), itens);
        List<ItemOrcamento> itensSalvos = orcamentoService.buscarItens(orcamentoAtualizado.getId());

        return ResponseEntity.ok(OrcamentoMapper.toResponse(orcamentoAtualizado, itensSalvos));
    }

    @Operation(
            summary = "Atualiza o status do orçamento",
            description = "Altera especificamente o status de aprovação de um orçamento (PENDENTE,EM_ANDAMENTO, FINALIZADO, ENTREGUE, CANCELADO) utilizando o método PATCH, sem modificar os outros dados ou itens."
    )
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrcamentoResponse> atualizarStatus(@PathVariable Integer id, @Valid @RequestBody StatusOrcamentoRequest request) {
        Orcamento orcamento = orcamentoService.atualizarStatus(id, request.getStatus());
        List<ItemOrcamento> itens = orcamentoService.buscarItens(id);

        return ResponseEntity.ok(OrcamentoMapper.toResponse(orcamento, itens));
    }




    // DAQUI PARA BAIXO É COISA DO ENVIO POR WHATSAPP





    @Operation(
            summary = "Gera imagem JPEG do orçamento",
            description = "Gera uma imagem JPEG contendo os dados do orçamento, cliente, veículo e itens."
    )
    @GetMapping(value = "/{id}/imagem", produces = "image/jpeg")
    public ResponseEntity<byte[]> gerarImagem(@PathVariable Integer id) {

        byte[] imagem = imagemService.gerarImagem(id);

        return ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.IMAGE_JPEG)
                .header(
                        org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=orcamento-" + id + ".jpg"
                )
                .body(imagem);
    }

    @Operation(
            summary = "Envia orçamento pelo WhatsApp",
            description = "Gera a imagem JPEG do orçamento e envia ao telefone cadastrado do cliente pela API oficial do WhatsApp."
    )
    @PostMapping("/{id}/enviar-whatsapp")
    public ResponseEntity<Map<String, Object>> enviarWhatsApp(
            @PathVariable Integer id
    ) {

        Map<String, Object> resposta =
                whatsAppService.enviarOrcamento(id);

        return ResponseEntity.ok(resposta);
    }

}
