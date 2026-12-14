package com.gruppo18.prenotazioneaule.exceptions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import org.junit.jupiter.api.Test;

/**
 * Test delle tre eccezioni dell'applicazione: portano il messaggio e sono non controllate.
 */
public class EccezioniTest {

    @Test
    public void validationExceptionPortaIlMessaggio() {
        ValidationException ex = new ValidationException("campo vuoto");
        assertEquals("campo vuoto", ex.getMessage());
        assertTrue(ex instanceof RuntimeException);
    }

    @Test
    public void conflictExceptionPortaIlMessaggio() {
        ConflictException ex = new ConflictException("aula occupata");
        assertEquals("aula occupata", ex.getMessage());
        assertTrue(ex instanceof RuntimeException);
    }

    @Test
    public void persistenceExceptionPortaMessaggioECausa() {
        IOException causa = new IOException("disco pieno");
        PersistenceException ex = new PersistenceException("salvataggio fallito", causa);
        assertEquals("salvataggio fallito", ex.getMessage());
        assertSame(causa, ex.getCause());
        assertTrue(ex instanceof RuntimeException);
    }
}
