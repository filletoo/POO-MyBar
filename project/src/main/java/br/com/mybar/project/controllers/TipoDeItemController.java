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

import br.com.mybar.project.models.GlobalExceptionHandler.ErroResponse;
import br.com.mybar.project.models.ItemDeCardapio;
import br.com.mybar.project.models.TipoDeItem;
import br.com.mybar.project.services.TipoDeItemService;

@RestController
@CrossOrigin("*")
@RequestMapping("/tipos-item")
public class TipoDeItemController {

	private TipoDeItemService tipoDeItemService;

	public TipoDeItemController(TipoDeItemService tipoDeItemService) {
		this.tipoDeItemService = tipoDeItemService;
	}

	@GetMapping("/all")
	public ResponseEntity<List<TipoDeItem>> listar() {
		return ResponseEntity.ok(tipoDeItemService.listar());
	}

	@GetMapping
	public List<TipoDeItem> busca(@RequestParam(required = false) String descricao) {
		if (descricao != null) descricao = (descricao.isBlank() ? null: descricao.trim());
		return tipoDeItemService.buscar(descricao);
	}

	@PostMapping
	public ResponseEntity<?> criar(@RequestBody TipoDeItem item) {
		// Não deixa criar com nome Gorjeta ou Entrada
		if ("Gorjeta".equalsIgnoreCase(item.getDescricao()) || "Entrada".equalsIgnoreCase(item.getDescricao())) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(new ErroResponse(400, "Não é permitido criar tipo de item com nome 'Gorjeta' ou 'Entrada'.", LocalDateTime.now()));
		}
		
		if (item.getCod() == null || item.getCod() < 0 || item.getCod() > 9999) 
			throw new IllegalArgumentException("O código deve ser um número entre 0 e 9999");
		
		if (item.getCod() != null && tipoDeItemService.findById(item.getCod()).isPresent()) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(new ErroResponse(409, "Já existe um tipo de item com o código " + item.getCod() + ".", LocalDateTime.now()));
		}

		return ResponseEntity.status(201).body(tipoDeItemService.criar(item));
	}

	@PutMapping
	public ResponseEntity<?> editar(@RequestBody TipoDeItem item) {
		if (item.getCod() == null || tipoDeItemService.findById(item.getCod()).isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ErroResponse(404, "Tipo de item não encontrado para edição.", LocalDateTime.now()));
		}
		
		if (item.getCod() == null || item.getCod() < 0 || item.getCod() > 9999) 
			throw new IllegalArgumentException("O código deve ser um número entre 0 e 9999");
		
		return ResponseEntity.ok(tipoDeItemService.editar(item));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> excluir(@PathVariable Integer id) {
		TipoDeItem item = tipoDeItemService.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Tipo de item não encontrado."));
		
		if (!item.getItensDeCardapio().isEmpty()) {
			item.setAtivo(false);
			tipoDeItemService.editar(item);
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(new ErroResponse(409, "Há itens de cardapio associados a este tipo de item e ele foi apenas desativado.", LocalDateTime.now()));
		}
		// Verifica se há itens de cardápio vinculados a contas
		for (ItemDeCardapio p : item.getItensDeCardapio()) {
			if (!p.getItensDaConta().isEmpty()) {
				item.setAtivo(false);
				tipoDeItemService.editar(item);
				return ResponseEntity.status(HttpStatus.CONFLICT)
						.body(new ErroResponse(409, "Há itens de contas associados a este tipo de item e ele foi apenas desativado.", LocalDateTime.now()));
			}
		}

		tipoDeItemService.excluir(id);
		return ResponseEntity.noContent().build();
	}
}