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
import br.com.mybar.project.services.FormaPagamentoService;

@RestController
@CrossOrigin("*")
@RequestMapping("/formaPagamentos")
public class FormaPagamentoController{
	
	private FormaPagamentoService formaPagamentoService;
	
	public FormaPagamentoController(FormaPagamentoService formaPagamentoService) {
		this.formaPagamentoService = formaPagamentoService;
	}
	
	@GetMapping
	public ResponseEntity<List<FormaPagamento>> listar() {
		return ResponseEntity.status(200).body(formaPagamentoService.listar());
	}
	
	/*@GetMapping
	public ResponseEntity<List<FormaPagamento>> findById(Integer id) {
		return ResponseEntity.status(200).body(formaPagamentoService.listar());
	}

	@PostMapping
	public ResponseEntity<FormaPagamento> criar(@RequestBody FormaPagamento formaPagamento) {
		return ResponseEntity.status(201).body(formaPagamentoService.criar(formaPagamento));
	}
	
	@PutMapping
	public ResponseEntity<FormaPagamento> editar(@RequestBody FormaPagamento formaPagamento) {
		return ResponseEntity.status(200).body(formaPagamentoService.editar(formaPagamento));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<?> excluir(@PathVariable Integer id) {
		formaPagamentoService.excluir(id);
		return ResponseEntity.status(204).build();
	}
	
	
	/*@ResponseStatus(HttpStatus.BAD_REQUEST)
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public Map<String, String> handleValidationException(MethodArgumentNotValidException ex){
		Map<String, String> errors = new HashMap<>();
		
		ex.getBindingResult().getAllErrors().forEach((error) -> {
			String fieldName = ((FieldError) error).getField();
			String errorMessage = error.getDefaultMessage();
			errors.put(fieldName, errorMessage);
		});
		
		return errors;
	}*/
}
