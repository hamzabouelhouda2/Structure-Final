package com.transit.agent;

import com.transit.metrics.EventLog;
import com.transit.metrics.Metrics;
import com.transit.model.CityMap;
import com.transit.model.TestMaps;
import com.transit.settings.UberDispatch;
import com.transit.trip.Fares;
import com.transit.trip.UberRide;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Q6 : l'ordre dans lequel un Uber libre sert les clients, selon la stratégie de dispatch. */
class UberDispatchTest {

    private static final Fares FARES = new Fares(350, 300, 60);
    private static final int MAX_TICKS = 2_000;

    private final CityMap map = TestMaps.street();
    /** Le plus ancien est le plus loin de l'Uber, qui part du nœud 3. */
    private final Customer oldest = customer(1, 0, 0);
    private final Customer middle = customer(2, 4, 5);
    private final Customer newest = customer(3, 3, 10);

    @Test
    void fifoServesCustomersInOrderOfArrival() {
        assertEquals(List.of(oldest, middle, newest), serviceOrder(UberDispatch.FIFO));
    }

    @Test
    void nearestStartsWithTheClosestCustomerEvenIfNewest() {
        assertEquals(newest, serviceOrder(UberDispatch.NEAREST).getFirst());
    }

    /** Fait rouler un seul Uber et note l'ordre dans lequel il réserve les trois clients. */
    private List<Customer> serviceOrder(UberDispatch dispatch) {
        UberRequests requests = new UberRequests(dispatch);
        Uber uber = new Uber("U", map, 3, new Random(1), requests);
        List<Customer> shuffled = List.of(newest, oldest, middle); // l'ordre de la liste ne doit pas compter
        List<Customer> served = new ArrayList<>();
        for (long tick = 11; tick <= MAX_TICKS && served.size() < shuffled.size(); tick++) {
            requests.refresh(shuffled);
            uber.update(tick);
            shuffled.stream()
                    .filter(c -> c.state() != Customer.State.WAITING && !served.contains(c))
                    .forEach(served::add);
        }
        return served;
    }

    private Customer customer(int id, int from, long waitingSince) {
        return new Customer(id, List.of(new UberRide(from, 2)), waitingSince, new BusStops(), new Metrics(), new EventLog(), FARES);
    }
}
