package br.com.mybar.project.repositorys;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mybar.project.models.Configuracao;

public interface DAOConfiguracao extends JpaRepository<Configuracao, Integer>{

}
