package com.betacom.ord.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.ord.models.Spedizione;

public interface ISpedizioneRepository extends  JpaRepository<Spedizione, Integer>{
	Boolean existsByUtenteID(Integer userId);
	Optional<Spedizione> findByIdAndUtenteID(Integer id, Integer uerID);
	
	List<Spedizione> findByUtenteID(Integer id);
}
