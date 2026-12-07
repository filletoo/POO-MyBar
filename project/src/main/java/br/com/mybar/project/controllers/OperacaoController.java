package br.com.mybar.project.controllers;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.mybar.project.models.ItemDaConta;
import br.com.mybar.project.models.Usuario;
import br.com.mybar.project.services.ItemDaContaService;
import br.com.mybar.project.services.UsuarioService;

@RestController
@CrossOrigin("*")
public class OperacaoController {

	private ItemDaContaService itemDaContaService;
	private UsuarioService usuarioService;

	public OperacaoController(ItemDaContaService itemDaContaService, UsuarioService usuarioService) {
		this.itemDaContaService = itemDaContaService;
		this.usuarioService = usuarioService;
	}

	@GetMapping("/cozinha/pedidos")
	public ResponseEntity<List<ItemDaConta>> buscarCozinhas(
			@RequestParam(required = false) Integer conta,
			@RequestParam(required = false) String status) {
		return ResponseEntity.ok(itemDaContaService.buscar(conta, null, status, true));
	}

	@GetMapping("/entregas/pedidos")
	public ResponseEntity<List<ItemDaConta>> buscarEntregas(
			@RequestParam(required = false) Integer conta,
			@RequestParam(required = false) String cliente,
			@RequestParam(required = false) String status) {
		return ResponseEntity.ok(itemDaContaService.buscar(conta, cliente, status, false));
	}

	@PostMapping("/cozinha/pedidos/{id}/receber")
	public ResponseEntity<ItemDaConta> cozinhaReceber(@PathVariable Integer id) {
		ItemDaConta item = itemDaContaService.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Pedido não encontrado."));

		if (!"SOLICITADO".equalsIgnoreCase(item.getStatus())) {
			throw new IllegalStateException(
					"Apenas pedidos com status SOLICITADO podem ser recebidos pela cozinha (status atual: "
							+ item.getStatus() + ").");
		}

		// Salvar as datas e horas
		item.setData_receb_cozinha(item.getData_receb_cozinha());
		item.setHora_receb_cozinha(item.getHora_receb_cozinha());
		item.setStatus("RECEBIDO");

		return ResponseEntity.ok(itemDaContaService.editar(item));
	}

	@PostMapping("/cozinha/pedidos/{id}/entregar")
	public ResponseEntity<ItemDaConta> cozinhaEntregar(@PathVariable Integer id) {
		ItemDaConta item = itemDaContaService.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Pedido não encontrado."));

		if (!"RECEBIDO".equalsIgnoreCase(item.getStatus())) {
			throw new IllegalStateException(
					"Apenas pedidos com status RECEBIDO podem ser entregues pela cozinha (status atual: "
							+ item.getStatus() + ").");
		}

		// Salvar as datas e horas
		item.setData_entrega_bar(item.getData_entrega_bar());
		item.setHora_entrega_bar(item.getHora_entrega_bar());
		item.setStatus("ENTREGUE");

		return ResponseEntity.ok(itemDaContaService.editar(item));
	}

	@PostMapping("/entregas/pedidos/{id}/receber")
	public ResponseEntity<ItemDaConta> balcaoReceber(@PathVariable Integer id) {
		ItemDaConta item = itemDaContaService.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Pedido não encontrado."));

		if (!"SOLICITADO".equalsIgnoreCase(item.getStatus())) {
			throw new IllegalStateException(
					"Apenas pedidos com status SOLICITADO podem ser recebidos no balcão (status atual: "
							+ item.getStatus() + ").");
		}

		// Salvar as datas e horas
		item.setData_receb_bar(item.getData_receb_bar());
		item.setHora_receb_bar(item.getHora_receb_bar());
		item.setStatus("EM_PREPARACAO");

		return ResponseEntity.ok(itemDaContaService.editar(item));
	}

	@PostMapping("/entregas/pedidos/{id}/entregar")
	public ResponseEntity<ItemDaConta> balcaoEntregar(
			@PathVariable Integer id, @RequestBody Map<String, Object> body) {
		ItemDaConta item = itemDaContaService.findById(id)
				.orElseThrow(() -> new NoSuchElementException("Pedido não encontrado."));

		if (!"EM_PREPARACAO".equalsIgnoreCase(item.getStatus())) {
			throw new IllegalStateException(
					"Apenas pedidos com status RECEBIDO podem ser entregues no balcão (status atual: "
							+ item.getStatus() + ").");
		}

		if (body.get("codigoGarcom") == null || body.get("codigoAtendente") == null || body.get("senhaAtendente") == null) {
			throw new IllegalArgumentException("Informe codigoGarcom, codigoAtendente e senhaAtendente.");
		}

		Integer codGarcom = Integer.parseInt(body.get("codigoGarcom").toString());
		Integer codAtendente = Integer.parseInt(body.get("codigoAtendente").toString());
		String senhaAtendente = body.get("senhaAtendente").toString();

		Usuario garcom = usuarioService.findByCod(codGarcom)
				.orElseThrow(() -> new NoSuchElementException("Garçom não encontrado."));
		Usuario atendente = usuarioService.findByCod(codAtendente)
				.orElseThrow(() -> new NoSuchElementException("Atendente não encontrado."));

		if (!"GARCOM".equalsIgnoreCase(garcom.getTipo())) {
			throw new IllegalArgumentException("O usuário informado não possui perfil de GARCOM.");
		}
		if (!"ATENDENTE_BALCAO".equalsIgnoreCase(atendente.getTipo())) {
			throw new IllegalArgumentException("O usuário informado não possui perfil de ATENDENTE_BALCAO.");
		}
		if (!atendente.checkSenha(senhaAtendente)) {
			throw new IllegalArgumentException("A senha do atendente está incorreta.");
		}

		// Salvar as datas e horas
		item.setData_entrega_bar(item.getData_entrega_bar());
		item.setHora_entrega_bar(item.getHora_entrega_bar());

		item.setStatus("ENTREGUE");
		item.setGarcomEntregou(garcom);
		item.setAtendenteEntregou(atendente);
		
		return ResponseEntity.ok(itemDaContaService.editar(item));
	}
}