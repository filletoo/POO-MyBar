package br.com.mybar.project.controllers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.mybar.project.DTOs.FormaPagamentoDto;
import br.com.mybar.project.models.Cliente;
import br.com.mybar.project.models.Configuracao;
import br.com.mybar.project.models.Conta;
import br.com.mybar.project.models.FormaPagamento;
import br.com.mybar.project.models.ItemDaConta;
import br.com.mybar.project.models.Usuario;
import br.com.mybar.project.services.ContaService;
import br.com.mybar.project.services.FormaPagamentoService;
import br.com.mybar.project.services.UsuarioService;

@RestController
@CrossOrigin("*")
public class PagamentoController{
	
	private FormaPagamentoService formaPagamentoService;
	private UsuarioService usuarioService;
	private ContaService contaService;
	
	public PagamentoController(FormaPagamentoService formaPagamentoService, UsuarioService usuarioService,
					ContaService contaService) {
		this.formaPagamentoService = formaPagamentoService;
		this.usuarioService = usuarioService;
		this.contaService = contaService;
	}
	
	@GetMapping("/contas/{num}/fechamento")
	public ResponseEntity<Map<String, Object>> resumoFechamento(@PathVariable Integer num) {
		Conta conta = contaService.findById(num).orElseThrow();
		Map<String, Object> resumo = new LinkedHashMap<>();
		Float valor_total = 0f, total_pagamentos = 0f;
		for (ItemDaConta i: conta.getItens()) {
			if (i.getValor_especial() == null || i.getValor_especial() == 0) {
				System.out.println("oi");
				valor_total += (i.getItemDeCardapio().getValor())*i.getQuant();
			}else {
				System.out.println("bye");
				valor_total += i.getValor_especial();
			}
		}
		
		for (FormaPagamento p: conta.getFormasPagamento()) {
			total_pagamentos += p.getValor();
		}
		
		resumo.put("valorTotal", valor_total);
		resumo.put("totalPagamentos", total_pagamentos);
		resumo.put("itensFechamento", conta.getItens());
		resumo.put("pagamentos", conta.getFormasPagamento());
		return ResponseEntity.status(200).body(resumo);
	}
	
	/*@GetMapping("/{conta_num}")
	public ResponseEntity<List<FormaPagamento>> findByConta(Integer num) {
		return ResponseEntity.status(200).body(formaPagamentoService.listar());
	}*/
	
	//tem que colocar pra receber o garcom depois
	@PostMapping("/contas/{num}/pagamentos")
	public ResponseEntity<FormaPagamento> criar(@PathVariable Integer num, @RequestBody FormaPagamentoDto formaPagamentoDto) {
		Conta conta = contaService.findById(num).orElseThrow();
		Usuario garcom = formaPagamentoDto.getGarcom();
		garcom.setTipo("GARCOM");
		Float valor = formaPagamentoDto.getValor();
		String forma = formaPagamentoDto.getForma();
		
		//verifica Senha do garcom
		Usuario garcom2 = usuarioService.findByCod(formaPagamentoDto.getGarcom().getCod()).get();
		if (!(garcom2.checkUsuario(garcom))) return null;
		
		FormaPagamento novo_pagamento = new FormaPagamento();
		novo_pagamento.setAtivo(true);
		novo_pagamento.setValor(valor);
		novo_pagamento.setForma(forma);
		novo_pagamento.setConta(conta);
		return ResponseEntity.status(201).body(formaPagamentoService.criar(novo_pagamento));
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<FormaPagamento> editar(@PathVariable Integer id, @RequestBody FormaPagamento formaPagamento) {
		//checa se o id existe
		if (formaPagamentoService.findById(id).isEmpty()) return null;
		formaPagamento.setId(id);
		
		//checa se a conta existe
		contaService.findById(formaPagamento.getConta().getNum()).orElseThrow();
		return ResponseEntity.status(200).body(formaPagamentoService.editar(formaPagamento));
	}
	
	@DeleteMapping("/contas/{num}/pagamentos/{id}")
	public ResponseEntity<?> excluir(@PathVariable Integer num, @PathVariable Integer id, @RequestBody Usuario usuario) {
		Usuario temp = usuarioService.buscaPorNome(usuario.getNome()).getFirst();
		
		//checa senha
		if (temp.checkSenha(usuario.getSenha())) {
			formaPagamentoService.excluir(id);
			return ResponseEntity.status(204).build();
		}
		else return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
	}
	
}
