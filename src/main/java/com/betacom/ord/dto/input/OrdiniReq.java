package com.betacom.ord.dto.input;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class OrdiniReq {

	private Integer spedizioneID;

	private Integer modalitaPagamentoID;
}
