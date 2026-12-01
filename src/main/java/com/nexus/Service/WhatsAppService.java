
package com.nexus.Service;

import com.nexus.Entity.Orcamento;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class WhatsAppService {

    // Como utilizar os novos endpoints
    // Gerar e baixar o orçamento em JPEG
    //        GET -> /orcamentos//imagem

    // Exemplo:
    // GET /orcamentos/1/imagem


    // Enviar o orçamento pelo WhatsApp
    //        POST -> /orcamentos//enviar-whatsapp

    // Exemplo:
    // POST /orcamentos/1/enviar-whatsapp

    // Não precisa enviar um corpo JSON.
    // O sistema utiliza o telefone cadastrado
    // no cliente vinculado ao orçamento.

    private final OrcamentoService orcamentoService;
    private final OrcamentoImagemService imagemService;
    private final RestClient restClient;

    @Value("${whatsapp.api.base-url}")
    private String baseUrl;

    @Value("${whatsapp.api.version}")
    private String apiVersion;

    @Value("${whatsapp.phone-number-id:}")
    private String phoneNumberId;

    @Value("${whatsapp.access-token:}")
    private String accessToken;

    public WhatsAppService(
            OrcamentoService orcamentoService,
            OrcamentoImagemService imagemService
    ) {
        this.orcamentoService = orcamentoService;
        this.imagemService = imagemService;
        this.restClient = RestClient.create();
    }

    public Map<String, Object> enviarOrcamento(Integer id) {

        validarConfiguracao();

        Orcamento orcamento = orcamentoService.buscarPorId(id);

        Long telefone = orcamento.getCliente().getNumeroTelefone();

        if (telefone == null) {
            throw new IllegalArgumentException(
                    "O cliente não possui telefone cadastrado"
            );
        }

        String destinatario = formatarTelefone(telefone);

        // Gera a imagem do orçamento
        byte[] imagem = imagemService.gerarImagem(id);

        // Faz upload da imagem para a Meta
        String mediaId = enviarImagemParaMeta(imagem, id);

        // Monta a mensagem
        Map<String, Object> dadosImagem = new LinkedHashMap<>();

        dadosImagem.put("id", mediaId);
        dadosImagem.put(
                "caption",
                "Olá, " + orcamento.getCliente().getNome() +
                        "! Segue o orçamento nº " + id +
                        " da Mecânica Cardoso."
        );

        Map<String, Object> requisicao = new LinkedHashMap<>();

        requisicao.put("messaging_product", "whatsapp");
        requisicao.put("recipient_type", "individual");
        requisicao.put("to", destinatario);
        requisicao.put("type", "image");
        requisicao.put("image", dadosImagem);

        // Envia a imagem ao cliente
        Map resposta = restClient.post()
                .uri(
                        baseUrl + "/" + apiVersion +
                                "/" + phoneNumberId + "/messages"
                )
                .headers(headers ->
                        headers.setBearerAuth(accessToken)
                )
                .contentType(MediaType.APPLICATION_JSON)
                .body(requisicao)
                .retrieve()
                .body(Map.class);

        Map<String, Object> resultado = new LinkedHashMap<>();

        resultado.put(
                "mensagem",
                "Solicitação de envio aceita pela API do WhatsApp."
        );

        resultado.put("orcamentoId", id);
        resultado.put("telefone", destinatario);
        resultado.put("respostaWhatsApp", resposta);

        return resultado;
    }

    private String enviarImagemParaMeta(byte[] imagem, Integer id) {

        ByteArrayResource arquivo = new ByteArrayResource(imagem) {
            @Override
            public String getFilename() {
                return "orcamento-" + id + ".jpg";
            }
        };

        HttpHeaders cabecalhoArquivo = new HttpHeaders();
        cabecalhoArquivo.setContentType(MediaType.IMAGE_JPEG);

        HttpEntity<ByteArrayResource> parteArquivo =
                new HttpEntity<>(arquivo, cabecalhoArquivo);

        MultiValueMap<String, Object> formulario =
                new LinkedMultiValueMap<>();

        formulario.add("messaging_product", "whatsapp");
        formulario.add("file", parteArquivo);
        formulario.add("type", "image/jpeg");

        Map resposta = restClient.post()
                .uri(
                        baseUrl + "/" + apiVersion +
                                "/" + phoneNumberId + "/media"
                )
                .headers(headers ->
                        headers.setBearerAuth(accessToken)
                )
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(formulario)
                .retrieve()
                .body(Map.class);

        if (resposta == null || resposta.get("id") == null) {
            throw new RuntimeException(
                    "A Meta não retornou o identificador da imagem"
            );
        }

        return resposta.get("id").toString();
    }

    private String formatarTelefone(Long telefone) {

        String numero = telefone.toString()
                .replaceAll("\\D", "");

        // Adiciona o código do Brasil caso não esteja presente
        if (!numero.startsWith("55")) {
            numero = "55" + numero;
        }

        if (!numero.matches("55\\d{10,11}")) {
            throw new IllegalArgumentException(
                    "Número de telefone inválido para WhatsApp: " + numero
            );
        }

        return numero;
    }

    private void validarConfiguracao() {

        if (accessToken == null || accessToken.isBlank()
                || phoneNumberId == null || phoneNumberId.isBlank()) {

            throw new IllegalStateException(
                    "As configurações do WhatsApp não foram definidas"
            );
        }
    }
}
