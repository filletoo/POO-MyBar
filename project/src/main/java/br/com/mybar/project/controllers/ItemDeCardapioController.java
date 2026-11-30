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

import br.com.mybar.project.models.ItemDeCardapio;
import br.com.mybar.project.services.ItemDeCardapioService;

@RestController
@CrossOrigin("*")
@RequestMapping("/itensDeCardapio")
public class ItemDeCardapioController{
	
	private ItemDeCardapioService itemDeCardapioService;
	
	public ItemDeCardapioController(ItemDeCardapioService itemDeCardapioService) {
		this.itemDeCardapioService = itemDeCardapioService;
	}
	
	@GetMapping
	public ResponseEntity<List<ItemDeCardapio>> listar() {
		return ResponseEntity.status(200).body(itemDeCardapioService.listar());
	}
	
	/*@GetMapping
	public ResponseEntity<List<ItemDeCardapio>> findById(Integer id) {
		return ResponseEntity.status(200).body(itemDeCardapioService.listar());
	}

	@PostMapping
	public ResponseEntity<ItemDeCardapio> criar(@RequestBody ItemDeCardapio itemDeCardapio) {
		return ResponseEntity.status(201).body(itemDeCardapioService.criar(itemDeCardapio));
	}
	
	@PutMapping
	public ResponseEntity<ItemDeCardapio> editar(@RequestBody ItemDeCardapio itemDeCardapio) {
		return ResponseEntity.status(200).body(itemDeCardapioService.editar(itemDeCardapio));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<?> excluir(@PathVariable Integer id) {
		itemDeCardapioService.excluir(id);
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
