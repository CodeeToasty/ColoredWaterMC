package com.codeetoasty.colwater.fluid;

/** The result of examining the neighboring cells of a possible mixture. */
final class MixingRule {
    enum Contact { ACTIVE, INACTIVE, UNKNOWN }

    private MixingRule() {}

    static Contact contact(boolean green, boolean yellow, boolean unloadedNeighbor) {
        if (green && yellow) return Contact.ACTIVE;
        return unloadedNeighbor ? Contact.UNKNOWN : Contact.INACTIVE;
    }

    static boolean canReplace(boolean source, Contact contact) {
        return !source && contact == Contact.ACTIVE;
    }
}
