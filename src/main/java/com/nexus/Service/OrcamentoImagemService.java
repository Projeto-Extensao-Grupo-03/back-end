
package com.nexus.Service;

import com.nexus.Entity.ItemOrcamento;
import com.nexus.Entity.Orcamento;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class OrcamentoImagemService {

    private final OrcamentoService orcamentoService;

    private final NumberFormat moeda =
            NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    private final DateTimeFormatter formatoData =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public OrcamentoImagemService(OrcamentoService orcamentoService) {
        this.orcamentoService = orcamentoService;
    }

    public byte[] gerarImagem(Integer id) {

        Orcamento orcamento = orcamentoService.buscarPorId(id);

        List<ItemOrcamento> itens =
                orcamentoService.buscarItens(id);

        int largura = 1200;
        int altura = 650 + (itens.size() * 65);

        BufferedImage imagem = new BufferedImage(
                largura,
                altura,
                BufferedImage.TYPE_INT_RGB
        );

        Graphics2D g = imagem.createGraphics();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, largura, altura);

        // Cabeçalho
        g.setColor(new Color(180, 25, 35));
        g.fillRect(0, 0, largura, 160);

        texto(g, "MECÂNICA CARDOSO", 70, 75,
                38, true, Color.WHITE);

        texto(g, "SERVIÇOS AUTOMOTIVOS", 73, 110,
                19, false, Color.WHITE);

        texto(g, "ORÇAMENTO Nº " + orcamento.getId(),
                800, 85, 30, true, Color.WHITE);

        // Dados do orçamento
        texto(g, "DADOS DO ORÇAMENTO", 70, 215,
                23, true, new Color(180, 25, 35));

        texto(g, "Data: " +
                        orcamento.getDataCriacao().format(formatoData),
                70, 265, 19, false, Color.BLACK);

        texto(g, "Status: " + orcamento.getStatus(),
                70, 305, 19, false, Color.BLACK);

        texto(g, "Check-in: " +
                        orcamento.getCheckIn().getId(),
                70, 345, 19, false, Color.BLACK);

        // Dados do cliente
        texto(g, "CLIENTE", 650, 215,
                23, true, new Color(180, 25, 35));

        texto(g, "Nome: " + orcamento.getCliente().getNome(),
                650, 265, 19, false, Color.BLACK);

        texto(g, "CPF: " + orcamento.getCliente().getCpf(),
                650, 305, 19, false, Color.BLACK);

        texto(g, "Telefone: " +
                        orcamento.getCliente().getNumeroTelefone(),
                650, 345, 19, false, Color.BLACK);

        // Dados do veículo
        texto(g, "VEÍCULO", 70, 415,
                23, true, new Color(180, 25, 35));

        texto(g, "Placa: " +
                        orcamento.getVeiculo().getPlaca(),
                70, 455, 19, false, Color.BLACK);

        texto(g, "Quilometragem: " +
                        orcamento.getVeiculo().getKm() + " km",
                400, 455, 19, false, Color.BLACK);

        texto(g, "Chassi: " +
                        orcamento.getVeiculo().getChassi(),
                700, 455, 19, false, Color.BLACK);

        // Tabela de itens
        int inicioTabela = 520;

        g.setColor(new Color(180, 25, 35));
        g.fillRoundRect(60, inicioTabela - 35,
                1080, 45, 10, 10);

        texto(g, "DESCRIÇÃO", 80, inicioTabela - 5,
                17, true, Color.WHITE);

        texto(g, "QTD.", 650, inicioTabela - 5,
                17, true, Color.WHITE);

        texto(g, "UNITÁRIO", 760, inicioTabela - 5,
                17, true, Color.WHITE);

        texto(g, "TOTAL", 980, inicioTabela - 5,
                17, true, Color.WHITE);

        int y = inicioTabela + 45;

        for (ItemOrcamento item : itens) {

            g.setColor(new Color(245, 245, 245));
            g.fillRoundRect(60, y - 25,
                    1080, 45, 8, 8);

            String descricao = item.getDescricao();

            if (descricao.length() > 45) {
                descricao = descricao.substring(0, 42) + "...";
            }

            texto(g, descricao, 80, y + 3,
                    16, false, Color.BLACK);

            texto(g, String.valueOf(item.getQuantidade()),
                    665, y + 3, 16, false, Color.BLACK);

            texto(g, moeda.format(item.getPrecoUnitario()),
                    760, y + 3, 16, false, Color.BLACK);

            texto(g, moeda.format(item.getPrecoFinal()),
                    980, y + 3, 16, true, Color.BLACK);

            y += 55;
        }

        // Total
        int yTotal = y + 35;

        g.setColor(new Color(235, 235, 235));
        g.fillRoundRect(650, yTotal - 25,
                490, 85, 12, 12);

        texto(g, "VALOR TOTAL", 680, yTotal + 10,
                22, true, Color.BLACK);

        texto(g, moeda.format(orcamento.getTotal()),
                900, yTotal + 10,
                25, true, new Color(180, 25, 35));

        // Rodapé
        texto(g, "Mecânica Cardoso - Serviços Automotivos",
                70, altura - 35, 16, false, Color.GRAY);

        g.dispose();

        try {
            ByteArrayOutputStream saida = new ByteArrayOutputStream();

            ImageIO.write(imagem, "jpg", saida);

            return saida.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException(
                    "Erro ao gerar imagem do orçamento", e
            );
        }
    }

    private void texto(
            Graphics2D g,
            String conteudo,
            int x,
            int y,
            int tamanho,
            boolean negrito,
            Color cor
    ) {
        g.setColor(cor);

        g.setFont(new Font(
                "SansSerif",
                negrito ? Font.BOLD : Font.PLAIN,
                tamanho
        ));

        g.drawString(conteudo, x, y);
    }
}
