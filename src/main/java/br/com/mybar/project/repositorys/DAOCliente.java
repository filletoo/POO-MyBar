package br.com.mybar.project.repositorys;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mybar.project.models.Cliente;

public interface DAOCliente extends JpaRepository<Cliente, String>{
	
}

