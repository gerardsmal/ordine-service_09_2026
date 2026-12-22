package com.betacom.ord.services.implmentations;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.betacom.ord.dto.input.OrdiniReq;
import com.betacom.ord.dto.output.CarelloDTO;
import com.betacom.ord.dto.output.CarelloDetaglioDTO;
import com.betacom.ord.enums.StatoPagamento;
import com.betacom.ord.exceptions.AcademyException;
import com.betacom.ord.models.Contatore;
import com.betacom.ord.models.ModalitaPagamento;
import com.betacom.ord.models.Ordini;
import com.betacom.ord.models.OrdiniDetails;
import com.betacom.ord.models.Spedizione;
import com.betacom.ord.repositories.IContatoreRepository;
import com.betacom.ord.repositories.IModalitaPagamentoRepository;
import com.betacom.ord.repositories.IOrdiniDetailsRepository;
import com.betacom.ord.repositories.IOrdiniRepository;
import com.betacom.ord.repositories.ISpedizioneRepository;
import com.betacom.ord.services.interfaces.IOrdineServices;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrdineImpl implements IOrdineServices{

	private final IOrdiniRepository ordineR;
	private final IOrdiniDetailsRepository ordineDetailsR;
	private final ISpedizioneRepository spedizionR; 
	private final IModalitaPagamentoRepository modalitaR;
	private final IContatoreRepository  contatoreR;
	
	
	@Override
	public void existOrdineInCorso(Integer utenteID) throws Exception {
		log.debug("existOrdineInCorso {}", utenteID);
				
		if (ordineR.existsByUtenteIDAndStatusPagamento(utenteID, StatoPagamento.IN_CORSO)) {
			throw new AcademyException("ordini_exist");
		}
	}

	@Transactional
	@Override
	public void create(Integer utenteID, CarelloDTO carello) throws Exception {
		if (carello.getCarelloDetaglio() == null || carello.getCarelloDetaglio().isEmpty()) {
			throw new AcademyException("carello_empty_order");
		}
		
		Ordini ordine = new Ordini();
		ordine.setStatusPagamento(StatoPagamento.IN_CORSO);
		ordine.setDataOrdine(LocalDate.now());
		ordine.setUtenteID(utenteID);
		ordineR.save(ordine);

		Double totaleOrdine = createOrdiniDetails(ordine, carello);
		ordine.setTotale(totaleOrdine);
		ordineR.save(ordine);
	}
	
	@Transactional
	@Override
	public Double createOrdiniDetails(Ordini ordine, CarelloDTO carello) throws Exception {
		double totaleOrdine = 0.0;
		for (CarelloDetaglioDTO carelloDetails : carello.getCarelloDetaglio()) {
			OrdiniDetails ordineDetails = new OrdiniDetails();
			ordineDetails.setDataCreazione(carelloDetails.getDataCreazione());
			ordineDetails.setQuantita(carelloDetails.getQuantita());
			ordineDetails.setProductName(carelloDetails.getModello());
			ordineDetails.setImage(carelloDetails.getImage());
			ordineDetails.setPrezzoUnit(carelloDetails.getPrezzo());

			double prezzoRiga = carelloDetails.getPrezzo() * carelloDetails.getQuantita();
			ordineDetails.setPrezzo(prezzoRiga);
			ordineDetails.setOrdini(ordine);
			ordineDetailsR.save(ordineDetails);

			totaleOrdine += prezzoRiga;
		}

		return totaleOrdine;
	}
	
	@Transactional
	@Override
	public void assignSpedizione(Integer utenteID, OrdiniReq req) throws Exception {
		log.debug("assignSpedizione {}/{}", utenteID, req);
		Ordini ordine =  ordineR.findByUtenteIDAndStatusPagamento(utenteID, StatoPagamento.IN_CORSO)
				.orElseThrow(() -> new AcademyException("ordini_ntfnd"));
		
		List<Spedizione> lS = spedizionR.findByUtenteID(utenteID);
		
		Spedizione  spedizione =  lS.stream()
				.filter(s -> Objects.equals(s.getId(), req.getSpedizioneID()))
				.findFirst()
				.orElse(null);
		
		if (spedizione == null)
			throw new AcademyException("spedizione_ntfnd");
		
		ordine.setSpedizione(spedizione);
		ordineR.save(ordine);
		
	}

	@Transactional
	@Override
	public void assignModalitaPagamento(Integer utenteID, OrdiniReq req) throws Exception {
		log.debug("assignModalitaPagamento {}/{}", utenteID, req);
		Ordini ordine =  ordineR.findByUtenteIDAndStatusPagamento(utenteID, StatoPagamento.IN_CORSO)
				.orElseThrow(() -> new AcademyException("ordini_ntfnd"));
		
		ModalitaPagamento modalitaPagamento = modalitaR.findById(req.getModalitaPagamentoID())
				.orElseThrow(() -> new AcademyException("modalita_ntfnd"));
		
		ordine.setModalitaPagamento(modalitaPagamento);
		ordineR.save(ordine);
	}

	@Transactional
	@Override
	public void annul(Integer utenteID) throws Exception {
		log.debug("annul {}", utenteID);
		Ordini ordine =  ordineR.findByUtenteIDAndStatusPagamento(utenteID, StatoPagamento.IN_CORSO)
				.orElseThrow(() -> new AcademyException("ordini_ntfnd"));
		
		ordineR.delete(ordine);
		
	}
	@Transactional
	@Override
	public void confirm(Integer utenteID) throws Exception {
		log.debug("confirm {}", utenteID);
		Ordini ordine =  ordineR.findByUtenteIDAndStatusPagamento(utenteID, StatoPagamento.IN_CORSO)
				.orElseThrow(() -> new AcademyException("ordini_ntfnd"));
		if (ordine.getSpedizione() == null) {
			throw new AcademyException("ordine_spedizione_required");
		}
		if (ordine.getModalitaPagamento() == null) {
			throw new AcademyException("ordine_modalita_required");
		}
		if (ordine.getOrdiniDetails() == null || ordine.getOrdiniDetails().isEmpty()) {
			throw new AcademyException("ordine_dettagli_required");
		}
		ordine.setDataInvio(LocalDate.now());
		ordine.setStatusPagamento(StatoPagamento.CONFERMATO);
		ordine.setNumeroOrdine("%d-%06d".formatted(LocalDate.now().getYear(), prossimoNumeroOrdine(LocalDate.now().getYear())));
		ordineR.save(ordine);
	}
	
	@Transactional
	public long prossimoNumeroOrdine(int anno) {
		Contatore contatore = contatoreR.findByTipoForUpdate("ORDINI")
				.orElseThrow(() -> new IllegalStateException("Contatore ORDINI non inizializzato"));

		if (!contatore.getAnno().equals(anno)) {
			contatore.setAnno(anno);
			contatore.setUltimoNumero(1L);
		} else {
			contatore.setUltimoNumero(contatore.getUltimoNumero() + 1);
		}

		contatoreR.save(contatore);
		return contatore.getUltimoNumero();
	}



}
