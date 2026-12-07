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

import br.com.mybar.project.DTOs.ItemDeCardapioDto;
import br.com.mybar.project.models.Conta;
import br.com.mybar.project.models.ItemDaConta;
import br.com.mybar.project.models.ItemDeCardapio;
import br.com.mybar.project.models.TipoDeItem;
import br.com.mybar.project.services.ItemDeCardapioService;
import br.com.mybar.project.services.TipoDeItemService;

@RestController
@CrossOrigin("*")
@RequestMapping("/cardapio")
public class ItemDeCardapioController{
	
	private ItemDeCardapioService itemDeCardapioService;
	private TipoDeItemService tipoDeItemService;
	
	public ItemDeCardapioController(ItemDeCardapioService itemDeCardapioService, TipoDeItemService tipoDeItemService) {
		this.itemDeCardapioService = itemDeCardapioService;
		this.tipoDeItemService = tipoDeItemService;
	}
	
	@GetMapping
	public List<ItemDeCardapio> buscar(
	        @RequestParam(required = false) Integer cod,
	        @RequestParam(required = false) String descricao,
	        @RequestParam(required = false) Integer tipo_cod
	) {
	    if (descricao != null && descricao.isBlank()) descricao = null;
	    return itemDeCardapioService.buscar(cod, descricao, tipo_cod);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<ItemDeCardapio> findById(Integer id) {
		return ResponseEntity.status(200).body(itemDeCardapioService.findById(id).get());
	}
	
	@GetMapping("/all")
	public ResponseEntity<List<ItemDeCardapio>> listar() {
		return ResponseEntity.status(200).body(itemDeCardapioService.listar());
	}

	@PostMapping
	public ResponseEntity<ItemDeCardapio> criar(@RequestBody ItemDeCardapioDto item_) {
		ItemDeCardapio item = item_.getItemDeCardapio();
		Integer cod_tipoDeItem = item_.getCod_tipoDeItem();
		
		//nao deixa criar como nome gorjeta ou entrada
		if (item.getDescricao().equalsIgnoreCase("Gorjeta") || 
				item.getDescricao().equalsIgnoreCase("Entrada")) return null;
		
		//verifica se ja nao existe
		if (!(itemDeCardapioService.findById(item.getCod()).isEmpty())) return null;
			
		TipoDeItem tipo = tipoDeItemService.findById(cod_tipoDeItem).orElseThrow();
		item.setTipoItem(tipo);
		
		return ResponseEntity.status(201).body(itemDeCardapioService.criar(item));
	}
	
	@PutMapping
	public ResponseEntity<ItemDeCardapio> editar(@RequestBody ItemDeCardapioDto item_) {
		ItemDeCardapio item = item_.getItemDeCardapio();
		Integer cod_tipoDeItem = item_.getCod_tipoDeItem();
		
		//verifica se ja nao existe
		if (itemDeCardapioService.findById(item.getCod()).isEmpty()) System.out.println("nao existe");
		
		TipoDeItem tipo = tipoDeItemService.findById(cod_tipoDeItem).orElseThrow();
		item.setTipoItem(tipo);
		
		return ResponseEntity.status(201).body(itemDeCardapioService.editar(item));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<?> excluir(@PathVariable Integer id) {
		ItemDeCardapio item = itemDeCardapioService.findById(id).orElseThrow();
		
		//verifica se nao ta associado com alguem
		if (item.getItensDaConta().size() != 0) {
			item.setAtivo(false);
			return null;
		}
		
		itemDeCardapioService.excluir(id);
		return ResponseEntity.status(204).build();
	}
	
}
