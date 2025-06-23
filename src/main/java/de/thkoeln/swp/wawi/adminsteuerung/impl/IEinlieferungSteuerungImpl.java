package de.thkoeln.swp.wawi.adminsteuerung.impl;

import de.thkoeln.swp.wawi.datenhaltungapi.ILagerService;
import de.thkoeln.swp.wawi.steuerungapi.admin.IEinlieferungSteuerung;
import de.thkoeln.swp.wawi.steuerungapi.grenz.EinlieferungGrenz;
import de.thkoeln.swp.wawi.steuerungapi.grenz.LieferantGrenz;
import de.thkoeln.swp.wawi.steuerungapi.grenz.LieferpositionGrenz;
import de.thkoeln.swp.wawi.steuerungapi.grenz.ProduktGrenz;
import de.thkoeln.swp.wawi.wawidbmodel.entities.Einlieferung;
import de.thkoeln.swp.wawi.wawidbmodel.entities.Lieferant;
import de.thkoeln.swp.wawi.wawidbmodel.impl.IDatabaseImpl;
import de.thkoeln.swp.wawi.wawidbmodel.services.IDatabase;

import javax.persistence.EntityManager;
import java.lang.module.FindException;
import java.time.LocalDate;
import java.util.*;

/**
 * Diese Klasse implementiert das Interface {@link IEinlieferungSteuerung}
 * und stellt zentrale Funktionen zur Verwaltung von Einlieferungen bereit.
 *
 * Hauptfunktionen dieser Steuerung sind:
 * <ul>
 *     <li>Abfrage aller vorhandenen Einlieferungen</li>
 *     <li>Filterung nach Einlieferungen innerhalb eines bestimmten Datumsbereichs</li>
 *     <li>Gezielte Suche nach Einlieferungen anhand ihrer ID</li>
 * </ul>
 *
 * Die Daten werden über das Interface {@link ILagerService} aus der Datenhaltung geladen.
 * Das Setzen des EntityManagers erfolgt automatisch beim Laden des Services.
 *
 * Zuständigkeitsbereich gemäß Anforderung: <b>/LF130/</b>
 *
 * @author Mohamad Nour Hallak
 * @version 1.0
 */

public class IEinlieferungSteuerungImpl implements IEinlieferungSteuerung {

    private final EntityManager em;
    private ILagerService iLagerService;

    public IEinlieferungSteuerungImpl() {
        IDatabase db = new IDatabaseImpl();
        em = db.getEntityManager();

        Iterator<ILagerService> iterator = ServiceLoader.load(ILagerService.class).iterator();
        if (iterator.hasNext()) {
            iLagerService = iterator.next();
            iLagerService.setEntityManager(em);
        } else {
            throw new FindException("Es konnte keine ILagerService-Implementierung gefunden werden.");
        }
    }
    /**
     * Liefert eine vollständige Liste aller im System gespeicherten Einlieferungen.
     *
     * @return Liste von {@link EinlieferungGrenz}-Objekten oder eine leere Liste,
     *         falls keine Einlieferungen vorhanden sind.
     * @throws IllegalStateException bei Problemen mit der Datenbankverbindung
     */
    @Override
    public List<EinlieferungGrenz> getEinlieferungen() {
        List<Einlieferung> entities = iLagerService.getAlleEinlieferungen();
        List<EinlieferungGrenz> result = new ArrayList<>();

        for (Einlieferung e : entities) {
            result.add(konvertiereZuGrenz(e));
        }

        return result;
    }
    /**
     * Gibt alle Einlieferungen zurück, die innerhalb des angegebenen Zeitraums liegen.
     *
     * @param von Startdatum des gewünschten Zeitraums (inklusiv)
     * @param bis Enddatum des gewünschten Zeitraums (inklusiv)
     * @return Liste mit passenden {@link EinlieferungGrenz}-Objekten oder eine leere Liste
     * @throws IllegalStateException bei Fehlern während des Datenbankzugriffs
     */
    @Override
    public List<EinlieferungGrenz> getEinlieferungenVonBisDatum(LocalDate von, LocalDate bis) {
        List<Einlieferung> entities = iLagerService.getEinlieferungenByDatum(von, bis);
        List<EinlieferungGrenz> result = new ArrayList<>();

        for (Einlieferung e : entities) {
            result.add(konvertiereZuGrenz(e));
        }

        return result;
    }
    /**
     * Sucht eine spezifische Einlieferung anhand ihrer ID.
     *
     * @param id ID der gesuchten Einlieferung
     * @return Ein passendes {@link EinlieferungGrenz}-Objekt oder {@code null}, wenn keine gefunden wurde
     * @throws IllegalStateException falls beim Datenbankzugriff ein Fehler auftritt
     */

    @Override
    public EinlieferungGrenz getEinlieferungById(int id) {
        Einlieferung e = iLagerService.getEinlieferungById(id);
        return konvertiereZuGrenz(e);
    }

    /**
     * Wandelt eine {@link Einlieferung}-Entity aus dem Datenbankmodell in ein {@link EinlieferungGrenz}-Objekt um.
     * <p>
     * Überträgt dabei relevante Felder wie ID, Erstellungsdatum, Gesamtpreis, Lieferant sowie zugehörige Lieferpositionen.
     * Falls Lieferpositionen vorhanden sind, werden diese ebenfalls in {@link LieferpositionGrenz}-Objekte überführt.
     * </p>
     *
     * @param entity Die zu konvertierende Einlieferung aus dem Datenbankmodell
     * @return Ein entsprechendes {@link EinlieferungGrenz}-Objekt oder {@code null}, wenn die Eingabe {@code null} ist
     */


    private EinlieferungGrenz konvertiereZuGrenz(Einlieferung entity) {
        if (entity == null) return null;

        Lieferant lieferant = entity.getLieferant();
        LieferantGrenz lieferantGrenz = (lieferant != null)
            ? new LieferantGrenz(lieferant.getLieferantId())
            : null;

        EinlieferungGrenz grenz = new EinlieferungGrenz();
        grenz.setEinlieferungId(entity.getEinlieferungId());
        grenz.setCreated(entity.getCreated());
        grenz.setGesamtpreis(entity.getGesamtpreis());
        grenz.setLieferantGrenz(lieferantGrenz);

        // Optional: Lieferpositionen ergänzen, falls du sie brauchst
        if (entity.getLieferpositionList() != null) {
            List<de.thkoeln.swp.wawi.steuerungapi.grenz.LieferpositionGrenz> posGrenzList = new ArrayList<>();
            for (var pos : entity.getLieferpositionList()) {
                var pGrenz = new de.thkoeln.swp.wawi.steuerungapi.grenz.LieferpositionGrenz();
                pGrenz.setLieferpositionId(pos.getLieferPositionId());
                pGrenz.setAnzahl(pos.getAnzahl());
                pGrenz.setKaufpreis(pos.getKaufpreis());
                posGrenzList.add(pGrenz);
            }
            grenz.setLieferpositionenGrenz(posGrenzList);
        }

        return grenz;
    }
}
