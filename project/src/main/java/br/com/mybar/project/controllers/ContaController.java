package br.com.mybar.project.controllers;

import java.util.List;
import java.util.Optional;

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

import br.com.mybar.project.DTOs.ContaDto;
import br.com.mybar.project.DTOs.PagamentosDto;
import br.com.mybar.project.models.Cliente;
import br.com.mybar.project.models.Configuracao;
import br.com.mybar.project.models.Conta;
import br.com.mybar.project.models.FormaPagamento;
import br.com.mybar.project.models.ItemDaConta;
import br.com.mybar.project.models.ItemDeCardapio;
import br.com.mybar.project.models.Usuario;
import br.com.mybar.project.services.ClienteService;
import br.com.mybar.project.services.ConfiguracaoService;
import br.com.mybar.project.services.ContaService;
import br.com.mybar.project.services.FormaPagamentoService;
import br.com.mybar.project.services.ItemDaContaService;
import br.com.mybar.project.services.UsuarioService;

@RestController
@CrossOrigin("*")
@RequestMapping("/contas")
public class ContaController{
	
	private ContaService contaService;
	private UsuarioService usuarioService;
	private ClienteService clienteService;
	private FormaPagamentoService pagamentoService;
	private ItemDaContaService itemDaContaService;
	private ConfiguracaoService configService;
	
	public ContaController(ContaService contaService, UsuarioService usuarioService, ClienteService clienteService, 
			FormaPagamentoService pagamentoService, ItemDaContaService itemDaContaService, ConfiguracaoService configService) {
		this.contaService = contaService;
		this.usuarioService = usuarioService;
		this.clienteService = clienteService;
		this.pagamentoService = pagamentoService;
		this.itemDaContaService = itemDaContaService;
		this.configService = configService;
	}
	
	@GetMapping
	public List<Conta> buscar(
		    @RequestParam(required = false) Integer num,
		    @RequestParam(required = false) String cpf,
		    @RequestParam(required = false) String nome,
		    @RequestParam(required = false) Boolean status
		    ) {
			if (cpf != null && cpf.isEmpty()) cpf = null;
			if (nome != null && nome.isEmpty()) nome = null;
		    return contaService.buscar(num, cpf, nome, status);
			}
	
	@GetMapping("/pagamentos/{id}")
	public PagamentosDto calcularPagamentos(@PathVariable Integer id) {
		Optional<Conta> conta_ = contaService.findById(id);
		
		if (conta_.get() != null) {
			Conta conta = conta_.get();
			float total_pago = 0;
			float total_itens = 0;
			
			for (FormaPagamento p: conta.getFormasPagamento()) {
				total_pago += p.getValor();
			}
			
			for (ItemDaConta p: conta.getItens()) {
				ItemDeCardapio itemDeCardapio = p.getItemDeCardapio();
				if (itemDeCardapio != null) {
					total_itens += itemDeCardapio.getValor() * p.getQuant();
				}
			}
			
			return new PagamentosDto(total_pago, total_itens);
		}
		return null;
		
	}

	@PostMapping
	public void criar(@RequestBody ContaDto contaDto) {
		Usuario garcom = contaDto.getGarcom();
		garcom.setTipo("GARCOM");
		Conta conta = contaDto.getConta();
		conta.setStatus(true);
		Cliente cliente = contaDto.getCliente();
		
		//verifica Senha do garcom
		Usuario garcom2 = usuarioService.findByCod(contaDto.getGarcom().getCod()).get();
		if (!(garcom2.checkUsuario(garcom))) return;
		
		//verifica se ja nao existe
		if (!(contaService.findById(conta.getNum()).isEmpty())) return;
		if (!(clienteService.findByCpf(cliente.getCpf()).isEmpty())) return;
		
		ItemDaConta entrada = new ItemDaConta();
		Configuracao config = configService.getAll().getLast();
		
		float entrada_valor;
		if (cliente.getSexo().equalsIgnoreCase("MASCULINO")) {
			entrada_valor = config.getValor_ingresso_masc();
		}else {
			entrada_valor = config.getValor_ingresso_fem();
		}
		
		entrada.setDescricao("Entrada");
		entrada.setQuant(1);
		entrada.setValor_especial(entrada_valor);
		entrada.setAtivo(true);
		conta.setCliente(cliente);
		entrada.setConta(conta);
		
		clienteService.criar(cliente);
		contaService.criar(conta);
		itemDaContaService.criar(entrada);
	}
	
	// ver melhor Depois
	@PutMapping
	public Conta editar(@RequestBody ContaDto contaDto) {
		Usuario garcom = contaDto.getGarcom();
		Conta conta = contaDto.getConta();
		Cliente cliente = contaDto.getCliente();
		
		//verifica Senha do garcom
		Usuario garcom2 = usuarioService.findByCod(contaDto.getGarcom().getCod()).get();
		if (!(garcom2.checkUsuario(garcom))) return null;
		
		//verifica se existe
		if (contaService.findById(conta.getNum()).get() == null) return null;
		
		conta.setCliente(cliente);
		clienteService.editar(cliente);
		
		return contaService.criar(conta);
		
	}
	
	@PostMapping("/{num}/fechar")
	public ResponseEntity<Conta> fechar(@PathVariable Integer num) {
		Conta conta = contaService.findById(num).orElseThrow();

		conta.setStatus(false);
		for (ItemDaConta i: conta.getItens()) {
			i.setAtivo(false);
		}
		return ResponseEntity.status(201).body(contaService.editar(conta));
	}
	
	@DeleteMapping("/{num}")
	public ResponseEntity<?> excluir(@PathVariable Integer num) {
		Conta conta = contaService.findById(num).orElseThrow();
		
		//verifica se ta aberta ou se ainda tem itens
		if (conta.getStatus() == true) return null;
		for (ItemDaConta i: conta.getItens()) {
			if (i.getValor_especial() == null || i.getValor_especial() == 0) {
				if (i.getAtivo()) return null;
			}
		}
		
		contaService.excluir(num);
		return ResponseEntity.status(204).build();
	}
	
}
