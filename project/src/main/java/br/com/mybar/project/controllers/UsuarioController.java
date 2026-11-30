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

import br.com.mybar.project.models.Usuario;
import br.com.mybar.project.services.UsuarioService;

@RestController
@CrossOrigin("*")
@RequestMapping("/usuarios")
public class UsuarioController{
	
	private UsuarioService usuarioService;
	
	public UsuarioController(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}
	
	@GetMapping
	public ResponseEntity<List<Usuario>> listar() {
		return ResponseEntity.status(200).body(usuarioService.listar());
	}
	
	@GetMapping("/{nome}")
	public ResponseEntity<List<Usuario>> buscaPorNome(@PathVariable String nome) {
		return ResponseEntity.status(200).body(usuarioService.buscaPorNome(nome));
	}

	@PostMapping
	public ResponseEntity<Usuario> criar(@RequestBody Usuario usuario) {
		return ResponseEntity.status(201).body(usuarioService.criar(usuario));
	}
	
	@PutMapping
	public ResponseEntity<Usuario> editar(@RequestBody Usuario usuario) {
		return ResponseEntity.status(200).body(usuarioService.editar(usuario));
	}
	
	@DeleteMapping("/{cod}")
	public ResponseEntity<?> excluir(@PathVariable Integer cod) {
		usuarioService.excluir(cod);
		return ResponseEntity.status(204).build();
	}
	
}
