package br.com.mybar.project.controllers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import org.springframework.web.bind.annotation.RestController;

import br.com.mybar.project.DTOs.FormaPagamentoDto;
import br.com.mybar.project.models.GlobalExceptionHandler.ErroResponse;
import br.com.mybar.project.models.Cliente;
import br.com.mybar.project.models.Configuracao;
import br.com.mybar.project.models.Conta;
import br.com.mybar.project.models.FormaPagamento;
import br.com.mybar.project.models.ItemDaConta;
import br.com.mybar.project.models.Usuario;
import br.com.mybar.project.services.ConfiguracaoService;
import br.com.mybar.project.services.ContaService;
import br.com.mybar.project.services.FormaPagamentoService;
import br.com.mybar.project.services.ItemDaContaService;
import br.com.mybar.project.services.UsuarioService;

@RestController
@CrossOrigin("*")
public class PagamentoController {

	private FormaPagamentoService formaPagamentoService;
	private UsuarioService usuarioService;
	private ContaService contaService;
	private ConfiguracaoService configService;
	private ItemDaContaService itemDaContaService;

	public PagamentoController(FormaPagamentoService formaPagamentoService, UsuarioService usuarioService,
			ContaService contaService, ConfiguracaoService configService, ItemDaContaService itemDaContaService) {
		this.formaPagamentoService = formaPagamentoService;
		this.usuarioService = usuarioService;
		this.contaService = contaService;
		this.configService = configService;
		this.itemDaContaService = itemDaContaService;
	}

	@GetMapping("/contas/{num}/fechamento")
	public ResponseEntity<?> resumoFechamento(@PathVariable Integer num) {
		Conta conta = contaService.findById(num)
				.orElseThrow(() -> new NoSuchElementException("Conta não encontrada."));
		
		Map<String, Object> resumo = new LinkedHashMap<>();
		
		calcularEntrada(num);
		calcularGorjeta(num);
		
		//recupera a conta de novo para atualizar
		conta = contaService.findById(num).get(); 
		
		Float valor_total = 0f, total_pagamentos = 0f;
		for (ItemDaConta i : conta.getItens()) {
			valor_total += (i.getValor()) * i.getQuant();
		}

		for (FormaPagamento p : conta.getFormasPagamento()) {
			total_pagamentos += p.getValor();
		}

		resumo.put("valorTotal", valor_total);
		resumo.put("totalPagamentos", total_pagamentos);
		resumo.put("itensFechamento", conta.getItens());
		resumo.put("pagamentos", conta.getFormasPagamento());
		return ResponseEntity.ok(resumo);
	}

	public ItemDaConta calcularEntrada(Integer conta_num) {
		Conta conta = contaService.findById(conta_num)
				.orElseThrow(() -> new NoSuchElementException("Conta não encontrada."));
		Cliente cliente = conta.getCliente();

		List<Configuracao> configs = configService.getAll();
		if (configs == null || configs.isEmpty()) {
			throw new IllegalStateException("A configuração não pôde ser encontrada");
		}
		Configuracao config = configs.getFirst();

		float entrada_valor;
		if ("MASCULINO".equalsIgnoreCase(cliente.getSexo())) {
			entrada_valor = config.getValor_ingresso_masc();
		} else {
			entrada_valor = config.getValor_ingresso_fem();
		}

		ItemDaConta entrada;
		List<ItemDaConta> entradas = itemDaContaService.findByDescricaoAndConta("Entrada", conta_num);
		if (entradas.isEmpty()) {
			entrada = new ItemDaConta();
			entrada.setDescricao("Entrada");
			entrada.setQuant(1);
			entrada.setConta(conta);
		} else {
			entrada = entradas.getFirst();
		}

		entrada.setValor(entrada_valor);
		return itemDaContaService.editar(entrada);
	}

	public ItemDaConta calcularGorjeta(Integer conta_num) {
		Conta conta = contaService.findById(conta_num)
				.orElseThrow(() -> new NoSuchElementException("Conta não encontrada"));

		Float gorjeta_valor = 0f;
		ItemDaConta gorjeta;
		
		List<ItemDaConta> gorjetas = itemDaContaService.findByDescricaoAndConta("Gorjeta", conta_num);
		if (gorjetas.isEmpty()) {
			gorjeta = new ItemDaConta();
			gorjeta.setDescricao("Gorjeta");
			gorjeta.setQuant(1);
			gorjeta.setConta(conta);
		} else {
			gorjeta = gorjetas.getFirst();
		}

		for (ItemDaConta i : conta.getItens()) {
			if (!(i.getDescricao().equalsIgnoreCase("Entrada") || i.getDescricao().equalsIgnoreCase("Gorjeta"))) {
				gorjeta_valor += (i.getValor() * i.getQuant()) * (i.getItemDeCardapio().getTipoItem().getGorjeta() / 100);
			}
		}

		gorjeta.setValor(gorjeta_valor);
		return itemDaContaService.editar(gorjeta);
	}

	@PostMapping("/contas/{num}/pagamentos")
	public ResponseEntity<FormaPagamento> criar(@PathVariable Integer num, @RequestBody FormaPagamentoDto formaPagamentoDto) {
		Conta conta = contaService.findById(num)
				.orElseThrow(() -> new NoSuchElementException("Conta não encontrada."));

		Usuario garcom_temp = formaPagamentoDto.getGarcom();
		Float valor = formaPagamentoDto.getValor();
		String forma = formaPagamentoDto.getForma();

		// Verifica senha do garçom
	    Usuario garcom = usuarioService.findByCod(garcom_temp.getCod())
	            .orElseThrow(() -> new NoSuchElementException("Garçom não encontrado."));
	    
	    usuarioService.checarUsuario(garcom, garcom_temp.getSenha(), "GARCOM");

		FormaPagamento novo_pagamento = new FormaPagamento();
		novo_pagamento.setValor(valor);
		novo_pagamento.setForma(forma);
		novo_pagamento.setConta(conta);
		novo_pagamento.setQuemLancou(garcom);

		return ResponseEntity.status(201).body(formaPagamentoService.criar(novo_pagamento));
	}

	@PutMapping("/{id}")
	public ResponseEntity<FormaPagamento> editar(@PathVariable Integer id, @RequestBody FormaPagamento formaPagamento) {
		// Checa se o pagamento existe
		contaService.findById(formaPagamento.getConta().getNum())
				.orElseThrow(() -> new NoSuchElementException("Conta não encontrada."));
		
		if (formaPagamentoService.findById(id).isEmpty()) {
			throw new NoSuchElementException("Pagamento não encontrado.");
		}
		
		formaPagamento.setId(id);

		// Checa se a conta existe
		if (formaPagamento.getConta() == null || formaPagamento.getConta().getNum() == null) {
			throw new IllegalArgumentException("Conta do pagamento não informada.");
		}
		

		return ResponseEntity.ok(formaPagamentoService.editar(formaPagamento));
	}
	
	@SuppressWarnings("unchecked")
	@PostMapping("contas/{num}/fechar")
	public ResponseEntity<Conta> fechar(@PathVariable Integer num) {
	    Conta conta = contaService.findById(num)
	            .orElseThrow(() -> new NoSuchElementException("Conta não encontrada."));

	    //checa se tem itens em preparação
	    for (ItemDaConta i : conta.getItens()) {
	    	if (i.getStatus() != null) {
		        if (!i.getStatus().equalsIgnoreCase("ENTREGUE")) {
		        	throw new IllegalStateException("A conta ainda possui itens em preparação");
		        }
	    	}
	    }
	    
	    //olhar se o pagamento bate
	    Map<String, Object> resumo = (Map<String, Object>) resumoFechamento(num).getBody();
	    
	    if (Float.compare((Float) resumo.get("valorTotal"), (Float) resumo.get("totalPagamentos")) != 0)
	    	throw new IllegalStateException("A conta não pode ser fechada se o pagamento não bater");
	    
	    conta.setStatus(false);
	    for (ItemDaConta i : conta.getItens()) {
	        i.setAtivo(false);
	        itemDaContaService.editar(i);
	    }
	    return ResponseEntity.status(201).body(contaService.editar(conta));
	}
	
	@DeleteMapping("/contas/{num}/pagamentos/{id}")
	public ResponseEntity<?> excluir(@PathVariable Integer num, @PathVariable Integer id, @RequestBody Usuario usuario) {
		Usuario admin = usuarioService.findByCod(usuario.getCod()).orElseThrow(() -> new NoSuchElementException("Usuario não encontrado"));
		
		if (!"ADMINISTRADOR".equalsIgnoreCase(admin.getTipo())) {
			throw new IllegalArgumentException("Apenas um ADMINISTRADOR pode excluir itens da conta.");
		}

		if (!admin.checkSenha(usuario.getSenha())) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN)
					.body(new ErroResponse(
							403, "Senha de administrador incorreta.", java.time.LocalDateTime.now()));
		}

		formaPagamentoService.excluir(id);
		return ResponseEntity.noContent().build();
	}
}