
    set client_min_messages = WARNING;

    alter table if exists ordini 
       drop constraint if exists FK6k0k2j00vvfrkgxgnxvmkiqc5;

    alter table if exists ordini 
       drop constraint if exists FKd80gjqvkfbcw8bqeudhtblbet;

    alter table if exists ordini_dettagli 
       drop constraint if exists FK42i2e5hb13snafph33s0w696m;

    drop table if exists contatori cascade;

    drop table if exists messaggi_sistema cascade;

    drop table if exists modalita_pagamento cascade;

    drop table if exists ordini cascade;

    drop table if exists ordini_dettagli cascade;

    drop table if exists spedizione_ordine cascade;
