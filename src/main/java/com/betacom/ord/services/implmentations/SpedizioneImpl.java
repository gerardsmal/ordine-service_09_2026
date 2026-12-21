package com.betacom.ord.services.implmentations;

import java.beans.Transient;
import java.util.List;

import org.springframework.stereotype.Service;

import com.betacom.ord.dto.input.SpedizioneReq;
import com.betacom.ord.dto.output.SpedizioneDTO;
import com.betacom.ord.dto.output.UtenteDTO;
import com.betacom.ord.exceptions.AcademyException;
import com.betacom.ord.mapper.SpedizioneMapper;
import com.betacom.ord.models.Spedizione;
import com.betacom.ord.repositories.ISpedizioneRepository;
import com.betacom.ord.rest.UtenteClient;
import com.betacom.ord.services.interfaces.ISpedizioneServices;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class SpedizioneImpl implements ISpedizioneServices{
	private final ISpedizioneRepository spedR;
	private final UtenteClient utenceCli;
	
	@Transactional
	@Override
	public void initialize(Integer userID) throws Exception {
		log.debug("initialize :{}", userID);
		
		if (!spedR.existsByUtenteID(userID)) {
			UtenteDTO dto = utenceCli.getById();
			Spedizione spedizione = new Spedizione();
			spedizione.setPredefinito(true);
			spedizione.setCognome(dto.getCognome());
			spedizione.setNome(dto.getNome());
			spedizione.setVia(dto.getVia());
			spedizione.setCommune(dto.getComune());
			spedizione.setCap(dto.getCap());
			spedizione.setUtenteID(userID);
			spedR.save(spedizione);
		}
	}

	@Override
	public void createSpedizione(Integer userID, SpedizioneReq req) throws Exception {
		log.debug("createSpedizione {}", userID);

		if (!spedR.existsByUtenteID(userID)) {
			throw new AcademyException("account_ntfnd");
		}
	

		Spedizione spedizione = new Spedizione();
		spedizione.setPredefinito(false);
		spedizione.setNome(req.getNome());
		spedizione.setCognome(req.getCognome());
		spedizione.setVia(req.getVia());
		spedizione.setCommune(req.getCommune());
		spedizione.setCap(req.getCap());
		spedizione.setUtenteID(userID);
		spedR.save(spedizione);
		
	}

	@Override
	public void removeSpedizione(Integer userID, Integer id) throws Exception {
		log.debug("removeSpedizione {}/{}", userID, id);

		Spedizione spedizione = spedR.findByIdAndUtenteID(id, userID)
				.orElseThrow(() -> new AcademyException("spedizione_ntfnd"));

		spedR.delete(spedizione);
		
	}

	@Override
	public List<SpedizioneDTO> listSpedizione(Integer userID) throws Exception {
		log.debug("listSpedizione {}", userID);

		if (!spedR.existsByUtenteID(userID)) {
			throw new AcademyException("account_ntfnd");
		}
	
		return SpedizioneMapper.spedizioneToDTO(spedR.findByUtenteID(userID));
	}

}
