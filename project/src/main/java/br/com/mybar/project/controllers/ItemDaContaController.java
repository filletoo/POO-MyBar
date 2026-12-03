package br.com.mybar.project.controllers;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.mybar.project.DTOs.ItemDaContaDto;
import br.com.mybar.project.models.Cliente;
import br.com.mybar.project.models.Conta;
import br.com.mybar.project.models.ItemDaConta;
import br.com.mybar.project.models.ItemDeCardapio;
import br.com.mybar.project.models.TipoDeItem;
import br.com.mybar.project.models.Usuario;
import br.com.mybar.project.services.ContaService;
import br.com.mybar.project.services.ItemDaContaService;
import br.com.mybar.project.services.ItemDeCardapioService;
import br.com.mybar.project.services.TipoDeItemService;
import br.com.mybar.project.services.UsuarioService;

@RestController
@CrossOrigin("*")
@RequestMapping("/itensDeConta")
public class ItemDaContaController{

	private ItemDaContaService itemDaContaService;
	private UsuarioService usuarioService;
	private ContaService contaService;
	private TipoDeItemService tipoService;
	private ItemDeCardapioService cardapioService;
	
	public ItemDaContaController(ItemDaContaService itemDaContaService, UsuarioService usuarioService, 
			TipoDeItemService tipoService, ItemDeCardapioService cardapioService, ContaService contaService) {
		this.itemDaContaService = itemDaContaService;
		this.usuarioService = usuarioService;
		this.tipoService = tipoService;
		this.cardapioService = cardapioService;
		this.contaService = contaService;
	}
	
	@GetMapping
	public ResponseEntity<List<ItemDaConta>> buscar( 
			@RequestParam(required = false) Integer conta_num,
		    @RequestParam(required = false) String cliente_nome,
		    @RequestParam(required = false) String status,
		    @RequestParam(required = false) Boolean cozinha
		    ) {
		return ResponseEntity.status(200).body(itemDaContaService.buscar(conta_num, cliente_nome, status, cozinha));
	}
	
	//falta calcular a gorjeta
	@PostMapping
	public ResponseEntity<ItemDaConta> criar(@RequestBody ItemDaContaDto item_) {
		ItemDaConta item = item_.getItemDaConta();
		Cliente cliente = item_.getCliente();
		Conta conta_ = item_.getConta();
		Integer cod_cardapio = item_.getCod_cardapio();
		Usuario garcom = item_.getGarcom();
		
		//verifica tipo
		ItemDeCardapio tipo = cardapioService.findById(cod_cardapio).orElseThrow();
		
		//verifica se a conta existe
		List<Conta> contas = contaService.buscar(conta_.getNum(), cliente.getCpf(), cliente.getNome(), true);
		if (contas.size() == 0) return null;
		
		Conta conta = contas.getFirst();
		
		//verifica o garcom
		Usuario garcom2 = usuarioService.findByCod(garcom.getCod()).orElseThrow();
		
		if (garcom2.getTipo() != "garcom") return null;
		if (!(garcom.checkSenha(garcom2.getSenha()))) {
			return null;
		}
		
		List<ItemDaConta> gorjeta_ = itemDaContaService.findByDescricaoAndConta("gorjeta", conta.getNum());
		ItemDaConta gorjeta;
		float valor_a_adicionar = (item.getQuant()*tipo.getValor())*(tipo.getTipoItem().getGorjeta()/100);
		
		if (gorjeta_.size() == 0) {
			gorjeta = new ItemDaConta();
			gorjeta.setDescricao("gorjeta");
			gorjeta.setQuant(1);
			gorjeta.setConta(conta);
		}else {
			gorjeta = gorjeta_.getFirst();
			conta.getItensDaConta().add(gorjeta);
		}
		
		gorjeta.setValor_especial(gorjeta.getValor_especial() + valor_a_adicionar);
		conta.getItensDaConta().add(gorjeta);
		
		itemDaContaService.editar(gorjeta);
		
		item.setConta(conta);
		item.setStatus("solicitado");
		item.setItemDeCardapio(tipo);
		
		return ResponseEntity.status(201).body(itemDaContaService.criar(item));
	}
	
	//editar o status do item
	@PatchMapping("/cozinha/{cod}")
	public ResponseEntity<ItemDaConta> atualizarStatusCozinha(
	        @PathVariable Integer cod,
	        @RequestBody ItemDaConta item) {
		ItemDaConta original = itemDaContaService.findById(cod).orElseThrow();
		String orgStatus = original.getStatus();
		String novoStatus = item.getStatus();
		
		Boolean permitido = (novoStatus.equals("recebido") && orgStatus.equals("solicitado")) 
							|| (novoStatus.equals("entregue") && orgStatus.equals("recebido"));
		
		//salvar as datas e horas
		//verificar se é permitido fazer a mudança
		if (permitido) {
			if (novoStatus.equals("recebido")) {
				original.setData_receb_cozinha(item.getData_receb_cozinha());
				original.setHora_receb_cozinha(item.getHora_receb_cozinha());
			}
			else if (novoStatus.equals("entregue")) {
				original.setData_entrega_cozinha(item.getData_entrega_cozinha());
				original.setHora_entrega_cozinha(item.getHora_entrega_cozinha());
			}
			
			original.setStatus(novoStatus);
			
			return ResponseEntity.ok(itemDaContaService.editar(original));
		}
		
		return ResponseEntity.status(422).build();
		
	}
	
	@PatchMapping("/balcao/{cod}")
	public ResponseEntity<ItemDaConta> atualizarStatusBalcao(
	        @PathVariable Integer cod,
	        @RequestBody ItemDaConta item) {
		
		ItemDaConta original = itemDaContaService.findById(cod).orElseThrow();
		String orgStatus = original.getStatus();
		String novoStatus = item.getStatus();
		
		Boolean permitido = (novoStatus.equals("recebido") && orgStatus.equals("solicitado")) 
							|| (novoStatus.equals("entregue") && orgStatus.equals("recebido"));
		
		//salvar as datas e horas
		//verificar se é permitido fazer a mudança
		if (permitido) {
			if (novoStatus.equals("recebido")) {
				original.setData_receb_bar(item.getData_receb_bar());
				original.setHora_receb_bar(item.getHora_receb_bar());
			}
			else if (novoStatus.equals("entregue")) {
				original.setData_entrega_bar(item.getData_entrega_bar());
				original.setHora_entrega_bar(item.getHora_entrega_bar());
			}
			
			original.setStatus(novoStatus);
			
			return ResponseEntity.ok(itemDaContaService.editar(original));
		}
		
		return ResponseEntity.status(422).build();
		
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<ItemDaConta> editar(@PathVariable Integer id, @RequestBody ItemDaContaDto item_) {
		ItemDaConta item = item_.getItemDaConta();
		//checa se ja existe
		if (itemDaContaService.findById(id) == null) return null;
		item.setId(id);
		
		Cliente cliente = item_.getCliente();
		Conta conta_ = item_.getConta();
		Integer cod_cardapio = item_.getCod_cardapio();
		Usuario garcom = item_.getGarcom();
		
		//verifica tipo
		ItemDeCardapio tipo = cardapioService.findById(cod_cardapio).orElseThrow();
		
		//verifica se a conta existe
		List<Conta> contas = contaService.buscar(conta_.getNum(), cliente.getCpf(), cliente.getNome(), true);
		if (contas.size() == 0) return null;
		
		Conta conta = contas.getFirst();
		//verifica o garcom
		Usuario garcom2 = usuarioService.findByCod(garcom.getCod()).get();
		if (!(garcom2.checkUsuario(garcom))) return null;
		
		//calcular nova gorjeta
		ItemDaConta gorjeta;
		float valor_a_adicionar = (item.getQuant()*tipo.getValor())*(tipo.getTipoItem().getGorjeta()/100);
		ItemDaConta item_antigo = itemDaContaService.findById(id).get();
		float valor_antigo = item_antigo.getQuant() * (item_antigo.getItemDeCardapio().getTipoItem().getGorjeta()/100);
		List<ItemDaConta> gorjeta_ = itemDaContaService.findByDescricaoAndConta("gorjeta", conta.getNum());
		
		gorjeta = gorjeta_.getFirst();
		conta.getItensDaConta().add(gorjeta);
		
		gorjeta.setValor_especial(gorjeta.getValor_especial() + valor_a_adicionar - valor_antigo);
		
		itemDaContaService.editar(gorjeta);
		
		item.setConta(conta);
		item.setStatus("solicitado");
		item.setItemDeCardapio(tipo);
		
		return ResponseEntity.status(201).body(itemDaContaService.editar(item));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<?> excluir(@PathVariable Integer id, @RequestBody Usuario usuario) {
		Usuario temp = usuarioService.findByCod(usuario.getCod()).orElseThrow();
		
		//checa senha
		if (temp.checkSenha(usuario.getSenha())) {
			itemDaContaService.excluir(id);
			return ResponseEntity.status(204).build();
		}
		else return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
	}
	
}
