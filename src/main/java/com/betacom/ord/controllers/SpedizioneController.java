package com.betacom.ord.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.betacom.ord.dto.input.SpedizioneReq;
import com.betacom.ord.dto.input.ValidationGroups;
import com.betacom.ord.dto.output.ResponseDTO;
import com.betacom.ord.services.interfaces.IMessageServices;
import com.betacom.ord.services.interfaces.ISpedizioneServices;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("rest/ordine")
public class SpedizioneController {

	private final ISpedizioneServices  sepdS;
	private final IMessageServices msgS;
	
	
	@PostMapping("/user/spedizione/initialize")
	public ResponseEntity<ResponseDTO> initialize(
			@AuthenticationPrincipal(expression = "claims['userId']") Long id) throws Exception {

		ResponseDTO r = new ResponseDTO();
		sepdS.initialize(id.intValue());
		r.setMsg(msgS.get("rest_created"));
		return ResponseEntity.ok(r);
	}


	@PostMapping("/user/spedizione/create")
	public ResponseEntity<ResponseDTO> create(
			@AuthenticationPrincipal(expression = "claims['userId']") Long id,
			@RequestBody(required = true) @Validated(ValidationGroups.Create.class) SpedizioneReq req) throws Exception{

		ResponseDTO r = new ResponseDTO();
		sepdS.createSpedizione(id.intValue(), req);
		r.setMsg(msgS.get("rest_created"));
		return ResponseEntity.ok(r);
	}

	@DeleteMapping("/user/spedizione/delete/{idSped}")
	public ResponseEntity<ResponseDTO> delete(
			@AuthenticationPrincipal(expression = "claims['userId']") Long id,
			@PathVariable(required = true) Integer idSped) throws Exception {
		ResponseDTO r = new ResponseDTO();
		sepdS.removeSpedizione(id.intValue(),idSped);
		r.setMsg(msgS.get("rest_deleted"));
		return ResponseEntity.ok(r);
	}
	
	@GetMapping("/user/spedizione/list")
	public ResponseEntity<Object> list(@AuthenticationPrincipal(expression = "claims['userId']") Long id) throws Exception{
		return ResponseEntity.ok(sepdS.listSpedizione(id.intValue()));
	}
}
