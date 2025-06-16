package de.thkoeln.swp.wawi.adminsteuerung.impl;

import de.thkoeln.swp.wawi.datenhaltungapi.ILagerService;
import de.thkoeln.swp.wawi.steuerungapi.admin.ILagerSteuerung;
import de.thkoeln.swp.wawi.steuerungapi.grenz.*;
import de.thkoeln.swp.wawi.wawidbmodel.entities.*;
import de.thkoeln.swp.wawi.wawidbmodel.impl.IDatabaseImpl;
import de.thkoeln.swp.wawi.wawidbmodel.services.IDatabase;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ServiceLoader;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.persistence.EntityManager;
import java.lang.module.FindException;

public class ILagerSteuerungImpl implements ILagerSteuerung {

    private static final Logger LOGGER = Logger.getLogger(ILagerSteuerungImpl.class.getName());
    private final EntityManager em;
    private ILagerService iLagerService;

    public ILagerSteuerungImpl() {
        LOGGER.log(Level.FINE, "Konstruktor ILagerSteuerungImpl");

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
            LOGGER.log(Level.SEVERE, "ILagerSteuerungImpl: mindestens eine Datenhaltung-Implementierung konnte nicht gefunden werden");
            throw new FindException("Es konnte keine ILagerService-Implementierung gefunden werden");
        }
    }

    @Override
    public List<LagerortGrenz> getLagerorte() {
        List<LagerortGrenz> grenzListe = new ArrayList<>();
        List<Lagerort> entityListe = iLagerService.getLagerortListe();

        for (Lagerort ort : entityListe) {
            LagerortGrenz grenz = new LagerortGrenz(ort.getLagerortId());
            grenzListe.add(grenz);
        }

        return grenzListe;
    }

    @Override
    public List<LagerverkehrGrenz> getLagerverkehre() {
        List<LagerverkehrGrenz> grenzListe = new ArrayList<>();
        List<Lagerverkehr> entityListe = iLagerService.getGesamtLagerverkehr();

        for (Lagerverkehr entity : entityListe) {
            LagerverkehrGrenz grenz = konvertiereZuGrenz(entity);
            grenzListe.add(grenz);
        }

        return grenzListe;
    }

    @Override
    public List<LagerverkehrGrenz> getLagerverkehrVonBisDatum(LocalDate von, LocalDate bis) {
        List<LagerverkehrGrenz> grenzListe = new ArrayList<>();
        List<Lagerverkehr> entityListe = iLagerService.getLagerverkehrByDatum(von, bis);

        for (Lagerverkehr entity : entityListe) {
            LagerverkehrGrenz grenz = konvertiereZuGrenz(entity);
            grenzListe.add(grenz);
        }

        return grenzListe;
    }

    private LagerverkehrGrenz konvertiereZuGrenz(Lagerverkehr entity) {
        Integer id = entity.getLagerverkehrId();
        LocalDate created = entity.getCreated();
        String status = entity.getStatus();

        EinlieferungGrenz einlieferungGrenz = null;
        BestellungGrenz bestellungGrenz = null;
        LagerGrenz lagerGrenz = null;

        if (entity.getEinlieferung() != null) {
            einlieferungGrenz = new EinlieferungGrenz(entity.getEinlieferung().getEinlieferungId());
        }

        if (entity.getBestellung() != null) {
            bestellungGrenz = new BestellungGrenz(entity.getBestellung().getBestellungId());
        }

        if (entity.getLager() != null) {
            lagerGrenz = new LagerGrenz(entity.getLager().getLagerId());
        }

        return new LagerverkehrGrenz(id, einlieferungGrenz, bestellungGrenz, created, status, lagerGrenz);
    }

}
