module de.thkoeln.swp.wawi.adminsteuerung {
    requires de.thkoeln.swp.wawi.wawidbmodel;
    requires transitive de.thkoeln.swp.wawi.componentcontroller;
    requires java.logging;
    requires de.thkoeln.swp.wawi.steuerungapi;
    requires de.thkoeln.swp.wawi.datenhaltungapi;

    exports de.thkoeln.swp.wawi.adminsteuerung.impl;
    uses de.thkoeln.swp.wawi.datenhaltungapi.ILagerService;
    uses de.thkoeln.swp.wawi.datenhaltungapi.ICRUDProdukt;
}
