package com.betacom.ord.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.betacom.ord.services.interfaces.IModalitaPagamentoServices;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("rest/ordine")

public class ModalitPagamentoController {
	private final IModalitaPagamentoServices modS;
	
	
	@GetMapping("/public/modalita/list")
	public ResponseEntity<Object> list() throws Exception{
		return ResponseEntity.ok(modS.list());
	}
	
}
