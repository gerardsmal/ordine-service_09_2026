package com.betacom.ord.services.implmentations;

import org.springframework.stereotype.Service;

import com.betacom.ord.models.Messaggi;
import com.betacom.ord.repositories.IMessagiRepository;
import com.betacom.ord.services.interfaces.IMessageServices;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class MessagesImpl  implements IMessageServices{

	private final IMessagiRepository msgR;
	
	@Override
	public String get(String code) {
		log.debug("get {}", code);
		Messaggi msg = msgR.findById(code)
				.orElse( new  Messaggi(code, code));
		return msg.getMsg();
	}
}
