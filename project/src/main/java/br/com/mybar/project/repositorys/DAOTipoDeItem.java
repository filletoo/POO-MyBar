package br.com.mybar.project.repositorys;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mybar.project.models.TipoDeItem;

public interface DAOTipoDeItem extends JpaRepository<TipoDeItem, Integer>{

	List<TipoDeItem> findByDescricao(String desc);

}
