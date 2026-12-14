package com.gruppo18.prenotazioneaule.service;

import com.gruppo18.prenotazioneaule.persistence.Archivio;
import com.gruppo18.prenotazioneaule.persistence.FileManager;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

/**
 * Base dei test dei service: prepara un Archivio vuoto che salva in una cartella temporanea,
 * cancellata alla fine di ogni test.
 */
public abstract class ServiceTestBase {

    @TempDir
    Path cartellaTemporanea;

    protected Path cartella;
    protected FileManager fileManager;
    protected Archivio archivio;

    @BeforeEach
    public void preparaArchivio() throws IOException {
        cartella = Files.createDirectory(cartellaTemporanea.resolve("dati"));
        fileManager = new FileManager(cartella);
        archivio = new Archivio(fileManager);
    }

    /** Rilegge dal file i dati salvati, come farebbe l'applicazione al riavvio. */
    protected Archivio riapri() {
        return new Archivio(new FileManager(cartella));
    }
}
