package com.betacom.ord.services.implmentations;

import java.util.List;

import org.springframework.stereotype.Service;

import com.betacom.ord.dto.output.ModalitaPagamentoDTO;
import com.betacom.ord.models.ModalitaPagamento;
import com.betacom.ord.repositories.IModalitaPagamentoRepository;
import com.betacom.ord.services.interfaces.IModalitaPagamentoServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service

public class ModalitaPagamentoImpl implements IModalitaPagamentoServices{
	private final IModalitaPagamentoRepository modalitaR;

	@Override
	public List<ModalitaPagamentoDTO> list() throws Exception {
		log.debug("list");
		List<ModalitaPagamento> lM = modalitaR.findAll();
		return lM.stream()
				.map(m -> ModalitaPagamentoDTO.builder()
						.id(m.getId())
						.tipo(m.getTipo())
						.build()
						).toList();
	}

}
