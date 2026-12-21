package com.betacom.ord.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table (name = "spedizione_ordine")
public class Spedizione {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private Integer utenteID;

    private Boolean predefinito;

    @Column (name="nome",
            nullable = false,
            length = 100)
    private String nome;

    @Column (name="cognome",
            nullable = false,
            length = 100)
    private String cognome;

    @Column (name="via",
            nullable = false,
            length = 100)
    private String via;

    @Column (name="commune",
            nullable = false,
            length = 100)
    private String commune;

    @Column (name="cap",
            nullable = false,
            length = 5)
    private String cap;

    
}