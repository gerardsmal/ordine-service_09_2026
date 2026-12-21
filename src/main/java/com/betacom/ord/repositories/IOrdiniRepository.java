package com.betacom.ord.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.ord.enums.StatoPagamento;
import com.betacom.ord.models.Ordini;

public interface IOrdiniRepository extends  JpaRepository<Ordini, Integer>{
	Boolean existsByUtenteIDAndStatusPagamento(Integer utenteID, StatoPagamento stato);
	Optional<Ordini> findByUtenteIDAndStatusPagamento(Integer utenteID, StatoPagamento stato);

}
