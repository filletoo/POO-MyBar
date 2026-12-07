package br.com.mybar.project.controllers;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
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
public class OperacaoController{

	private ItemDaContaService itemDaContaService;
	private UsuarioService usuarioService;
	private ContaService contaService;
	private TipoDeItemService tipoService;
	private ItemDeCardapioService cardapioService;
	
	public OperacaoController(ItemDaContaService itemDaContaService, UsuarioService usuarioService, 
			TipoDeItemService tipoService, ItemDeCardapioService cardapioService, ContaService contaService) {
		this.itemDaContaService = itemDaContaService;
		this.usuarioService = usuarioService;
		this.tipoService = tipoService;
		this.cardapioService = cardapioService;
		this.contaService = contaService;
	}
	
	@GetMapping("/cozinha/pedidos")
	public ResponseEntity<List<ItemDaConta>> buscarCozinhas( 
			@RequestParam(required = false) Integer conta,
		    @RequestParam(required = false) String status
		    ) {
		return ResponseEntity.status(200).body(itemDaContaService.buscar(conta, null, status, true));
	}
	
	@GetMapping("/entregas/pedidos")
	public ResponseEntity<List<ItemDaConta>> buscarEntregas( 
			@RequestParam(required = false) Integer conta,
			@RequestParam(required = false) String cliente,
		    @RequestParam(required = false) String status
		    ) {
		return ResponseEntity.status(200).body(itemDaContaService.buscar(conta, cliente, status, false));
	}
	
	//falta calcular a gorjeta
	//editar o status do item
	@PostMapping("/cozinha/pedidos/{id}/receber")
	public ResponseEntity<ItemDaConta> cozinhaReceber(
	        @PathVariable Integer id) {
		ItemDaConta item = itemDaContaService.findById(id).orElseThrow();
		String orgStatus = item.getStatus();
		
		Boolean permitido = orgStatus.equals("SOLICITADO"); 
							
		
		//salvar as datas e horas
		//verificar se é permitido fazer a mudança
		if (permitido) {

			item.setData_receb_cozinha(item.getData_receb_cozinha());
			item.setHora_receb_cozinha(item.getHora_receb_cozinha());
			
			item.setStatus("RECEBIDO");
			
			return ResponseEntity.ok(itemDaContaService.editar(item));
		}
		
		return ResponseEntity.status(422).build();
		
	}
	
	@PostMapping("/cozinha/pedidos/{id}/entregar")
	public ResponseEntity<ItemDaConta> conzinhaEntregar(
	        @PathVariable Integer id) {
		ItemDaConta item = itemDaContaService.findById(id).orElseThrow();
		String orgStatus = item.getStatus();
		
		Boolean permitido = orgStatus.equals("RECEBIDO"); 
							
		
		//salvar as datas e horas
		//verificar se é permitido fazer a mudança
		if (permitido) {

			item.setData_entrega_bar(item.getData_entrega_bar());
			item.setHora_entrega_bar(item.getHora_entrega_bar());
			
			item.setStatus("ENTREGUE");
			
			return ResponseEntity.ok(itemDaContaService.editar(item));
		}
		
		return ResponseEntity.status(422).build();
		
	}
	
	
	//falta calcular a gorjeta
	//editar o status do item
	@PostMapping("/entregas/pedidos/{id}/receber")
	public ResponseEntity<ItemDaConta> balcaoReceber(
	        @PathVariable Integer id) {
		ItemDaConta item = itemDaContaService.findById(id).orElseThrow();
		String orgStatus = item.getStatus();
		
		Boolean permitido = orgStatus.equals("SOLICITADO"); 
							
		
		//salvar as datas e horas
		//verificar se é permitido fazer a mudança
		if (permitido) {

			item.setData_receb_bar(item.getData_receb_bar());
			item.setHora_receb_bar(item.getHora_receb_bar());
			
			item.setStatus("RECEBIDO");
			
			return ResponseEntity.ok(itemDaContaService.editar(item));
		}
		
		return ResponseEntity.status(422).build();
		
	}
	
	@PostMapping("/entregas/pedidos/{id}/entregar")
	public ResponseEntity<ItemDaConta> balcaoEntregar(
	        @PathVariable Integer id, @RequestBody Map<String, Object> body) {
		ItemDaConta item = itemDaContaService.findById(id).orElseThrow();
		Integer codGarcom =  Integer.parseInt(body.get("codigoGarcom").toString());
		Integer codAtendente =  Integer.parseInt(body.get("codigoAtendente").toString());
		String senhaAtendente = body.get("senhaAtendente").toString();
							
		Usuario garcom = usuarioService.findByCod(codGarcom).orElseThrow();
		Usuario atendente = usuarioService.findByCod(codAtendente).orElseThrow();
		
		if (!(garcom.getTipo().equalsIgnoreCase("GARCOM"))) return null;
		if (!(atendente.getTipo().equalsIgnoreCase("ATENDENTE_BALCAO"))) return null;
		
		if (!(atendente.checkSenha(senhaAtendente))) return null;
		//salvar as datas e horas
		//verificar se é permitido fazer a mudança
		item.setData_entrega_bar(item.getData_entrega_bar());
		item.setHora_entrega_bar(item.getHora_entrega_bar());
		
		item.setStatus("ENTREGUE");
		item.setGarcomEntregou(garcom);
		return ResponseEntity.ok(itemDaContaService.editar(item));
		
	}
	/*@PutMapping("/{id}")
	public ResponseEntity<ItemDaConta> editar(@PathVariable Integer num, @RequestBody ItemDaContaDto item_) {
		ItemDaConta item = item_.getItemDaConta();
		//checa se ja existe
		if (itemDaContaService.findById(id) == null) return null;
		item.setId(id);
		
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
		conta.getItens().add(gorjeta);
		
		gorjeta.setValor_especial(gorjeta.getValor_especial() + valor_a_adicionar - valor_antigo);
		
		itemDaContaService.editar(gorjeta);
		
		item.setConta(conta);
		item.setStatus("solicitado");
		item.setItemDeCardapio(tipo);
		
		return ResponseEntity.status(201).body(itemDaContaService.editar(item));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<?> excluir(@PathVariable Integer id, @RequestBody Usuario usuario) {
		System.out.println(id);
		Usuario temp = usuarioService.buscaPorNome(usuario.getNome()).getFirst();
		
		//checa senha
		if (temp.checkSenha(usuario.getSenha())) {
			itemDaContaService.excluir(id);
			return ResponseEntity.status(204).build();
		}
		else return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
	}*/
	
}
