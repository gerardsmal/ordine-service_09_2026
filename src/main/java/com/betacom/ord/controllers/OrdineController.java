package com.betacom.ord.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.betacom.ord.dto.input.OrdiniReq;
import com.betacom.ord.dto.input.SpedizioneReq;
import com.betacom.ord.dto.input.ValidationGroups;
import com.betacom.ord.dto.output.ResponseDTO;
import com.betacom.ord.services.interfaces.IMessageServices;
import com.betacom.ord.services.interfaces.IOrchestratorServices;
import com.betacom.ord.services.interfaces.ISpedizioneServices;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("rest/ordine")
public class OrdineController {

	private final IOrchestratorServices orchestratorS;
	private final IMessageServices msgS;
	
	@PostMapping("/user/create")
	public ResponseEntity<ResponseDTO> create(
			@AuthenticationPrincipal(expression = "claims['userId']") Long id,
			@RequestBody(required = true) OrdiniReq req) throws Exception{

		ResponseDTO r = new ResponseDTO();
		orchestratorS.create(id.intValue(), req);
		r.setMsg(msgS.get("rest_created"));
		return ResponseEntity.ok(r);
	}


	@PatchMapping("/user/assignSpedizione")
	public ResponseEntity<ResponseDTO> assignSpedizione(
			@AuthenticationPrincipal(expression = "claims['userId']") Long id,
			@RequestBody(required = true)  OrdiniReq req) throws Exception{

		ResponseDTO r = new ResponseDTO();
		orchestratorS.assignSpedizione(id.intValue(), req);
		r.setMsg(msgS.get("rest_updated"));
		return ResponseEntity.ok(r);
	}

	@PatchMapping("/user/assignModalita")
	public ResponseEntity<ResponseDTO> assignModalita(
			@AuthenticationPrincipal(expression = "claims['userId']") Long id,
			@RequestBody(required = true)  OrdiniReq req) throws Exception{

		ResponseDTO r = new ResponseDTO();
		orchestratorS.assignModalitaPagamento(id.intValue(), req);
		r.setMsg(msgS.get("rest_updated"));
		return ResponseEntity.ok(r);
	}

	@DeleteMapping("/user/annul")
	public ResponseEntity<ResponseDTO> annul(
			@AuthenticationPrincipal(expression = "claims['userId']") Long id ) throws Exception{

		ResponseDTO r = new ResponseDTO();
		orchestratorS.annul(id.intValue());
		r.setMsg(msgS.get("rest_deleted"));
		return ResponseEntity.ok(r);
	}
	
	@PostMapping("/user/confirm")
	public ResponseEntity<ResponseDTO> confirm(
			@AuthenticationPrincipal(expression = "claims['userId']") Long id) throws Exception{

		ResponseDTO r = new ResponseDTO();
		orchestratorS.confirm(id.intValue());
		r.setMsg(msgS.get("rest_confirmed"));
		return ResponseEntity.ok(r);
	}
}
