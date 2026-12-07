package br.com.mybar.project.repositorys;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mybar.project.models.FormaPagamento;

public interface DAOFormaPagamento extends JpaRepository<FormaPagamento, Integer>{

}

