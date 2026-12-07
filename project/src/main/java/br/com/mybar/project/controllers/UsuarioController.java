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

import br.com.mybar.project.models.Conta;
import br.com.mybar.project.models.Usuario;
import br.com.mybar.project.services.UsuarioService;

@RestController
@CrossOrigin("*")
@RequestMapping("/usuarios")
public class UsuarioController{
	
	private UsuarioService usuarioService;
	
	public UsuarioController(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}
	
	/*@GetMapping
	public ResponseEntity<List<Usuario>> listar() {
		return ResponseEntity.status(200).body(usuarioService.listar());
	}*/
	
	@GetMapping("/codigo/{cod}")
	public ResponseEntity<Usuario> buscarPorCodigo(@PathVariable Integer cod) {
	    return usuarioService.findByCod(cod)
	            .map(ResponseEntity::ok)
	            .orElse(ResponseEntity.notFound().build());
	}
	
	@GetMapping
	public List<Usuario> buscar(
		    @RequestParam(required = false) String nome,
		    @RequestParam(required = false) Integer cod
		    ) {
		    return usuarioService.buscar(cod, nome);
			}
	
	@PostMapping
	public ResponseEntity<Usuario> criar(@RequestBody Usuario usuario) {
		if (!(usuarioService.findByCod(usuario.getCod()).isEmpty())) return null;
		
		return ResponseEntity.status(201).body(usuarioService.criar(usuario));
	}
	
	@PostMapping("/verificar-usuario")
	public Boolean checkUsuario(@RequestBody Usuario usuario) {
		List<Usuario> listTemp = usuarioService.buscaPorNome(usuario.getNome());
		if (listTemp.size() == 0) return false;
		else {
			Usuario temp = listTemp.getFirst();
		
			return temp.checkUsuario(usuario);
		}
		
	}
	
	@PutMapping
	public ResponseEntity<Usuario> editar(@RequestBody Usuario usuario) {
		if ((usuarioService.findByCod(usuario.getCod()).isEmpty())) return null;
		
		return ResponseEntity.status(200).body(usuarioService.editar(usuario));
	}
	
	@DeleteMapping("/{cod}")
	public ResponseEntity<?> excluir(@PathVariable Integer cod) {
		Usuario usuario = usuarioService.findByCod(cod).orElseThrow();
		
		if (usuario.getItensEntregues().size() != 0 || usuario.getContasAbertas().size() != 0
			|| usuario.getItensLancados().size() != 0 || usuario.getPagamentosLancados().size() != 0)
			return null;
		
		usuarioService.excluir(cod);
		return ResponseEntity.status(204).build();
	}
	
}
