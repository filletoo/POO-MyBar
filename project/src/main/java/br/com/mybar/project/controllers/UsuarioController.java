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
import br.com.mybar.project.models.Usuario;
import br.com.mybar.project.services.UsuarioService;

@RestController
@CrossOrigin("*")
@RequestMapping("/usuarios")
public class UsuarioController {

	private UsuarioService usuarioService;

	public UsuarioController(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	@GetMapping("/codigo/{cod}")
	public ResponseEntity<?> buscarPorCodigo(@PathVariable Integer cod) {
		return usuarioService.findByCod(cod)
				.<ResponseEntity<?>>map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(new ErroResponse(404, "Usuário não encontrado para o código informado.", LocalDateTime.now())));
	}

	@GetMapping
	public List<Usuario> buscar(
			@RequestParam(required = false) String nome,
			@RequestParam(required = false) Integer cod) {
		if (nome != null) nome = (nome.isBlank() ? null: nome.trim());
		List<Usuario> busca = usuarioService.buscar(cod, nome);
		for (Usuario c: busca) System.out.println("Usuario: " + c.getCod() + " Senha: " + c.getSenha() + " Tipo: " + c.getTipo());
		return busca;
	}

	@PostMapping
	public ResponseEntity<?> criar(@RequestBody Usuario usuario) {
		if (usuario.getCod() != null && usuarioService.findByCod(usuario.getCod()).isPresent()) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(new ErroResponse(409, "Já existe um usuário com o código " + usuario.getCod() + ".", LocalDateTime.now()));
		}
		
		if (usuario.getCod() < 0 || usuario.getCod() > 9999) 
			throw new IllegalArgumentException("O código deve ser um número entre 0 e 9999");
		
		if(usuarioService.validarSenha(usuario.getSenha(), usuario.getTipo())) {
			return ResponseEntity.status(201).body(usuarioService.criar(usuario));
		}else {
			if ("ADMINISTRADOR".equalsIgnoreCase(usuario.getTipo())){
				throw new IllegalArgumentException("A senha do administrador deve conter 8 ou mais digítos, letras, números e símbolos");
			}else {
				throw new IllegalArgumentException("A senha deve conter 4 digítos");
			}
		}
	}

	@PostMapping("/verificar-usuario")
	public Boolean checkUsuario(@RequestBody Usuario usuario) {
		List<Usuario> listTemp = usuarioService.buscaPorNome(usuario.getNome());
		if (listTemp.isEmpty()) return false;

		Usuario temp = listTemp.getFirst();
		return temp.checkUsuario(usuario);
	}

	@PutMapping
	public ResponseEntity<?> editar(@RequestBody Usuario usuario) {
		if (usuario.getCod() == null || usuarioService.findByCod(usuario.getCod()).isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ErroResponse(404, "Usuário não encontrado.", LocalDateTime.now()));
		}
		
		if (usuario.getCod() < 0 || usuario.getCod() > 9999) 
			throw new IllegalArgumentException("O código deve ser um número entre 0 e 9999");
		System.out.println("Tipo: " + usuario.getTipo() + ", Senha: " + usuario.getSenha());
		//checa o tipo de senha
		if(usuarioService.validarSenha(usuario.getSenha(), usuario.getTipo())) {
			return ResponseEntity.ok(usuarioService.editar(usuario));
		}else {
			if ("ADMINISTRADOR".equalsIgnoreCase(usuario.getTipo())){
				throw new IllegalArgumentException("A senha do administrador deve conter 8 ou mais digítos, letras, números e símbolos");
			}else {
				throw new IllegalArgumentException("A senha deve conter 4 digítos");
			}
		}
	}

	@DeleteMapping("/{cod}")
	public ResponseEntity<?> excluir(@PathVariable Integer cod) {
		Usuario usuario = usuarioService.findByCod(cod)
				.orElseThrow(() -> new NoSuchElementException("Usuário não encontrado."));
		
		//verifica se tem itens associados
		if (!usuario.getGarcomItensEntregues().isEmpty()
				|| !usuario.getContasAbertas().isEmpty()
				|| !usuario.getGarcomItensLancados().isEmpty()
				|| !usuario.getGarcomPagamentosLancados().isEmpty()
				|| !usuario.getAtendenteItensEntregues().isEmpty()) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(new ErroResponse(409, "Não é possível excluir um usuário que possui itens vinculados a ele.", LocalDateTime.now()));
		}

		usuarioService.excluir(cod);
		return ResponseEntity.noContent().build();
	}
}