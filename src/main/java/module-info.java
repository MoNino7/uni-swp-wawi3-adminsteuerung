module de.thkoeln.swp.wawi.adminsteuerung {
    requires de.thkoeln.swp.wawi.wawidbmodel;
    requires transitive de.thkoeln.swp.wawi.componentcontroller;
    requires java.logging;

    exports de.thkoeln.swp.wawi.adminsteuerung.impl;
}
