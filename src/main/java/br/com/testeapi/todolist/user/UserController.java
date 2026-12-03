package br.com.testeapi.todolist.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import at.favre.lib.crypto.bcrypt.BCrypt;

@RestController
@RequestMapping("/usuario")
public class UserController {
	
	
	//UserRepository: tipo da variável. É uma interface responsável por fornecer métodos para acessar e manipular os dados dos usuários no banco de dados.
	//repository: nome da variável que representa o repositório.
	@Autowired
	private UserRepository repository;
	
	
	@GetMapping("/chamarUser/{id}")
	public ResponseEntity<?> chamarUsuario(@PathVariable Long id) {  	//id funciona como uma variável que guarda o valor recebido da URL para que outras instruções do método possam utilizá-lo.
		var chamarUser = this.repository.findById(id);
		return ResponseEntity.status(HttpStatus.OK).body(chamarUser);
	}
	
	@GetMapping("/listar")
	public ResponseEntity<?> listarUsuario() {
		var todos = this.repository.findAll();	
		return ResponseEntity.status(HttpStatus.OK).body(todos);		
	}
	
	
	@PostMapping("/criar")
	public ResponseEntity<?> create(@RequestBody UserModel userModel) {
		if(userModel.getSenha() == null || userModel.getSenha().isBlank()) {
			return ResponseEntity.badRequest().body("A senha é obrigatória");
		}
		String senhaCriptografada = BCrypt.withDefaults().hashToString(12, userModel.getSenha().toCharArray());
		userModel.setSenha(senhaCriptografada);
		var createdUser = this.repository.save(userModel);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
		
	}
	
	@DeleteMapping("/deletar/{id}")
	public ResponseEntity<?> deletar(@PathVariable Long id) {
		this.repository.deleteById(id);
		return ResponseEntity.status(HttpStatus.OK).body("usuario deletado");
	}
	
	
	@PutMapping("/atualizar/{id}")
	public ResponseEntity<?> atualizar(@PathVariable("id") Long id, @RequestBody UserModel userModel){
		var modificado = this.repository.findById(id);
		
		if(modificado.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario nao encontrado.");			
		}
		
		UserModel userExistente = modificado.get();
		userExistente.setNome(userModel.getNome());
		userExistente.setEmail(userModel.getEmail());
		userExistente.setIdade(userModel.getIdade());
		
		if (userModel.getSenha() != null) {
			if(userModel.getSenha().isBlank()) {
				return ResponseEntity.badRequest().body("A nova senha não pode ser vazia");
			}
			
		String novaSenhaCriptografada = BCrypt.withDefaults().hashToString(12, userModel.getSenha().toCharArray());
		userExistente.setSenha(novaSenhaCriptografada);		
		}
		
		UserModel userAtualizado = repository.save(userExistente);
		return ResponseEntity.ok(userAtualizado);
	
	}
	
}



