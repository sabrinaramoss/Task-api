package br.com.testeapi.todolist.tarefas;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<TaskModel, Long>{
	
	List<TaskModel> findByIdUser(Long idUser);

}
