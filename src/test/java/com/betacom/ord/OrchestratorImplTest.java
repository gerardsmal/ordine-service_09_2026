package com.betacom.ord;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import com.betacom.ord.dto.input.OrdiniReq;
import com.betacom.ord.dto.output.CarelloDTO;
import com.betacom.ord.enums.StatoCarello;
import com.betacom.ord.exceptions.AcademyException;
import com.betacom.ord.rest.CarelloClient;
import com.betacom.ord.services.implmentations.OrchestratorImpl;
import com.betacom.ord.services.interfaces.IOrdineServices;

class OrchestratorImplTest {
    private final CarelloClient client = mock(CarelloClient.class);
    private final IOrdineServices ordini = mock(IOrdineServices.class);
    private final OrchestratorImpl saga = new OrchestratorImpl(client, ordini);
    private final OrdiniReq req = mock(OrdiniReq.class);

    @Test
    void creaConIlCarelloLettoDopoIlBlocco() throws Exception {
        CarelloDTO dto = new CarelloDTO();
        when(client.list()).thenReturn(dto);
        saga.create(1, req);
        var sequenza = inOrder(ordini, client);
        sequenza.verify(ordini).existOrdineInCorso(1);
        sequenza.verify(client).setStatus(argThat(r -> "set".equals(r.getOper())
                && r.getStato() == StatoCarello.IN_ELABORAZIONE), eq(1));
        sequenza.verify(client).list();
        sequenza.verify(ordini).create(1, dto);
        verifyNoMoreInteractions(client);
    }

    @Test
    void bloccoRifiutatoNonSblocca() {
        when(client.setStatus(any(), eq(1))).thenThrow(new AcademyException("carello_not_available"));
        assertThrows(AcademyException.class, () -> saga.create(1, req));
        verify(client).setStatus(any(), eq(1));
        verifyNoMoreInteractions(client);
    }

    @Test
    void letturaFallitaConservaRighe() {
        when(client.list()).thenThrow(new AcademyException("carello_service_error"));
        assertThrows(AcademyException.class, () -> saga.create(1, req));
        verify(client).unlock(argThat(r -> Boolean.FALSE.equals(r.getDetailsDelete())), eq(1));
    }

    @Test
    void compensazioneFallitaPreservaEntrambiGliErrori() throws Exception {
        var origine = new AcademyException("ordini_exist");
        var secondo = new AcademyException("carello_service_unavailable");
        when(client.list()).thenReturn(new CarelloDTO());
        doThrow(origine).when(ordini).create(eq(1), any());
        when(client.unlock(any(), eq(1))).thenThrow(secondo);
        assertSame(origine, assertThrows(AcademyException.class, () -> saga.create(1, req)));
        assertArrayEquals(new Throwable[]{secondo}, origine.getSuppressed());
    }

    @Test
    void confermaConSbloccoFallitoNonRiblocca() throws Exception {
        var errore = new AcademyException("carello_service_error");
        when(client.unlock(any(), eq(1))).thenThrow(errore);
        assertSame(errore, assertThrows(AcademyException.class, () -> saga.confirm(1)));
        verify(ordini).confirm(1);
        verify(client).setStatus(argThat(r -> "cntrl".equals(r.getOper())), eq(1));
        verify(client).unlock(argThat(r -> Boolean.TRUE.equals(r.getDetailsDelete())), eq(1));
        verifyNoMoreInteractions(client);
    }

    @Test
    void annullamentoConservaRighe() throws Exception {
        saga.annul(1);
        var sequenza = inOrder(ordini, client);
        sequenza.verify(ordini).annul(1);
        sequenza.verify(client).unlock(argThat(r -> Boolean.FALSE.equals(r.getDetailsDelete())), eq(1));
    }
}
