package br.com.mybar.project.controllers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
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
import br.com.mybar.project.models.GlobalExceptionHandler.ErroResponse;
import br.com.mybar.project.models.ItemDeCardapio;
import br.com.mybar.project.models.TipoDeItem;
import br.com.mybar.project.services.ItemDeCardapioService;
import br.com.mybar.project.services.TipoDeItemService;

@RestController
@CrossOrigin("*")
@RequestMapping("/cardapio")
public class ItemDeCardapioController {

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
			@RequestParam(required = false) Integer tipo_cod) {
		if (descricao != null) descricao = (descricao.isBlank() ? null: descricao.trim());
		return itemDeCardapioService.buscar(cod, descricao, tipo_cod);
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> findById(@PathVariable Integer id) {
		return itemDeCardapioService.findById(id)
				.<ResponseEntity<?>>map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(new ErroResponse(404, "Item de cardápio não encontrado.", LocalDateTime.now())));
	}

	@GetMapping("/all")
	public ResponseEntity<List<ItemDeCardapio>> listar() {
		return ResponseEntity.ok(itemDeCardapioService.listar());
	}

	@PostMapping
	public ResponseEntity<?> criar(@RequestBody ItemDeCardapioDto item_) {
		ItemDeCardapio item = item_.getItemDeCardapio();
		Integer cod_tipoDeItem = item_.getCod_tipoDeItem();

		// Não deixa criar com nome Gorjeta ou Entrada
		if ("Gorjeta".equalsIgnoreCase(item.getDescricao()) || "Entrada".equalsIgnoreCase(item.getDescricao())) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(new ErroResponse(400, "Não é permitido criar item com nome 'Gorjeta' ou 'Entrada'.", LocalDateTime.now()));
		}

		if (item.getCod() == null || item.getCod() < 0 || item.getCod() > 9999) {
			throw new IllegalArgumentException("O código deve ser um número entre 0 e 9999");
		}

		// Verifica se já não existe
		if (itemDeCardapioService.findById(item.getCod()).isPresent()) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(new ErroResponse(409, "Já existe um item de cardápio com o código " + item.getCod() + ".", LocalDateTime.now()));
		}

		TipoDeItem tipo = tipoDeItemService.findById(cod_tipoDeItem)
				.orElseThrow(() -> new NoSuchElementException("Tipo de item não encontrado."));
		item.setTipoItem(tipo);

		return ResponseEntity.status(201).body(itemDeCardapioService.criar(item));
	}

	@PutMapping
	public ResponseEntity<?> editar(@RequestBody ItemDeCardapioDto item_) {
		ItemDeCardapio item = item_.getItemDeCardapio();
		Integer cod_tipoDeItem = item_.getCod_tipoDeItem();

		if (item.getCod() == null || item.getCod() < 0 || item.getCod() > 9999) {
			throw new IllegalArgumentException("O código deve ser um número entre 0 e 9999");
		}
		
		// Não deixa criar com nome Gorjeta ou Entrada
		if ("Gorjeta".equalsIgnoreCase(item.getDescricao()) || "Entrada".equalsIgnoreCase(item.getDescricao())) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(new ErroResponse(400, "Não é permitido criar item com nome 'Gorjeta' ou 'Entrada'.", LocalDateTime.now()));
		}
				
		// Verifica se o item existe
		if (itemDeCardapioService.findById(item.getCod()).isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ErroResponse(404, "Item de cardápio não encontrado para edição.", LocalDateTime.now()));
		}

		TipoDeItem tipo = tipoDeItemService.findById(cod_tipoDeItem)
				.orElseThrow(() -> new NoSuchElementException("Tipo de item não encontrado."));
		item.setTipoItem(tipo);

		return ResponseEntity.ok(itemDeCardapioService.editar(item));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> excluir(@PathVariable Integer id) {
		ItemDeCardapio item = itemDeCardapioService.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Item de cardápio não encontrado."));

		// Verifica se está associado a alguma conta
		if (!item.getItensDaConta().isEmpty()) {
			item.setAtivo(false);
			itemDeCardapioService.editar(item);
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(new ErroResponse(409, "Item possui histórico em contas e foi apenas desativado.", LocalDateTime.now()));
		}

		itemDeCardapioService.excluir(id);
		return ResponseEntity.noContent().build();
	}
}