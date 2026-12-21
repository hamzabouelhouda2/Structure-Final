package com.transit.agent;

import com.transit.settings.UberDispatch;
import com.transit.trip.UberRide;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/**
 * Les clients qui attendent un Uber pendant ce tick et que personne n'a encore réservés, du plus ancien
 * au plus récent.
 *
 * <p>Reconstruit par le thread du moteur avant la phase parallèle des Uber, puis seulement lu. Plusieurs
 * Uber peuvent voir le même client : {@link Customer#tryClaim()} décide qui l'obtient. Pendant la phase
 * parallèle, personne ne retire de client de la file : {@link ArrayDeque} n'est pas thread-safe, mais la
 * lire à plusieurs sans la modifier est sans danger.
 */
public final class UberRequests {

    private final UberDispatch dispatch;
    private Deque<Customer> open = new ArrayDeque<>();

    /** Avec la stratégie par défaut : le client le plus proche. */
    public UberRequests() {
        this(UberDispatch.NEAREST);
    }

    public UberRequests(UberDispatch dispatch) {
        this.dispatch = dispatch;
    }

    // FAIT Q6 (★★) : stratégie « premier arrivé, premier servi » avec une file (ArrayDeque) — voir docs/QUESTIONS.md
    public void refresh(List<Customer> customers) {
        List<Customer> requests = new ArrayList<>();
        for (Customer c : customers) {
            if (c.state() == Customer.State.WAITING && c.currentRide() instanceof UberRide) {
                requests.add(c);
            }
        }
        requests.sort(Comparator.comparingLong(Customer::waitingSince));
        open = new ArrayDeque<>(requests);
    }

    /** La file, en lecture seule : celui qui attend depuis le plus longtemps en tête. */
    public Collection<Customer> open() {
        return Collections.unmodifiableCollection(open);
    }

    public UberDispatch dispatch() {
        return dispatch;
    }
}
