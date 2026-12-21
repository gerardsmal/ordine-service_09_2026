package com.betacom.ord.models;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "ordini_dettagli")
public class OrdiniDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name="data_aggiunto_carrello")
    private LocalDate dataCreazione;

    private Integer quantita;
    private String productName;
    private String image;

    @Column(name = "prezzo_unitario")
    private double prezzoUnit;

    @Column(name="prezzo_da_pagare")
    private double prezzo;

    @ManyToOne
    @JoinColumn (name ="id_ordine")
    private Ordini ordini;
}