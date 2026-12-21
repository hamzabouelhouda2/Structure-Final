package com.transit.settings;

/** Quel client un Uber libre va chercher ({@code fleet.uberDispatch} du scénario). */
public enum UberDispatch {
    /** Le client le plus proche, à vol d'oiseau. */
    NEAREST,
    /** Le client qui attend depuis le plus longtemps : premier arrivé, premier servi. */
    FIFO
}
