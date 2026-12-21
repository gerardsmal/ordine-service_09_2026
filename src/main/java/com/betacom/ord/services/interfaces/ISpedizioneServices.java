package com.betacom.ord.services.interfaces;

import java.util.List;

import com.betacom.ord.dto.input.SpedizioneReq;
import com.betacom.ord.dto.output.SpedizioneDTO;

public interface ISpedizioneServices {
	void initialize(Integer userID) throws Exception;
	void createSpedizione(Integer userID, SpedizioneReq req) throws Exception;
	void removeSpedizione(Integer userID, Integer id) throws Exception;
	
	List<SpedizioneDTO> listSpedizione(Integer userID) throws Exception;
	
}
