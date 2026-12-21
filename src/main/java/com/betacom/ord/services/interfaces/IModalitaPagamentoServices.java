package com.betacom.ord.services.interfaces;

import java.util.List;

import com.betacom.ord.dto.output.ModalitaPagamentoDTO;

public interface IModalitaPagamentoServices {
	List<ModalitaPagamentoDTO> list() throws Exception;
}
