package com.gruppo18.prenotazioneaule.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.gruppo18.prenotazioneaule.exceptions.ValidationException;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

/**
 * Test del Validatore (VC07): campi obbligatori, numeri positivi, valori presenti, intervalli orari.
 */
public class ValidatoreTest {

    @Test
    public void richiediTestoRestituisceIlTestoSenzaSpaziAiBordi() {
        assertEquals("A1", Validatore.richiediTesto("  A1  ", "Codice"));
        assertEquals("due parole", Validatore.richiediTesto("due parole", "Nome"));
    }

    @Test
    public void richiediTestoRifiutaNull() {
        try {
            Validatore.richiediTesto(null, "Codice");
        } catch (ValidationException ex) {
            assertTrue(ex.getMessage().contains("Codice"));
            return;
        }
        throw new AssertionError("era attesa una ValidationException");
    }

    @Test
    public void richiediTestoRifiutaStringaVuota() {
        assertThrows(ValidationException.class, () -> {
            Validatore.richiediTesto("", "Codice");
        });
    }

    @Test
    public void richiediTestoRifiutaSoloSpazi() {
        assertThrows(ValidationException.class, () -> {
            Validatore.richiediTesto("   \t ", "Codice");
        });
    }

    @Test
    public void richiediPositivoAccettaDaUnInPoi() {
        Validatore.richiediPositivo(1, "Capienza");
        Validatore.richiediPositivo(500, "Capienza");
    }

    @Test
    public void richiediPositivoRifiutaZero() {
        assertThrows(ValidationException.class, () -> {
            Validatore.richiediPositivo(0, "Capienza");
        });
    }

    @Test
    public void richiediPositivoRifiutaNegativi() {
        assertThrows(ValidationException.class, () -> {
            Validatore.richiediPositivo(-5, "Capienza");
        });
    }

    @Test
    public void richiediPresenteAccettaUnOggetto() {
        Validatore.richiediPresente("qualcosa", "Aula");
    }

    @Test
    public void richiediPresenteRifiutaNullNominandoIlCampo() {
        try {
            Validatore.richiediPresente(null, "Aula");
        } catch (ValidationException ex) {
            assertTrue(ex.getMessage().contains("Aula"));
            return;
        }
        throw new AssertionError("era attesa una ValidationException");
    }

    @Test
    public void richiediIntervalloAccettaInizioPrimaDellaFine() {
        Validatore.richiediIntervallo(LocalTime.of(9, 0), LocalTime.of(11, 0));
        Validatore.richiediIntervallo(LocalTime.of(9, 0), LocalTime.of(9, 1));
        Validatore.richiediIntervallo(LocalTime.MIN, LocalTime.of(23, 59));
    }

    @Test
    public void richiediIntervalloRifiutaInizioUgualeAllaFine() {
        assertThrows(ValidationException.class, () -> {
            Validatore.richiediIntervallo(LocalTime.of(9, 0), LocalTime.of(9, 0));
        });
    }

    @Test
    public void richiediIntervalloRifiutaInizioDopoLaFine() {
        assertThrows(ValidationException.class, () -> {
            Validatore.richiediIntervallo(LocalTime.of(11, 0), LocalTime.of(9, 0));
        });
    }

    @Test
    public void richiediIntervalloRifiutaInizioMancante() {
        assertThrows(ValidationException.class, () -> {
            Validatore.richiediIntervallo(null, LocalTime.of(9, 0));
        });
    }

    @Test
    public void richiediIntervalloRifiutaFineMancante() {
        assertThrows(ValidationException.class, () -> {
            Validatore.richiediIntervallo(LocalTime.of(9, 0), null);
        });
    }

    @Test
    public void richiediEmailAccettaFormatiValidiERimuoveGliSpazi() {
        assertEquals("mario.rossi@unisa.it", Validatore.richiediEmail("  mario.rossi@unisa.it ", "E-mail"));
        assertEquals("m.rossi2@dieti.unina.it", Validatore.richiediEmail("m.rossi2@dieti.unina.it", "E-mail"));
    }

    @Test
    public void richiediEmailRifiutaFormatiNonValidi() {
        String[] errate = {"mario.rossi", "mario@", "@unisa.it", "mario@unisa", "mario rossi@unisa.it", "mario@@unisa.it", "mario@unisa."};
        for (String email : errate) {
            ValidationException ex = assertThrows(ValidationException.class, () -> Validatore.richiediEmail(email, "E-mail"));
            assertTrue(ex.getMessage().contains("E-mail"));
        }
    }

    @Test
    public void richiediEmailRifiutaVuotaONull() {
        assertThrows(ValidationException.class, () -> Validatore.richiediEmail(null, "E-mail"));
        assertThrows(ValidationException.class, () -> Validatore.richiediEmail("   ", "E-mail"));
    }
}