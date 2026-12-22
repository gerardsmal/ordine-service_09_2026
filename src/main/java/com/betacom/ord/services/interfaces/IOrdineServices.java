package com.betacom.ord.services.interfaces;

import com.betacom.ord.dto.input.OrdiniReq;
import com.betacom.ord.dto.output.CarelloDTO;
import com.betacom.ord.models.Ordini;

public interface IOrdineServices {
	void existOrdineInCorso(Integer utenteID) throws Exception;
	void create(Integer utenteID, CarelloDTO carello) throws Exception;
	Double createOrdiniDetails(Ordini ordine, CarelloDTO carello) throws Exception;
	void assignSpedizione(Integer utenteID, OrdiniReq req) throws Exception;
	void assignModalitaPagamento(Integer utenteID, OrdiniReq req) throws Exception;
	void annul(Integer utenteID) throws Exception;
	void confirm (Integer utenteID) throws Exception;
	
}
