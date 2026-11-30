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

import br.com.mybar.project.models.Cliente;
import br.com.mybar.project.services.ClienteService;

@RestController
@CrossOrigin("*")
@RequestMapping("/clientes")
public class ClienteController{
	
	private ClienteService clienteService;
	
	public ClienteController(ClienteService clienteService) {
		this.clienteService = clienteService;
	}
	
	@GetMapping
	public ResponseEntity<List<Cliente>> listar () {
		return ResponseEntity.status(200).body(clienteService.listar());
	}
	
	/*@GetMapping
	public ResponseEntity<List<Cliente>> findById(Integer id) {
		return ResponseEntity.status(200).body(clienteService.listar());
	}*/

	@PostMapping
	public ResponseEntity<Cliente> criar(@RequestBody Cliente cliente) {
		return ResponseEntity.status(201).body(clienteService.criar(cliente));
	}
	
	@PutMapping
	public ResponseEntity<Cliente> editar(@RequestBody Cliente cliente) {
		return ResponseEntity.status(200).body(clienteService.editar(cliente));
	}
	
	@DeleteMapping("/{cpf}")
	public ResponseEntity<?> excluir(@PathVariable String cpf) {
		clienteService.excluir(cpf);
		return ResponseEntity.status(204).build();
	}
	
}
