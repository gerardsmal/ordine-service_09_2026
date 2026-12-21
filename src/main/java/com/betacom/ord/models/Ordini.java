package com.betacom.ord.models;

import java.time.LocalDate;
import java.util.List;

import com.betacom.ord.enums.StatoPagamento;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table (name = "ordini")
public class Ordini {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private Integer utenteID;

    @Column(name="data_ordine")
    private LocalDate dataOrdine;

    @Column(name="data_invio")
    private LocalDate dataInvio;

    @Column (name="stato_pagamenti")
    private StatoPagamento statusPagamento;

    @Column (name="totale_ordine")
    private Double totale;

    @Column (name="numero_ordine",
            unique=true)
    private String numeroOrdine;

    @ManyToOne
    @JoinColumn (name="id_modalita")
    private ModalitaPagamento modalitaPagamento;

    @ManyToOne
    @JoinColumn (name="id_spedizione")
    private Spedizione spedizione;

 
    @OneToMany(
            mappedBy = "ordini",
            cascade = CascadeType.REMOVE, orphanRemoval = true,
            fetch = FetchType.EAGER
    )
    private List<OrdiniDetails> ordiniDetails;

}
