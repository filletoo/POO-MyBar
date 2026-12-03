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
import br.com.mybar.project.models.Configuracao;
import br.com.mybar.project.services.ClienteService;
import br.com.mybar.project.services.ConfiguracaoService;

@RestController
@CrossOrigin("*")
@RequestMapping("/configuracao")
public class ConfiguracaoController{
	
	private ConfiguracaoService configService;
	
	public ConfiguracaoController(ConfiguracaoService configService) {
		this.configService = configService;
	}
	
	@GetMapping
	public ResponseEntity<Configuracao> get() {
		List<Configuracao> temp = configService.getAll();
		if (temp.size() != 0) return ResponseEntity.status(200).body(temp.getLast());
		else return null;
	}
	
	@PostMapping
	public ResponseEntity<Configuracao> criar(@RequestBody Configuracao config) {
		// so deixa uma existir
		if (configService.getAll().size() > 1) return null;
		
		return ResponseEntity.status(200).body(configService.criar(config));
	}
	
	@PutMapping
	public ResponseEntity<Configuracao> editar(@RequestBody Configuracao config) {
		config.setId(1);
		return ResponseEntity.status(200).body(configService.editar(config));
	}
	
	@DeleteMapping
	public ResponseEntity<?> excluir() {
		configService.excluir();
		return ResponseEntity.status(204).build();
	}
	
}
