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
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ServiceLoader;
import java.util.logging.Level;
import java.util.logging.Logger;

public class IEinlieferungSteuerungImpl implements IEinlieferungSteuerung {

    private static final Logger LOGGER = Logger.getLogger(IEinlieferungSteuerungImpl.class.getName());

    private final EntityManager em;
    private ILagerService iLagerService;

    public IEinlieferungSteuerungImpl() {
        LOGGER.log(Level.FINE, "Konstruktor IEinlieferungSteuerungImpl");
        IDatabase db = new IDatabaseImpl();
        em = db.getEntityManager();

        boolean loadError = false;
        Iterator<ILagerService> iterator = ServiceLoader.load(ILagerService.class).iterator();
        if (iterator.hasNext()) {
            iLagerService = iterator.next();
            iLagerService.setEntityManager(em);
        } else {
            LOGGER.log(Level.SEVERE, "ILagerService-Implementierung wurde nicht gefunden !!!");
            loadError = true;
        }

        if (loadError) {
            LOGGER.log(Level.SEVERE, "IEinlieferungSteuerungImpl: mindestens eine Datenhaltung-Implementierung konnte nicht gefunden werden");
            throw new FindException("Es konnte keine ILagerService-Implementierung gefunden werden");
        }
    }

    @Override
    public List<EinlieferungGrenz> getEinlieferungen() {
        List<Einlieferung> einlieferungen = iLagerService.getAlleEinlieferungen();
        List<EinlieferungGrenz> result = new ArrayList<>();

        for (Einlieferung e : einlieferungen) {
            result.add(konvertiereZuGrenz(e));
        }

        return result;
    }

    @Override
    public List<EinlieferungGrenz> getEinlieferungenVonBisDatum(LocalDate von, LocalDate bis) {
        List<Einlieferung> einlieferungen = iLagerService.getEinlieferungenByDatum(von, bis);
        List<EinlieferungGrenz> result = new ArrayList<>();

        for (Einlieferung e : einlieferungen) {
            result.add(konvertiereZuGrenz(e));
        }

        return result;
    }

    @Override
    public EinlieferungGrenz getEinlieferungById(int id) {
        Einlieferung einlieferung = iLagerService.getEinlieferungById(id);
        return konvertiereZuGrenz(einlieferung);
    }


    private EinlieferungGrenz konvertiereZuGrenz(Einlieferung entity) {
        if (entity == null) return null;

        LieferantGrenz lieferantGrenz = null;
        Lieferant lieferant = entity.getLieferant();
        if (lieferant != null) {
            lieferantGrenz = new LieferantGrenz(lieferant.getLieferantId());
        }

        return new EinlieferungGrenz(
            entity.getEinlieferungId(),
            entity.getCreated(),
            entity.getGesamtpreis(),
            lieferantGrenz
        );
    }
}
