package br.com.mybar.project.controllers;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.mybar.project.models.Conta;
import br.com.mybar.project.models.FormaPagamento;
import br.com.mybar.project.models.ItemDaConta;
import br.com.mybar.project.services.ContaService;

@RestController
@CrossOrigin("*")
@RequestMapping("/relatorios")
public class RelatorioController {

    private final ContaService contaService;

    public RelatorioController(ContaService contaService) {
        this.contaService = contaService;
    }

    @GetMapping("/contas")
    public Map<String, Object> relatorioContas(
            @RequestParam String inicio,
            @RequestParam String fim) {
        LocalDate dIni = LocalDate.parse(inicio);
        LocalDate dFim = LocalDate.parse(fim);

        List<Conta> contas = contaService.listar().stream()
                .filter(c -> c.getData_abertura() != null
                        && !c.getData_abertura().isBefore(dIni)
                        && !c.getData_abertura().isAfter(dFim))
                .toList();

        float totalIngressos = 0f;
        float totalGorjetas = 0f;
        float faturamentoTotal = 0f;
        Map<String, Float> porTipo = new HashMap<>();
        Map<String, Float> porForma = new HashMap<>();

        for (Conta c : contas) {
            if (c.getItens() != null) {
                for (ItemDaConta ic : c.getItens()) {
                    if ("Entrada".equalsIgnoreCase(ic.getDescricao())) {
                        totalIngressos += ic.getValor_especial() * ic.getQuant();
                    } else if (ic.getItemDeCardapio() != null) {
                        float sub = ic.getItemDeCardapio().getValor() * ic.getQuant();
                        String tipoDesc = ic.getItemDeCardapio().getTipoItem() != null
                                ? ic.getItemDeCardapio().getTipoItem().getDescricao() : "Outros";
                        porTipo.merge(tipoDesc, sub, Float::sum);
                        float pct = ic.getItemDeCardapio().getTipoItem() != null
                                ? ic.getItemDeCardapio().getTipoItem().getGorjeta() : 0f;
                        totalGorjetas += sub * (pct / 100f);
                    }
                }
            }
            if (c.getFormasPagamento() != null) {
                for (FormaPagamento fp : c.getFormasPagamento()) {
                    if (Boolean.TRUE.equals(fp.getAtivo())) {
                        faturamentoTotal += fp.getValor();
                        porForma.merge(fp.getForma(), fp.getValor(), Float::sum);
                    }
                }
            }
        }

        int totalContas = contas.size();
        float ticketMedio = totalContas > 0 ? faturamentoTotal / totalContas : 0f;

        return Map.of(
                "totalContas", totalContas,
                "ticketMedio", ticketMedio,
                "faturamentoTotal", faturamentoTotal,
                "totalIngressos", totalIngressos,
                "totalGorjetas", totalGorjetas,
                "detalhamentoPorTipo", porTipo,
                "porFormaPagamento", porForma
        );
    }
}