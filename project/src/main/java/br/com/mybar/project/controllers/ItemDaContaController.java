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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.mybar.project.models.ItemDaConta;
import br.com.mybar.project.services.ItemDaContaService;

@RestController
@CrossOrigin("*")
@RequestMapping("/itensDeConta")
public class ItemDaContaController{

	private ItemDaContaService itemDaContaService;
	
	public ItemDaContaController(ItemDaContaService itemDaContaService) {
		this.itemDaContaService = itemDaContaService;
	}
	
	@GetMapping
	public ResponseEntity<List<ItemDaConta>> buscar( 
			@RequestParam(required = false) Integer conta_num,
		    @RequestParam(required = false) String cliente_nome,
		    @RequestParam(required = false) String status
		    ) {
		return ResponseEntity.status(200).body(itemDaContaService.buscar(conta_num, cliente_nome, status));
	}
	
	/*@GetMapping
	public ResponseEntity<List<ItemDaConta>> findById(Integer id) {
		return ResponseEntity.status(200).body(itemDaContaService.listar());
	}

	@PostMapping
	public ResponseEntity<ItemDaConta> criar(@RequestBody ItemDaConta itemDaConta) {
		return ResponseEntity.status(201).body(itemDaContaService.criar(itemDaConta));
	}
	
	@PutMapping
	public ResponseEntity<ItemDaConta> editar(@RequestBody ItemDaConta itemDaConta) {
		return ResponseEntity.status(200).body(itemDaContaService.editar(itemDaConta));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<?> excluir(@PathVariable Integer id) {
		itemDaContaService.excluir(id);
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
