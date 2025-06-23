package de.thkoeln.swp.wawi.adminsteuerung.impl;

import de.thkoeln.swp.wawi.datenhaltungapi.ILagerService;
import de.thkoeln.swp.wawi.steuerungapi.admin.ILagerSteuerung;
import de.thkoeln.swp.wawi.steuerungapi.grenz.*;
import de.thkoeln.swp.wawi.wawidbmodel.entities.*;
import de.thkoeln.swp.wawi.wawidbmodel.exceptions.NoEntityManagerException;
import de.thkoeln.swp.wawi.wawidbmodel.impl.IDatabaseImpl;
import de.thkoeln.swp.wawi.wawidbmodel.services.IDatabase;

import javax.persistence.EntityManager;
import java.lang.module.FindException;
import java.time.LocalDate;
import java.util.*;
/**
 * Diese Klasse implementiert das Interface {@link ILagerSteuerung} und dient
 * der Steuerung und Abfrage von Lagerverkehren innerhalb des Systems.
 *
 * Sie stellt Funktionen zur Verfügung, um:
 * <ul>
 *   <li>den gesamten Lagerverkehr zu ermitteln</li>
 *   <li>Lagerbewegungen in einem definierten Datumsbereich zu filtern</li>
 *   <li>Lagerorte (nicht im Fokus von /LF120/) optional zurückzugeben</li>
 * </ul>
 *
 * Die Kommunikation mit der Datenhaltung erfolgt über {@link ILagerService},
 * welcher dynamisch per {@link ServiceLoader} geladen und konfiguriert wird.
 *
 * Zuständiger Leistungsfall: <b>/LF120/</b>
 *
 * @author Mohamad Nour Hallak
 * @version 1.0
 */

public class ILagerSteuerungImpl implements ILagerSteuerung {

    private final EntityManager em;
    private ILagerService iLagerService;

    public ILagerSteuerungImpl() {
        IDatabase db = new IDatabaseImpl();
        this.em = db.getEntityManager();

        Iterator<ILagerService> iterator = ServiceLoader.load(ILagerService.class).iterator();
        if (iterator.hasNext()) {
            iLagerService = iterator.next();
            iLagerService.setEntityManager(em);
        } else {
            throw new FindException("Es konnte keine ILagerService-Implementierung gefunden werden.");
        }
    }
    /**
     * Liefert eine vollständige Liste aller im System gespeicherten Lagerverkehre.
     *
     * @return Liste mit {@link LagerverkehrGrenz}-Objekten oder eine leere Liste
     * @throws IllegalStateException bei Problemen mit dem EntityManager oder persistenter Speicherung
     */
    @Override
    public List<LagerverkehrGrenz> getLagerverkehre() {
        List<Lagerverkehr> entities = iLagerService.getGesamtLagerverkehr();
        return convertToGrenzList(entities);
    }
    /**
     * Ruft sämtliche Lagerverkehre ab, die im angegebenen Zeitraum stattgefunden haben.
     *
     * @param von Startdatum (inklusiv)
     * @param bis Enddatum (inklusiv)
     * @return Liste mit {@link LagerverkehrGrenz}-Objekten oder eine leere Liste, wenn keine vorhanden
     * @throws IllegalStateException bei fehlender Datenbankverbindung oder Datenbankfehlern
     */
    @Override
    public List<LagerverkehrGrenz> getLagerverkehrVonBisDatum(LocalDate von, LocalDate bis) {
        List<Lagerverkehr> entities = iLagerService.getLagerverkehrByDatum(von, bis);
        return convertToGrenzList(entities);
    }
    /**
     * Gibt eine Liste der verfügbaren Lagerorte zurück.
     * Da diese Methode laut /LF120/ nicht gefordert ist, wird eine leere Liste geliefert.
     *
     * @return Leere Liste von {@link LagerortGrenz}
     */
    @Override
    public List<LagerortGrenz> getLagerorte() {
        // Nicht Teil von /LF120/ -> leere Liste zurückgeben
        return Collections.emptyList();
    }

    /**
     * Wandelt eine Liste von {@link Lagerverkehr}-Entitäten aus dem Datenbankmodell
     * in eine Liste von {@link LagerverkehrGrenz}-Objekten für die Steuerungsschicht um.
     * <p>
     * Dabei werden grundlegende Eigenschaften wie ID, Datum, Status sowie zugehörige
     * {@link EinlieferungGrenz}, {@link BestellungGrenz} und {@link LagerGrenz} übernommen.
     * </p>
     *
     * @param entities Die Liste von {@link Lagerverkehr}-Objekten aus dem Datenbankmodell
     * @return Eine konvertierte Liste von {@link LagerverkehrGrenz}-Objekten
     */


    private List<LagerverkehrGrenz> convertToGrenzList(List<Lagerverkehr> entities) {
        List<LagerverkehrGrenz> result = new ArrayList<>();
        for (Lagerverkehr v : entities) {
            LagerverkehrGrenz g = new LagerverkehrGrenz();
            g.setLagerverkehrId(v.getLagerverkehrId());
            g.setCreated(v.getCreated());
            g.setStatus(v.getStatus());

            if (v.getEinlieferung() != null) {
                EinlieferungGrenz eg = new EinlieferungGrenz();
                eg.setEinlieferungId(v.getEinlieferung().getEinlieferungId());
                eg.setGesamtpreis(v.getEinlieferung().getGesamtpreis());

                List<Lieferposition> lpList = v.getEinlieferung().getLieferpositionList();
                if (lpList != null && !lpList.isEmpty()) {
                    List<LieferpositionGrenz> lpGrenzList = new ArrayList<>();
                    for (Lieferposition lp : lpList) {
                        LieferpositionGrenz gPos = new LieferpositionGrenz();
                        gPos.setLieferpositionId(lp.getLieferPositionId());
                        gPos.setAnzahl(lp.getAnzahl());
                        gPos.setKaufpreis(lp.getKaufpreis());

                        if (lp.getProdukt() != null) {
                            ProduktGrenz p = new ProduktGrenz();
                            p.setProduktId(lp.getProdukt().getProduktId());
                            p.setName(lp.getProdukt().getName());
                            p.setBeschreibung(lp.getProdukt().getBeschreibung());
                            gPos.setProduktGrenz(p);
                            gPos.setProduktName(p.getName());
                            gPos.setProduktBeschreibung(p.getBeschreibung());
                        }

                        lpGrenzList.add(gPos);
                    }
                    eg.setLieferpositionenGrenz(lpGrenzList);
                }

                g.setEinlieferungGrenz(eg);
            }

            if (v.getBestellung() != null) {
                BestellungGrenz bg = new BestellungGrenz();
                bg.setBestellungId(v.getBestellung().getBestellungId());
                bg.setGesamtnetto(v.getBestellung().getGesamtnetto());

                List<Bestellposition> bpList = v.getBestellung().getBestellpositionList();
                if (bpList != null && !bpList.isEmpty()) {
                    List<BestellpositionGrenz> bpGrenzList = new ArrayList<>();
                    for (Bestellposition bp : bpList) {
                        BestellpositionGrenz gPos = new BestellpositionGrenz();
                        gPos.setBestellpositionId(bp.getBestellpositionId());
                        gPos.setAnzahl(bp.getAnzahl());

                        if (bp.getProdukt() != null) {
                            ProduktGrenz p = new ProduktGrenz();
                            p.setProduktId(bp.getProdukt().getProduktId());
                            p.setName(bp.getProdukt().getName());
                            p.setBeschreibung(bp.getProdukt().getBeschreibung());
                            gPos.setProduktGrenz(p);
                            gPos.setProduktName(p.getName());
                            gPos.setProduktBeschreibung(p.getBeschreibung());
                        }

                        bpGrenzList.add(gPos);
                    }
                    bg.setBestellpositionGrenzList(bpGrenzList);
                }

                g.setBestellungGrenz(bg);
            }

            if (v.getLager() != null) {
                LagerGrenz lg = new LagerGrenz();
                lg.setLagerId(v.getLager().getLagerId());
                g.setLagerGrenz(lg);
            }

            result.add(g);
        }
        return result;
    }
}
