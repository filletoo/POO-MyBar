package br.com.mybar.project.controllers;

import java.util.List;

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

import br.com.mybar.project.models.FormaPagamento;
import br.com.mybar.project.models.ItemDaConta;
import br.com.mybar.project.services.ContaService;
import br.com.mybar.project.services.FormaPagamentoService;
import br.com.mybar.project.services.UsuarioService;

@RestController
@CrossOrigin("*")
@RequestMapping("/formaPagamentos")
public class FormaPagamentoController{
	
	private FormaPagamentoService formaPagamentoService;
	private UsuarioService usuarioService;
	private ContaService contaService;
	
	public FormaPagamentoController(FormaPagamentoService formaPagamentoService, UsuarioService usuarioService,
					ContaService contaService) {
		this.formaPagamentoService = formaPagamentoService;
		this.usuarioService = usuarioService;
		this.contaService = contaService;
	}
	
	@GetMapping
	public ResponseEntity<List<FormaPagamento>> listar() {
		return ResponseEntity.status(200).body(formaPagamentoService.listar());
	}
	
	/*@GetMapping("/{conta_num}")
	public ResponseEntity<List<FormaPagamento>> findByConta(Integer num) {
		return ResponseEntity.status(200).body(formaPagamentoService.listar());
	}*/
	
	//tem que colocar pra receber o garcom depois
	@PostMapping
	public ResponseEntity<FormaPagamento> criar(@RequestBody FormaPagamento formaPagamento) {
		//checa se existe a conta
		if (contaService.findById(formaPagamento.getConta().getNum()).isEmpty()) return null;
		return ResponseEntity.status(201).body(formaPagamentoService.criar(formaPagamento));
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
	
	@DeleteMapping("/{id}")
	public ResponseEntity<?> excluir(@PathVariable Integer id) {
		formaPagamentoService.excluir(id);
		return ResponseEntity.status(204).build();
	}
	
}
