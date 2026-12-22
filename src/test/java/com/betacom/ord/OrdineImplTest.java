package com.betacom.ord;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.betacom.ord.dto.output.CarelloDTO;
import com.betacom.ord.enums.StatoPagamento;
import com.betacom.ord.exceptions.AcademyException;
import com.betacom.ord.models.*;
import com.betacom.ord.repositories.*;
import com.betacom.ord.services.implmentations.OrdineImpl;

class OrdineImplTest {
    private final IOrdiniRepository ordini = mock(IOrdiniRepository.class);
    private final IContatoreRepository contatori = mock(IContatoreRepository.class);
    private final OrdineImpl service = new OrdineImpl(ordini, mock(IOrdiniDetailsRepository.class),
            mock(ISpedizioneRepository.class), mock(IModalitaPagamentoRepository.class), contatori);

    private Ordini ordineCompleto() {
        Ordini ordine = new Ordini();
        ordine.setStatusPagamento(StatoPagamento.IN_CORSO);
        ordine.setSpedizione(new Spedizione());
        ordine.setModalitaPagamento(new ModalitaPagamento());
        ordine.setOrdiniDetails(List.of(new OrdiniDetails()));
        when(ordini.findByUtenteIDAndStatusPagamento(1, StatoPagamento.IN_CORSO))
                .thenReturn(Optional.of(ordine));
        return ordine;
    }

    @Test
    void carelloVuotoNonSalvaOrdine() {
        var dto = new CarelloDTO();
        dto.setCarelloDetaglio(List.of());
        assertThrows(AcademyException.class, () -> service.create(1, dto));
        verifyNoInteractions(ordini);
    }

    @ParameterizedTest
    @ValueSource(strings = {"spedizione", "modalita", "dettagli"})
    void ordineIncompletoNonConsumaNumero(String mancante) {
        Ordini ordine = ordineCompleto();
        switch (mancante) {
            case "spedizione" -> ordine.setSpedizione(null);
            case "modalita" -> ordine.setModalitaPagamento(null);
            case "dettagli" -> ordine.setOrdiniDetails(List.of());
        }
        var errore = assertThrows(AcademyException.class, () -> service.confirm(1));
        assertEquals("ordine_" + mancante + "_required", errore.getMessage());
        assertEquals(StatoPagamento.IN_CORSO, ordine.getStatusPagamento());
        verifyNoInteractions(contatori);
        verify(ordini, never()).save(any());
    }

    @Test
    void confermaOrdineCompleto() throws Exception {
        Ordini ordine = ordineCompleto();
        Contatore contatore = new Contatore();
        contatore.setAnno(LocalDate.now().getYear());
        contatore.setUltimoNumero(0L);
        when(contatori.findByTipoForUpdate("ORDINI")).thenReturn(Optional.of(contatore));
        service.confirm(1);
        assertEquals(StatoPagamento.CONFERMATO, ordine.getStatusPagamento());
        assertEquals(contatore.getAnno() + "-000001", ordine.getNumeroOrdine());
        verify(ordini).save(ordine);
    }
}
