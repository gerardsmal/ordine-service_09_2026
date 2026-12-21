package com.betacom.ord.services.interfaces;

import com.betacom.ord.dto.input.OrdiniReq;

public interface IOrchestratorServices {
	void create(Integer utenteID,OrdiniReq req) throws Exception;
	void assignSpedizione(Integer utenteID,OrdiniReq req) throws Exception;
	void assignModalitaPagamento(Integer utenteID,OrdiniReq req) throws Exception;
	void annul(Integer utenteID) throws Exception;
	void confirm(Integer utenteID) throws Exception;
}
