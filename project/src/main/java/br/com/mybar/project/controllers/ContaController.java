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

import br.com.mybar.project.DTOs.ContaDto;
import br.com.mybar.project.DTOs.PesquisaContaDto;
import br.com.mybar.project.models.Cliente;
import br.com.mybar.project.models.Conta;
import br.com.mybar.project.models.Usuario;
import br.com.mybar.project.services.ClienteService;
import br.com.mybar.project.services.ContaService;
import br.com.mybar.project.services.UsuarioService;

@RestController
@CrossOrigin("*")
@RequestMapping("/contas")
public class ContaController{
	
	private ContaService contaService;
	private UsuarioService usuarioService;
	private ClienteService clienteService;
	
	public ContaController(ContaService contaService, UsuarioService usuarioService, ClienteService clienteService) {
		this.contaService = contaService;
		this.usuarioService = usuarioService;
		this.clienteService = clienteService;
	}
	
	@GetMapping
	public List<Conta> buscar(
		    @RequestParam(required = false) Integer num,
		    @RequestParam(required = false) String cpf,
		    @RequestParam(required = false) String nome,
		    @RequestParam(required = false) Boolean status
		    ) {
		    return contaService.buscar(num, cpf, nome, status);
			}
	
	
	/*@GetMapping
	public ResponseEntity<List<Conta>> listar() {
		return ResponseEntity.status(200).body(contaService.listar());
	}*/

	@PostMapping
	public ResponseEntity<Conta> criar(@RequestBody Conta conta) {
		return ResponseEntity.status(201).body(contaService.criar(conta));
	}
	
	@PutMapping
	public Conta editar(@RequestBody ContaDto contaDto) {
		Usuario garcom = contaDto.getGarcom();
		System.out.println(garcom.getSenha());
		Conta conta = contaDto.getConta();
		Cliente cliente = contaDto.getCliente();
		conta.setCliente(cliente);
		clienteService.criar(cliente);
		
		Usuario garcom2 = usuarioService.findByCod(contaDto.getGarcom().getCod()).get();
		if (garcom.getSenha().equals(garcom2.getSenha())) {
			return contaService.editar(conta);
		}else{
			return null;
		}
		
	}
	
	@DeleteMapping("/{num}")
	public ResponseEntity<?> excluir(@PathVariable Integer num) {
		contaService.excluir(num);
		return ResponseEntity.status(204).build();
	}
	
	
	/*@ResponseStatus(HttpStatus.BAD_REQUEST)
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public Map<String, String> handleValidationException(MethodArgumentNotValidException ex){
		Map<String, String> errors = new HashMap<>();
		
		ex.getBindingResult().getAllErrors().forEach((error) -> {
			String fieldName = ((FieldError) error).getField();
			String errorMessage = error.getDefaultMessage();
			errors.put(fieldName, errorMessage);
		});
		
		return errors;
	}*/
}
