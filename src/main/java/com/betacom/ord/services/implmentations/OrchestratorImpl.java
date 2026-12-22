package com.betacom.ord.services.implmentations;

import org.springframework.stereotype.Service;

import com.betacom.ord.dto.input.LockReq;
import com.betacom.ord.dto.input.OrdiniReq;
import com.betacom.ord.enums.StatoCarello;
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
	public void create(Integer utenteID, OrdiniReq req) throws Exception {
		ordineS.existOrdineInCorso(utenteID);
		statoCarello(utenteID, "set");
		try {
			ordineS.create(utenteID, carelloCli.list());
		} catch (Exception originale) {
			try {
				sbloccaCarello(utenteID, false);
			} catch (Exception compensazione) {
				if (originale != compensazione) {
					originale.addSuppressed(compensazione);
				}
			}
			throw originale;
		}
	}

	@Override
	public void assignSpedizione(Integer utenteID, OrdiniReq req) throws Exception {
		statoCarello(utenteID, "cntrl");
		ordineS.assignSpedizione(utenteID, req);
	}

	@Override
	public void assignModalitaPagamento(Integer utenteID, OrdiniReq req) throws Exception {
		statoCarello(utenteID, "cntrl");
		ordineS.assignModalitaPagamento(utenteID, req);
	}

	@Override
	public void annul(Integer utenteID) throws Exception {
		statoCarello(utenteID, "cntrl");
		ordineS.annul(utenteID);
		sbloccaCarello(utenteID, false);
	}

	@Override
	public void confirm(Integer utenteID) throws Exception {
		log.debug("confirm {}", utenteID);
		statoCarello(utenteID, "cntrl");
		ordineS.confirm(utenteID);
		sbloccaCarello(utenteID, true);
	}

	private void statoCarello(Integer utenteID, String operazione) {
		LockReq lock = new LockReq();
		lock.setOper(operazione);
		lock.setStato(StatoCarello.IN_ELABORAZIONE);
		carelloCli.setStatus(lock, utenteID);
	}

	private void sbloccaCarello(Integer utenteID, boolean eliminaDettagli) {
		LockReq lock = new LockReq();
		lock.setStato(StatoCarello.ATTIVO);
		lock.setDetailsDelete(eliminaDettagli);
		try {
			carelloCli.unlock(lock, utenteID);
		} catch (RuntimeException e) {
			log.error("Sblocco carrello fallito per utente {}, eliminaDettagli={}, errore={}",
					utenteID, eliminaDettagli, e.getClass().getSimpleName());
			throw e;
		}
	}
}
