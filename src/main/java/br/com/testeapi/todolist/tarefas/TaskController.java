package br.com.testeapi.todolist.tarefas;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.config.Task;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;


@RestController
@RequestMapping("/task")
public class TaskController {

	private final TaskRepository taskRepository;
	
	//injeção de dependencia
	public TaskController(TaskRepository taskRepository) {
		this.taskRepository = taskRepository;
	}
	
	@PostMapping("/criarTask")
	public ResponseEntity<?> create(@RequestBody TaskModel taskModel, HttpServletRequest request){

		Long idUser = obterIdUsuario(request);

		if(idUser == null) {
			return erroAutenticacao();
		}

		if(taskModel.getStartAt() == null) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("A data de início é obrigatória.");
		}

		taskModel.setIdUser(idUser);
		taskModel.setId(null);

		TaskModel tarefaSalva = taskRepository.save(taskModel);

		System.out.println("Tarefa cadastrada para usuário ID: " + idUser);

		return ResponseEntity.status(HttpStatus.CREATED).body(tarefaSalva);
	}	
	
	@GetMapping("/listTask")
	public ResponseEntity<?> list(HttpServletRequest request){

		Long idUser = obterIdUsuario(request);

		if(idUser == null) {
			return erroAutenticacao();
		}

		List<TaskModel> tasks = taskRepository.findByIdUser(idUser);

		return ResponseEntity.ok(tasks);
	}

	@GetMapping("/buscar/{id}")
	public ResponseEntity<?> buscarPorId(
			@PathVariable Long id,
			HttpServletRequest request) {

		Long idUser = obterIdUsuario(request);

		if(idUser == null) {
			return erroAutenticacao();
		}

		Optional<TaskModel> tarefa = buscarTarefaDoUsuario(id, idUser);

		if(tarefa.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Tarefa não encontrada.");
		}

		return ResponseEntity.ok(tarefa.get());
	}
		
	@PutMapping("/atualizar/{id}")
	public ResponseEntity<?> update(
			@RequestBody TaskModel taskModel,
			HttpServletRequest request,
			@PathVariable Long id) {

		Long idUser = obterIdUsuario(request);

		if(idUser == null) {
			return erroAutenticacao();
		}

		Optional<TaskModel> tarefaExistente = buscarTarefaDoUsuario(id, idUser);

		if(tarefaExistente.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Tarefa não encontrada.");
		}

		if(taskModel.getStartAt() == null) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("A data de início é obrigatória.");
		}

		taskModel.setId(id);
		taskModel.setIdUser(idUser);

		TaskModel tarefaAtualizada = taskRepository.save(taskModel);

		return ResponseEntity.ok(tarefaAtualizada);
	}

	@DeleteMapping("/deletar/{id}")
	public ResponseEntity<?> deletar(
			@PathVariable Long id,
			HttpServletRequest request) {

		Long idUser = obterIdUsuario(request);

		if(idUser == null) {
			return erroAutenticacao();
		}

		Optional<TaskModel> tarefa = buscarTarefaDoUsuario(id, idUser);

		if(tarefa.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Tarefa não encontrada.");
		}

		taskRepository.delete(tarefa.get());

		return ResponseEntity.status(HttpStatus.OK).body("Tarefa deletada com sucesso!");
	}

	// MÉTODOS AUXILIARES

	private Long obterIdUsuario(HttpServletRequest request) {

		Object atributo = request.getAttribute("idUser");

		if(atributo instanceof Long) {
			return (Long) atributo;
		}

		return null;
	}

	private ResponseEntity<?> erroAutenticacao() {

		return ResponseEntity
				.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body("O filtro não informou o ID do usuário.");
	}

	private Optional<TaskModel> buscarTarefaDoUsuario(
			Long id,
			Long idUser) {

		return taskRepository.findByIdUser(idUser)
				.stream()
				.filter(tarefa -> id.equals(tarefa.getId()))
				.findFirst();
	}
}