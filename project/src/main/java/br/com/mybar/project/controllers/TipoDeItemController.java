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

import br.com.mybar.project.models.TipoDeItem;
import br.com.mybar.project.services.TipoDeItemService;

@RestController
@CrossOrigin("*")
@RequestMapping("/tiposDeItem")
public class TipoDeItemController{
	
	private TipoDeItemService tipoDeItemService;
	
	public TipoDeItemController(TipoDeItemService tipoDeItemService) {
		this.tipoDeItemService = tipoDeItemService;
	}
	
	@GetMapping
	public ResponseEntity<List<TipoDeItem>> listar() {
		return ResponseEntity.status(200).body(tipoDeItemService.listar());
	}
	
	@GetMapping("/{desc}")
	public List<TipoDeItem> busca(@PathVariable String desc) {
		return tipoDeItemService.buscaPorDescricao(desc);
	}
	
	@PostMapping
	public ResponseEntity<TipoDeItem> criar(@RequestBody TipoDeItem tipoDeItem) {
		return ResponseEntity.status(201).body(tipoDeItemService.criar(tipoDeItem));
	}
	
	@PutMapping
	public ResponseEntity<TipoDeItem> editar(@RequestBody TipoDeItem tipoDeItem) {
		return ResponseEntity.status(200).body(tipoDeItemService.editar(tipoDeItem));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<?> excluir(@PathVariable Integer id) {
		tipoDeItemService.excluir(id);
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
