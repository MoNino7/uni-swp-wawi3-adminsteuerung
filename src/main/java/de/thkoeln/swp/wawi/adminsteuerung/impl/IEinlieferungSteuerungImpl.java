package de.thkoeln.swp.wawi.adminsteuerung.impl;

import de.thkoeln.swp.wawi.datenhaltungapi.ILagerService;
import de.thkoeln.swp.wawi.steuerungapi.admin.IEinlieferungSteuerung;
import de.thkoeln.swp.wawi.steuerungapi.grenz.EinlieferungGrenz;
import de.thkoeln.swp.wawi.steuerungapi.grenz.LieferantGrenz;
import de.thkoeln.swp.wawi.wawidbmodel.entities.Einlieferung;
import de.thkoeln.swp.wawi.wawidbmodel.entities.Lieferant;
import de.thkoeln.swp.wawi.wawidbmodel.impl.IDatabaseImpl;
import de.thkoeln.swp.wawi.wawidbmodel.services.IDatabase;

import javax.persistence.EntityManager;
import java.lang.module.FindException;
import java.time.LocalDate;
import java.util.*;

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

    @Override
    public List<EinlieferungGrenz> getEinlieferungen() {
        List<Einlieferung> entities = iLagerService.getAlleEinlieferungen();
        List<EinlieferungGrenz> result = new ArrayList<>();

        for (Einlieferung e : entities) {
            result.add(konvertiereZuGrenz(e));
        }

        return result;
    }

    @Override
    public List<EinlieferungGrenz> getEinlieferungenVonBisDatum(LocalDate von, LocalDate bis) {
        List<Einlieferung> entities = iLagerService.getEinlieferungenByDatum(von, bis);
        List<EinlieferungGrenz> result = new ArrayList<>();

        for (Einlieferung e : entities) {
            result.add(konvertiereZuGrenz(e));
        }

        return result;
    }

    @Override
    public EinlieferungGrenz getEinlieferungById(int id) {
        Einlieferung e = iLagerService.getEinlieferungById(id);
        return konvertiereZuGrenz(e);
    }

    private EinlieferungGrenz konvertiereZuGrenz(Einlieferung entity) {
        if (entity == null) return null;

        Lieferant lieferant = entity.getLieferant();
        LieferantGrenz lieferantGrenz = (lieferant != null) ? new LieferantGrenz(lieferant.getLieferantId()) : null;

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
