package br.com.mybar.project.controllers;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.mybar.project.DTOs.ItemDaContaDto;
import br.com.mybar.project.models.Conta;
import br.com.mybar.project.models.GlobalExceptionHandler.ErroResponse;
import br.com.mybar.project.models.ItemDaConta;
import br.com.mybar.project.models.ItemDeCardapio;
import br.com.mybar.project.models.Usuario;
import br.com.mybar.project.services.ContaService;
import br.com.mybar.project.services.ItemDaContaService;
import br.com.mybar.project.services.ItemDeCardapioService;
import br.com.mybar.project.services.UsuarioService;

@RestController
@CrossOrigin("*")
@RequestMapping("/contas/{num}/itens")
public class ItemDaContaController {

	private ItemDaContaService itemDaContaService;
	private UsuarioService usuarioService;
	private ContaService contaService;
	private ItemDeCardapioService cardapioService;

	public ItemDaContaController(ItemDaContaService itemDaContaService, UsuarioService usuarioService,
			ItemDeCardapioService cardapioService, ContaService contaService) {
		this.itemDaContaService = itemDaContaService;
		this.usuarioService = usuarioService;
		this.cardapioService = cardapioService;
		this.contaService = contaService;
	}

	@GetMapping
	public ResponseEntity<List<ItemDaConta>> buscar(
			@PathVariable Integer num,
			@RequestParam(required = false) String cliente_nome,
			@RequestParam(required = false) String status,
			@RequestParam(required = false) Boolean cozinha) {
		
			if (cliente_nome != null) cliente_nome = (cliente_nome.isBlank() ? null: cliente_nome.trim());
			if (status != null) status = (status.isBlank() ? null: status.trim());
			
			return ResponseEntity.ok(itemDaContaService.buscar(num, cliente_nome, status, cozinha));
	}

	@PostMapping
	public ResponseEntity<ItemDaConta> criar(@PathVariable Integer num, @RequestBody ItemDaContaDto item_) {
		Conta conta = contaService.findById(num)
				.orElseThrow(() -> new NoSuchElementException("Conta não encontrada."));

		Integer cod_cardapio = item_.getCodigoItem();
		Usuario garcom_temp = item_.getGarcom();
		Integer quant = item_.getQuant();
	
		// Verifica item do cardápio
		ItemDeCardapio tipo = cardapioService.findById(cod_cardapio)
				.orElseThrow(() -> new NoSuchElementException("Item de cardápio não encontrado."));

		//Verifica senha do garçom
	    Usuario garcom = usuarioService.findByCod(garcom_temp.getCod())
	            .orElseThrow(() -> new NoSuchElementException("Garçom não encontrado."));
	    
	    usuarioService.checarUsuario(garcom, garcom_temp.getSenha(), "GARCOM");

		ItemDaConta item = new ItemDaConta();
		item.setDescricao(tipo.getDescricao());
		item.setConta(conta);
		item.setQuant(quant);
		
		item.setStatus("SOLICITADO");
		item.setData_solicitacao(LocalDate.now());
		item.setHora_solicitacao(LocalTime.now());
		
		item.setItemDeCardapio(tipo);
		item.setValor(tipo.getValor());
		item.setGarcomLancou(garcom);

		return ResponseEntity.status(201).body(itemDaContaService.criar(item));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> excluir(@PathVariable Integer id, @RequestBody Usuario usuario) {
		Usuario admin = usuarioService.findByCod(usuario.getCod()).orElseThrow(() -> new NoSuchElementException("Usuario não encontrado"));
		
		if (!"ADMINISTRADOR".equalsIgnoreCase(admin.getTipo())) {
			throw new IllegalArgumentException("Apenas um ADMINISTRADOR pode excluir itens da conta.");
		}

		if (!admin.checkSenha(usuario.getSenha())) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN)
					.body(new ErroResponse(
							403, "Senha de administrador incorreta.", java.time.LocalDateTime.now()));
		}

		itemDaContaService.excluir(id);
		return ResponseEntity.noContent().build();
	}
}