package com.betacom.ord.services.implmentations;

import org.aspectj.bridge.AbortException;
import org.springframework.stereotype.Service;

import com.betacom.ord.dto.input.LockReq;
import com.betacom.ord.dto.input.OrdiniReq;
import com.betacom.ord.enums.StatoCarello;
import com.betacom.ord.exceptions.AcademyException;
import com.betacom.ord.rest.CarelloClient;
import com.betacom.ord.services.interfaces.IOrchestratorServices;
import com.betacom.ord.services.interfaces.IOrdineServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrchestratorImpl implements IOrchestratorServices{
	
	private final CarelloClient carelloCli;
	private final IOrdineServices ordineS;

	@Override
	public void create(Integer utenteID,OrdiniReq req) throws Exception {
		log.debug("create {}", req);
		LockReq lR = new LockReq();

		ordineS.existOrdineInCorso(utenteID);  //ordine already open 
		log.debug("ordine non esiste... continuo"); //in questo caso non devo fare compensation

		try {
			lR.setOper("set");
			lR.setStato(StatoCarello.IN_ELABORAZIONE);  // change carello status
			carelloCli.setStatus(lR, utenteID);
			log.debug("set status carello... continuo");
			
			ordineS.create(utenteID, req);
			
		} catch (Exception e) {
			
			/*
			 * restore status no remove details 
			 */
			log.debug("Compensation....{}", e.getMessage());
			lR.setDetailsDelete(false); 
			carelloCli.unlock(lR, utenteID);
			throw new AcademyException(e.getMessage());
		}
		
	}

	@Override
	public void assignSpedizione(Integer utenteID, OrdiniReq req) throws Exception {
		log.debug("assignSpedizione {} / {}", utenteID, req);
		LockReq lR = new LockReq();
		
		lR.setOper("cntrl");
		lR.setStato(StatoCarello.IN_ELABORAZIONE);  // control carello status		
		carelloCli.setStatus(lR, utenteID);		
		
		ordineS.assignSpedizione(utenteID, req);
	}

	@Override
	public void assignModalitaPagamento(Integer utenteID, OrdiniReq req) throws Exception {
		log.debug("assignModalitaPagamento {} / {}", utenteID, req);
		LockReq lR = new LockReq();
		
		lR.setOper("cntrl");
		lR.setStato(StatoCarello.IN_ELABORAZIONE);  // control carello status
		carelloCli.setStatus(lR, utenteID);	
		
		ordineS.assignModalitaPagamento(utenteID, req);
	}

	@Override
	public void annul(Integer utenteID) throws Exception {
		log.debug("annul {}", utenteID);

		LockReq lR = new LockReq();		
		lR.setOper("cntrl");
		lR.setStato(StatoCarello.IN_ELABORAZIONE);
		carelloCli.setStatus(lR, utenteID);	
		
		ordineS.annul(utenteID);
		
		try {
			lR.setOper("set");
			lR.setStato(StatoCarello.ATTIVO);
			carelloCli.setStatus(lR, utenteID);	
		} catch (Exception e) {
			log.debug("Compensation....{}", e.getMessage());
			lR.setOper("set");
			lR.setStato(StatoCarello.IN_ELABORAZIONE);
			carelloCli.setStatus(lR, utenteID);	
			throw new AcademyException(e.getMessage());
		}
	}

	@Override
	public void confirm(Integer utenteID) throws Exception {
		log.debug("annul {}", utenteID);

		LockReq lR = new LockReq();		
		lR.setOper("cntrl");
		lR.setStato(StatoCarello.IN_ELABORAZIONE);
		carelloCli.setStatus(lR, utenteID);	
		
		ordineS.annul(utenteID);
		try {
			lR.setDetailsDelete(true);
			lR.setStato(StatoCarello.ATTIVO);
			carelloCli.unlock(lR, utenteID);	
		} catch (Exception e) {
			log.debug("Compensation....{}", e.getMessage());
			lR.setOper("set");
			lR.setStato(StatoCarello.IN_ELABORAZIONE);
			carelloCli.setStatus(lR, utenteID);	
			throw new AcademyException(e.getMessage());
		}
	}
}
