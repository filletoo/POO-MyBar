package br.com.mybar.project.controllers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.mybar.project.models.Configuracao;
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
		if (temp.size() != 0) return ResponseEntity.status(200).body(temp.getFirst());
		else {
			Configuracao config = new Configuracao();
			config.setValor_ingresso_masc(0f);
			config.setValor_ingresso_fem(0f);
			config.setModo_operacao("GESTAO");
			configService.criar(config);
			
			return ResponseEntity.status(200).body(config);
		}
	}
	
	@PostMapping("/ingressos")
	public ResponseEntity<Configuracao> ingressos(@RequestBody Configuracao nova) {
		List<Configuracao> configs = configService.getAll();
		float masc = nova.getValor_ingresso_masc();
		float fem = nova.getValor_ingresso_fem();
		
		Configuracao config;
		if (configs.size() == 0) {
			config = new Configuracao();
			config.setValor_ingresso_masc(masc);
			config.setValor_ingresso_fem(fem);
			config.setModo_operacao("GESTAO");
		}
		else {
			config = configs.getFirst();
			config.setValor_ingresso_fem(fem);
			config.setValor_ingresso_masc(masc);
		}
			
		return ResponseEntity.status(200).body(configService.criar(config));
	}
	
	@PostMapping("/modo")
	public ResponseEntity<Configuracao> modo(@RequestBody Configuracao nova) {
		// so deixa uma existir
		List<Configuracao> configs = configService.getAll();
		String novo_modo = nova.getModo_operacao();
		
		Configuracao config;
		if (configs.size() == 0) {
			config = new Configuracao();
			config.setValor_ingresso_fem(0);
			config.setValor_ingresso_masc(0);
			config.setModo_operacao(novo_modo);
		}
		else {
			config = configs.getFirst();
			config.setModo_operacao(novo_modo);
		}
		
		if (novo_modo.equalsIgnoreCase("GESTAO")) {
			config.setData_fechar(LocalDate.now());
			config.setHora_fechar(LocalTime.now());
		}else {
			config.setData_liberar(LocalDate.now());
			config.setHora_liberar(LocalTime.now());
		}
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
