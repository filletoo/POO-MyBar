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

import br.com.mybar.project.models.ItemDeCardapio;
import br.com.mybar.project.models.TipoDeItem;
import br.com.mybar.project.services.TipoDeItemService;

@RestController
@CrossOrigin("*")
@RequestMapping("/tipos-item")
public class TipoDeItemController{
	
	private TipoDeItemService tipoDeItemService;
	
	public TipoDeItemController(TipoDeItemService tipoDeItemService) {
		this.tipoDeItemService = tipoDeItemService;
	}
	
	@GetMapping("/all")
	public ResponseEntity<List<TipoDeItem>> listar() {
		return ResponseEntity.status(200).body(tipoDeItemService.listar());
	}
	
	@GetMapping
	public List<TipoDeItem> busca(@RequestParam(required = false) String descricao) {
		if (descricao != null && descricao.isBlank()) descricao = null;
		return tipoDeItemService.buscar(descricao);
	}
	
	@PostMapping
	public ResponseEntity<TipoDeItem> criar(@RequestBody TipoDeItem item) {
		//nao deixa criar como nome gorjeta ou entrada
		if (item.getDescricao().equalsIgnoreCase("Gorjeta") || 
				item.getDescricao().equalsIgnoreCase("Entrada")) return null;
		
		if (!(tipoDeItemService.findById(item.getCod()).isEmpty())) return null;
		
		return ResponseEntity.status(201).body(tipoDeItemService.criar(item));
	}
	
	@PutMapping
	public ResponseEntity<TipoDeItem> editar(@RequestBody TipoDeItem item) {
		//verifica se ja existe item com esse codigo
		if (tipoDeItemService.findById(item.getCod()).isEmpty()) return null;
		
		return ResponseEntity.status(201).body(tipoDeItemService.editar(item));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<?> excluir(@PathVariable Integer id) {
		TipoDeItem item = tipoDeItemService.findById(id).get();
		if (item == null) return null;
		
		//verifica se nao ta associado com alguem
		for (ItemDeCardapio p: item.getItensDeCardapio()) {
			if (p.getItensDaConta().size() != 0) {
				item.setAtivo(false);
				return null;
			}
		}
		
		tipoDeItemService.excluir(id);
		return ResponseEntity.status(204).build();
	}
	
}
