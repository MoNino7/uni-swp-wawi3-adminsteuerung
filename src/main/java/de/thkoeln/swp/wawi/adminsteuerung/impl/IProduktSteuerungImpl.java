package de.thkoeln.swp.wawi.adminsteuerung.impl;

import de.thkoeln.swp.wawi.datenhaltungapi.ICRUDProdukt;
import de.thkoeln.swp.wawi.steuerungapi.admin.IProduktSteuerung;
import de.thkoeln.swp.wawi.steuerungapi.grenz.ProduktGrenz;
import de.thkoeln.swp.wawi.wawidbmodel.entities.Produkt;
import de.thkoeln.swp.wawi.wawidbmodel.impl.IDatabaseImpl;
import de.thkoeln.swp.wawi.wawidbmodel.services.IDatabase;

import javax.persistence.EntityManager;
import java.lang.module.FindException;
import java.util.Iterator;
import java.util.List;
import java.util.ServiceLoader;
import java.util.logging.Level;
import java.util.logging.Logger;

public class IProduktSteuerungImpl implements IProduktSteuerung {
    private static final Logger LOGGER = Logger.getLogger(ICRUDProdukt.class.getName());

    private final EntityManager em;
    private ICRUDProdukt icrudProdukt;

    public IProduktSteuerungImpl() {
        LOGGER.log(Level.FINE, "Konstruktor IProduktSteuerungImpl");

        IDatabase db = new IDatabaseImpl();
        em = db.getEntityManager();

        boolean loadError = false;
        Iterator<ICRUDProdukt> iterator = ServiceLoader.load(ICRUDProdukt.class).iterator();
        if (iterator.hasNext()) {
            icrudProdukt = iterator.next();
            icrudProdukt.setEntityManager(em);
        } else {
            LOGGER.log(Level.SEVERE, "ICRUDProdukt-Implementierung wurde nicht gefunden !!!");
            loadError = true;
        }

        if (loadError) {
            LOGGER.log(Level.SEVERE, "IProduktSteuerungImpl: mindestens eine Datenhaltung-Implementierung konnte nicht gefunden werden");
            throw new FindException("Es konnte keine ICRUDProdukt-Implementierung gefunden werden");
        }
    }

    @Override
    public List<ProduktGrenz> getProdukte() {
        return null;
    }

    @Override
    public boolean addProdukt(ProduktGrenz produktGrenz) {
        if(produktGrenz==null){
            return false;
        }
        Produkt produkt = new Produkt();
        produkt.setProduktId(0);
        produkt.setName(produktGrenz.getName());
        // produkt.setKategorie(produktGrenz.getKategorieGrenz());

        em.getTransaction().begin();

        boolean erfolgreich = icrudProdukt.insertProdukt(produkt);
        if (erfolgreich)
            em.getTransaction().commit();
        else
            em.getTransaction().rollback();
        return false;
    }

    @Override
    public boolean deleteProdukt(int i) {
        return false;
    }

    @Override
    public boolean updateProdukt(ProduktGrenz produktGrenz) {
        return false;
    }

    @Override
    public boolean aktiviereProdukte(int i) {
        return false;
    }

    @Override
    public boolean deaktiviereProdukte(int i) {
        return false;
    }
}
