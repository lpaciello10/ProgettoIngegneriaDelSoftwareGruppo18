/**
 * @mainpage Prenotazione aule universitarie - Gruppo 18
 *
 * Applicazione desktop per la gestione delle aule universitarie e delle loro prenotazioni.
 * L'Amministratore può gestire aule e docenti, cercare le aule libere, registrare, modificare
 * ed eliminare prenotazioni (anche ricorrenti) e consultare o esportare il programma di
 * un'aula o di un docente. Il sistema impedisce le sovrapposizioni di orari e salva i dati
 * su file.
 *
 * @authors Luca Paciello, Anna Chiara Maiorino, Leonardo Nappo, Alessandra Manzi
 */

package com.gruppo18.prenotazioneaule;

import com.gruppo18.prenotazioneaule.exceptions.PersistenceException;
import com.gruppo18.prenotazioneaule.persistence.Archivio;
import com.gruppo18.prenotazioneaule.persistence.FileManager;
import com.gruppo18.prenotazioneaule.service.AulaService;
import com.gruppo18.prenotazioneaule.service.DocenteService;
import com.gruppo18.prenotazioneaule.service.PrenotazioneService;
import com.gruppo18.prenotazioneaule.service.ProgrammaService;
import com.gruppo18.prenotazioneaule.ui.AulaController;
import com.gruppo18.prenotazioneaule.ui.AulaView;
import com.gruppo18.prenotazioneaule.ui.DisponibilitaController;
import com.gruppo18.prenotazioneaule.ui.DisponibilitaView;
import com.gruppo18.prenotazioneaule.ui.DocenteController;
import com.gruppo18.prenotazioneaule.ui.DocenteView;
import com.gruppo18.prenotazioneaule.ui.PrenotazioneController;
import com.gruppo18.prenotazioneaule.ui.PrenotazioneView;
import com.gruppo18.prenotazioneaule.ui.ProgrammaController;
import com.gruppo18.prenotazioneaule.ui.ProgrammaView;
import com.gruppo18.prenotazioneaule.ui.UiUtil;
import java.net.URL;
import java.nio.file.Paths;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Application;
import static javafx.application.Application.launch;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * @brief Punto di ingresso dell'applicazione (NF01, NF02).
 *
 * @details All'avvio crea FileManager e Archivio (che carica i dati salvati nella cartella
 * "dati", NF03), poi i quattro service e le cinque coppie vista-controller.
 * La finestra principale ha a sinistra una barra laterale con
 * una voce per ogni sezione (Aule, Docenti, Disponibilità, Prenotazioni, Programma) e a destra
 * l'intestazione e la vista della sezione scelta. Quando l'Amministratore apre le sezioni
 * Prenotazioni e Programma chiama aggiorna() dei loro controller, perché aule, docenti e
 * prenotazioni possono essere cambiati altrove. Se l'archivio non
 * è leggibile comunica l'errore invece di
 * terminare in modo anomalo (NF04).
 */
public class MainApp extends Application {

    /** Titolo della sezione mostrata. */
    private final Label lblTitolo = new Label();
    /** Sottotitolo della sezione mostrata. */
    private final Label lblSottotitolo = new Label();
    /** Area in cui compare la vista della sezione scelta. */
    private final VBox contenuto = new VBox();
    /** Voci della barra laterale. */
    private final List<Button> voci = new ArrayList<>();

    /**
     * @brief Costruisce gli oggetti dell'applicazione e mostra la finestra principale.
     * @param primaryStage finestra principale fornita da JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        FileManager fileManager = new FileManager(Paths.get("dati"));
        Archivio archivio;
        try {
            archivio = new Archivio(fileManager);
        } catch (PersistenceException ex) {
            UiUtil.mostraErrore("Impossibile aprire l'archivio: " + ex.getMessage());
            Platform.exit();
            return;
        }

        AulaService aulaService = new AulaService(archivio);
        DocenteService docenteService = new DocenteService(archivio);
        PrenotazioneService prenotazioneService = new PrenotazioneService(archivio, Clock.systemDefaultZone());
        ProgrammaService programmaService = new ProgrammaService(archivio, fileManager);

        AulaView aulaView = new AulaView();
        DocenteView docenteView = new DocenteView();
        DisponibilitaView disponibilitaView = new DisponibilitaView();
        PrenotazioneView prenotazioneView = new PrenotazioneView();
        ProgrammaView programmaView = new ProgrammaView();

        new AulaController(aulaService, aulaView);
        new DocenteController(docenteService, docenteView);
        new DisponibilitaController(prenotazioneService, disponibilitaView);
        PrenotazioneController prenotazioni = new PrenotazioneController(prenotazioneService, aulaService,
                docenteService, prenotazioneView);
        ProgrammaController programma = new ProgrammaController(programmaService, aulaService,
                docenteService, programmaView);

        Button voceAule = creaVoce("Aule", "Aule",
                "Registrazione, modifica e ricerca delle aule", aulaView, null);
        Button voceDocenti = creaVoce("Docenti", "Docenti",
                "Registrazione, modifica e ricerca dei docenti", docenteView, null);
        Button voceDisponibilita = creaVoce("Disponibilità", "Disponibilità",
                "Ricerca delle aule libere in una data e in una fascia oraria", disponibilitaView, null);
        Button vocePrenotazioni = creaVoce("Prenotazioni", "Prenotazioni",
                "Registrazione, modifica ed eliminazione delle prenotazioni", prenotazioneView,
                () -> prenotazioni.aggiorna());
        Button voceProgramma = creaVoce("Programma", "Programma",
                "Consultazione ed esportazione del programma di un'aula o di un docente", programmaView,
                () -> programma.aggiorna());

        Label titoloApp = new Label("Prenotazione Aule");
        titoloApp.getStyleClass().add("barra-titolo");
        Label sottotitoloApp = new Label("Gruppo 18 · Amministratore");
        sottotitoloApp.getStyleClass().add("barra-sottotitolo");
        Label nota = new Label("I dati sono salvati automaticamente nella cartella \"dati\".");
        nota.setWrapText(true);
        nota.getStyleClass().add("barra-nota");
        Region spazio = new Region();
        VBox.setVgrow(spazio, Priority.ALWAYS);

        VBox barra = new VBox(6, titoloApp, sottotitoloApp, new Region(), voceAule, voceDocenti,
                voceDisponibilita, vocePrenotazioni, voceProgramma, spazio, nota);
        barra.getStyleClass().add("barra-laterale");
        barra.setPrefWidth(230);
        barra.setMinWidth(230);

        lblTitolo.getStyleClass().add("titolo");
        lblSottotitolo.getStyleClass().add("nota");
        VBox intestazione = new VBox(2, lblTitolo, lblSottotitolo);
        intestazione.getStyleClass().add("intestazione");
        VBox.setVgrow(contenuto, Priority.ALWAYS);
        VBox areaDestra = new VBox(intestazione, contenuto);
        HBox.setHgrow(areaDestra, Priority.ALWAYS);

        Scene scena = new Scene(new HBox(barra, areaDestra), 1200, 760);
        // Foglio di stile (src/main/resources/stile.css): se manca, si usa l'aspetto standard.
        URL stile = MainApp.class.getResource("/stile.css");
        if (stile != null) {
            scena.getStylesheets().add(stile.toExternalForm());
        }
        primaryStage.setTitle("Prenotazione aule universitarie - Gruppo 18");
        primaryStage.setMinWidth(980);
        primaryStage.setMinHeight(640);
        primaryStage.setScene(scena);
        primaryStage.show();
        voceAule.fire();
    }

    /**
     * @brief Crea una voce della barra laterale che mostra una sezione.
     * @param testo scritta della voce
     * @param titolo titolo mostrato nell'intestazione quando la sezione è aperta
     * @param sottotitolo breve descrizione mostrata sotto il titolo
     * @param vista vista della sezione
     * @param alApertura azione da eseguire ogni volta che la sezione viene aperta, o null
     * @return il pulsante da inserire nella barra laterale
     */
    private Button creaVoce(String testo, String titolo, String sottotitolo, Node vista, Runnable alApertura) {
        Button voce = new Button(testo);
        voce.getStyleClass().add("voce-menu");
        voce.setMaxWidth(Double.MAX_VALUE);
        voce.setAlignment(Pos.CENTER_LEFT);
        voce.setOnAction(event -> {
            for (Button altra : voci) {
                altra.getStyleClass().remove("attiva");
            }
            voce.getStyleClass().add("attiva");
            lblTitolo.setText(titolo);
            lblSottotitolo.setText(sottotitolo);
            VBox.setVgrow(vista, Priority.ALWAYS);
            contenuto.getChildren().setAll(vista);
            if (alApertura != null) {
                alApertura.run();
            }
        });
        voci.add(voce);
        return voce;
    }

    /**
     * @brief Avvia l'applicazione.
     * @param args argomenti da riga di comando, non usati
     */
    public static void main(String[] args) {
        launch(args);
    }
}
