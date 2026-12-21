package com.betacom.ord.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.betacom.ord.models.Messaggi;

public interface IMessagiRepository extends JpaRepository<Messaggi,  String>{

}
