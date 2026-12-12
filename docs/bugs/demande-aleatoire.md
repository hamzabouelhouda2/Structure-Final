# La flotte Uber modifie la demande à graine constante

**Détection et correction** — Codex, préparation de la partie de Hamza. Commit 5bd1fd7 sur la branche hamza/graphes.

## Symptôme

Des essais initiaux de même graine ont produit des demandes différentes. Cela empêche de comparer correctement les flottes. Pour isoler le problème, le test compare uniquement les trajets demandés avant tout déplacement.

## Étapes pour reproduire

1. Utiliser la version juste avant la correction, qui contient déjà DemandSeedTest.
2. Garder la ville par défaut, la graine 42 et les mêmes réglages de clients. Comparer 5 Uber à 0 en changeant seulement fleet.ubers. Le scénario fourni sans-uber changerait aussi la clientèle.
3. Lancer mvn -Dtest=DemandSeedTest test. Le test appelle les deux générateurs à chaque tick pendant une heure simulée, sans fenêtre ni réglage de vitesse.

## Résultat attendu et obtenu

Les deux listes devraient être identiques à chaque tick. Au tick 9, soit 6 h 00 min 54 s, la première contient un trajet par les lignes 22, 14 et 62. La seconde est vide.

## Recherche et cause

Le test échoue avant même de mettre les véhicules en mouvement. Le parallélisme des déplacements ne peut donc pas expliquer à lui seul le résultat. Dans le constructeur de Simulation, chaque position initiale d’Uber consomme un tirage. Le même objet Random servait ensuite à CustomerSpawner.nextTrips et à Uber.wanderToRandomNeighbor. Les tirages des véhicules décalaient donc ceux de la demande.

## Correction

Le générateur de clients reçoit son propre Random initialisé avec la graine du scénario. Les déplacements des Uber ne le consomment plus. Cela ne garantit pas que deux exécutions concurrentes attribueront chaque client au même véhicule.

## Test de non-régression

DemandSeedTest.changingOnlyUberCountKeepsTheSameCustomerRequests compare les listes de trajets sur 600 ticks. Échec au tick 9 avant la correction, réussite après.
