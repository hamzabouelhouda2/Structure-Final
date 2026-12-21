# CarNBus — partie d'Imrane

Imrane Chkhit, personne 3. Branche `imrane/personne3`.

## A. Expérimentation

Mes scénarios : `ville-dense` et `correspondances-cheres`, comparés à `defaut`.

**Méthode :** graine 42, sans fenêtre, de 6 h à 16 h simulées (6 000 ticks). Les chiffres viennent de `Snapshot.stats()` et `Snapshot.waiting()`, les mêmes que ceux du tableau de bord. Le rythme en ×16 est mesuré en faisant tourner le moteur sur son thread pendant 5 secondes.

### Fiche d'expérience (à 16 h)

| Scénario | Heure | En attente (bus / Uber) | Bus FULL | Attente moyenne | Porte-à-porte | Prix moyen | Rythme en ×16 |
|---|---|---|---|---|---|---|---|
| defaut | 16:00 | 41 / 4 | 0 | 26,6 min | 93,4 min | 5,96 $ | 320 ticks/s (visé 320) |
| ville-dense | 16:00 | 32 / 4 | 1 | 27,3 min | 93,4 min | 5,55 $ | 320 ticks/s (visé 320) |
| correspondances-cheres | 16:00 | 38 / 3 | 0 | 26,3 min | 89,7 min | 5,91 $ | 320 ticks/s (visé 320) |

### ville-dense — intersections à 100 px au lieu de 150 px

| | defaut | ville-dense |
|---|---|---|
| Intersections | 80 | 176 (2,2 fois plus) |
| Nœuds au total | 811 | 1 178 (+45 %) |
| Tronçons | 917 | 1 430 |
| Génération de la carte | 12 ms | 27 ms |
| Moteur, sans attente | environ 70 000 ticks/s | environ 70 000 ticks/s |

- **Combien de nœuds de plus ?** 2,2 fois plus d'intersections, mais seulement 45 % de nœuds en plus. Les intersections étant plus proches, chaque route est plus courte et contient moins de points de route.
- **Temps de chargement :** la génération de la carte prend environ 2 fois plus de temps (27 ms au lieu de 12 ms), parce qu'il y a beaucoup plus d'intersections à relier. Ça reste instantané.
- **Rythme du moteur en ×16 :** il tient la cible de 320 ticks/s dans les deux villes. Sans attente, le moteur ferait environ 70 000 ticks/s dans les deux cas : il reste très en dessous de sa limite.
- **Durée des trajets :** presque la même (93,4 min dans les deux villes). La ville a plus de rues, mais les bus ne roulent pas plus vite, et il y a toujours 7 lignes.
- **Pourquoi ?** Une ville plus dense ajoute surtout des rues, pas des bus. Le temps de trajet dépend surtout du nombre de lignes, de bus et de correspondances, qui ne changent presque pas.

### correspondances-cheres — une correspondance estimée à 30 min

| À 16 h | defaut | correspondances-cheres |
|---|---|---|
| Correspondances faites | 373 | 318 (−15 %) |
| File bus aux arrêts de correspondance | 26 sur 41 | 23 sur 38 |
| Porte-à-porte | 93,4 min | 89,7 min |
| Clients arrivés | 297 | 301 |

- **Les clients évitent-ils les correspondances ?** Oui : 15 % de correspondances en moins. Dijkstra compte 30 min pour chaque changement de ligne, donc il préfère des trajets sur une seule ligne, même un peu plus longs en distance.
- **Les trajets s'allongent-ils ?** Non, ils raccourcissent un peu (89,7 min au lieu de 93,4 min). Les 30 min sont seulement une **estimation** utilisée pour choisir le trajet. En réalité, une correspondance oblige à attendre un deuxième bus, parfois plein. En les évitant, les clients évitent aussi ces attentes.
- **Les files se déplacent-elles ?** Un peu : il y a moins de clients en attente aux arrêts de correspondance (23 au lieu de 26).
- **Le coût perçu :** pour choisir un trajet, ce qui compte n'est pas seulement le temps à bord, mais aussi la gêne de changer de bus. Donner un coût plus réaliste aux correspondances change les choix des clients, et peut même améliorer le temps réel.

### Limites de ces mesures

| Limite | Conséquence | Amélioration |
|---|---|---|
| Une seule graine (42) | Les écarts de quelques minutes peuvent venir du hasard. | Répéter avec plusieurs graines et faire la moyenne. |
| Le rythme est mesuré sans fenêtre | Le dessin de l'interface peut ralentir le moteur sur un autre ordinateur. | Mesurer aussi avec la fenêtre ouverte, en ×16. |
| Le porte-à-porte ne compte que les clients arrivés | Les clients encore en attente, souvent les plus longs, manquent à la moyenne. | Afficher aussi l'ancienneté des clients encore en attente. |

## B. Exploration

### 4. trip

**4.1 Qu'est-ce qu'un `Boarding` ? Pourquoi une paire (arrêt, ligne) ?**
- Un `Boarding` veut dire « à cet arrêt, sur cette ligne ». C'est un nœud du graphe de `BusNetwork`.
- Depuis un `Boarding`, on peut :
  - **rouler** jusqu'à l'arrêt suivant de la même ligne (`addRides`) ;
  - **changer de ligne** au même arrêt, ce qui coûte `transferMinutes` (`addTransfers`).
- Avec un simple arrêt comme nœud, changer de ligne serait gratuit : Dijkstra ne verrait pas les correspondances.
- **Exemple :** dans `correspondances-cheres`, une correspondance coûte 30 min. Grâce aux paires (arrêt, ligne), Dijkstra préfère un trajet un peu plus long sur une seule ligne plutôt qu'un trajet court avec deux correspondances.

**4.2 Comment `toRides` crée-t-il les `BusRide` ?**
- Il parcourt le chemin de Dijkstra, un `Boarding` à la fois.
- Tant que la ligne reste la même, la course continue.
- Quand la ligne change, il ferme la course et en commence une nouvelle à cet arrêt.
- **Exemple** (`TestMaps.cross()`, de 0 à 6) : (0, l5) → (2, l5) → (2, l7) → (6, l7) donne `BusRide(5, 0, 2)` puis `BusRide(7, 2, 6)`, avec une correspondance à l'arrêt 2.

**4.3 Pourquoi `Ride` est-elle `sealed` ?**
- `sealed interface Ride permits BusRide, UberRide` : il n'existe **que ces deux sortes** de course.
- Dans `Snapshot.view`, le `switch` traite `BusRide` et `UberRide` **sans `default`**.
- Si on ajoute une nouvelle sorte de course, le compilateur signale le `switch` incomplet. On évite ainsi un bug caché.

**4.4 Pourquoi les tarifs sont-ils en cents dans un `long` ?**
- Un `double` ne représente pas exactement la plupart des nombres décimaux. En additionnant de l'argent, les erreurs s'accumulent.
- En cents (`long`), tout est un nombre entier, donc exact.
- **Exemple :** additionner `0.6` (prix d'une minute d'Uber) dix fois donne `5.999999999999999`, pas `6.0`. En cents : 60 × 10 = 600.

### 5. agent

**5.1 Que fait un `Bus` à un terminus ?**
- Il s'arrête 1 minute, comme à tout arrêt (`dwellTicksLeft = STOP_DWELL_TICKS`).
- Ensuite, `departToNextNode()` voit qu'il est au bout de la ligne, **inverse sa direction** (demi-tour) et repart.

**5.2 Machine à états d'un `Customer`**

```
WAITING ──tryClaim() [Uber]──▶ ASSIGNED ──pickedUp() [Uber]──▶ IN_TRANSIT
WAITING ──tryToBoard() [client]────────────────────────────────▶ IN_TRANSIT
IN_TRANSIT ──finishRide(), il reste une course──▶ WAITING   (correspondance)
IN_TRANSIT ──finishRide(), dernière course──────▶ ARRIVED
```

- **En bus**, c'est le **client** qui change ses états (`tryToBoard`, `getOffAtLastStop`).
- **En Uber**, c'est l'**Uber** qui les change (`tryClaim`, `pickedUp`, `droppedOff`).

**5.3 Composition plutôt qu'héritage**
- `Bus` et `Uber` **possèdent** un `Movement`, qui sait avancer de nœud en nœud.
- **Avantages :** `Movement` se teste seul (`MovementTest`), et modifier `Bus` ne casse pas `Uber`.
- **Avec l'héritage** (une classe `Vehicle`), un changement dans la classe mère toucherait les deux à la fois. On ne perd rien : l'interface `Agent` permet déjà de traiter tous les acteurs de la même façon.

**5.4 La boucle de `Bus.tryBoard()`**
- Elle utilise `compareAndSet` : la place n'est prise **que si personne d'autre ne l'a prise entre-temps**. Sinon, on recommence.
- **Sans cette boucle** (`if (passengers < capacity) passengers++;`), avec un bus de 5 places qui a 4 passagers :
  1. Le client A lit 4 : il reste une place.
  2. Le client B lit 4 : il reste une place.
  3. A écrit 5.
  4. B écrit 5.
  - **Résultat :** 6 personnes dans le bus, mais le compteur affiche 5.
- **Avec la boucle :** le `compareAndSet` de B échoue, B relit 5 et attend le bus suivant (`BoardingRaceTest`).

**5.5 Même chose avec `Customer.tryClaim()`**
- `tryClaim()` fait `compareAndSet(WAITING, ASSIGNED)`.
- **Sans ça**, deux Uber lisent WAITING en même temps et vont chercher **le même client**.
- **Avec ça**, un seul réussit. L'autre passe au client suivant (`ClaimRaceTest`).

**5.6 À quoi servent `VehicleView` et `CustomerView` ?**
- Ce sont des **photos immuables** d'un véhicule ou d'un client, prises par le moteur à la fin du tick.
- L'interface tourne sur un **autre thread**. Si elle lisait un `Bus` pendant que le moteur le modifie, elle pourrait voir un état à moitié mis à jour.
- Une photo ne change plus, donc l'interface peut la lire sans risque.

### 8. ui

**8.1 Pourquoi dessiner la ville une seule fois (`MapRenderer`) ?**
- La ville ne change jamais : on la dessine une fois dans une image, et on la redessine seulement si la fenêtre change de taille.
- À chaque image, on colle cette image, puis on dessine les véhicules par-dessus.
- **Sinon :** environ 900 tronçons × 60 images par seconde, soit plus de 55 000 traits par seconde. La fenêtre deviendrait lente et saccadée.

**8.2 Comment le mouvement reste-t-il fluide ?**
- Le moteur calcule 20 positions par seconde, mais l'écran est redessiné environ 60 fois par seconde.
- Chaque véhicule garde sa position **d'avant** et sa position **actuelle**.
- `alpha` = la fraction du tick déjà écoulée (de 0 à 1), calculée dans `SimulationPanel.drawVehicles` :
  `alpha = (maintenant - publishedAtNanos) / tickPeriodNanos`
- Le véhicule est dessiné entre les deux positions : `x = previousX + (x - previousX) × alpha`.

**8.3 Qui appelle `DashboardPanel.refresh()` ?**
- Le `javax.swing.Timer` de `MainWindow`, toutes les **16 ms** (environ 60 fois par seconde).
- Il s'exécute sur l'**EDT**, le thread de l'interface Swing.

**8.4 Le chemin d'une nouvelle statistique**
1. `Metrics` : un compteur thread-safe, mis à jour par les clients.
2. `Snapshot.capture` : lu à la fin du tick, sur le thread du moteur.
3. `Snapshot.Stats` : copié dans le `Snapshot`, qui est immuable.
4. `StudentPanel` : affiché dans « Vos fonctionnalités », sur le thread de l'interface.

### 10.3 Ajouter un vélo en libre-service

**À créer :**
- `BikeRide` : une nouvelle sorte de course.
- `Bike` : un vélo qui possède un `Movement`, comme `Bus` et `Uber`.
- `BikeStations` : les stations et leurs vélos libres, avec un `AtomicInteger` pour que deux clients ne prennent pas le même dernier vélo.

**À modifier :**
- `Ride` : ajouter `BikeRide`. Le compilateur montre ensuite chaque `switch` à compléter.
- `Customer` : prendre et déposer un vélo.
- `CustomerView` et `VehicleView` : ajouter `BIKE`.
- `CityMap`, `MapGenerator` et `MapStore` : placer et sauvegarder les stations.
- `TripPlanner`, `CustomerSpawner` et `Simulation` : planifier, créer et faire avancer les trajets à vélo.
- `Settings`, `Fares` et `Metrics` : les réglages, le prix et les recettes.
- L'interface (`VehicleRenderer`, `SimulationPanel`, `DashboardPanel`) : l'affichage.

## C. Développement — Imrane

### Q2 — Les clients par ligne
- **Structure :** une `HashMap<Integer, Integer>` (ligne → nombre de clients qui attendent un bus).
- **Où :** dans `Snapshot.capture`, pendant la boucle qui existait déjà sur les clients, avec `merge(ligne, 1, Integer::sum)`.
- **Pourquoi :** compter coûte O(1) par client. La table est copiée avec `Map.copyOf` pour que l'interface ne puisse pas la modifier.
- **Complexité :** O(n) en temps pour n clients, O(L) en mémoire pour L lignes.
- **Et une `TreeMap` ?** Elle serait triée tout de suite, mais chaque ajout coûterait O(log L), donc O(n log L) au total. On trie donc seulement à l'affichage, dans `StudentPanel` : O(L log L) sur environ 7 lignes.

### Q7 — Mémoriser les itinéraires
- **Structure :** une `HashMap<StopPair, List<BusRide>>` dans `TripPlanner`. La clé est un `record StopPair(origin, destination)`.
- **Pourquoi un `record` ?** Son `equals` compare les deux arrêts. Un `int[]` comparerait les adresses, et le cache ne marcherait jamais.
- **Fonctionnement :** `computeIfAbsent` renvoie le trajet déjà connu en O(1), sinon lance Dijkstra en O((V + E) log V) et garde le résultat.
- **Mémoire :** 51 arrêts, donc au plus 51 × 50 = 2 550 paires, environ 400 Ko.
- **Thread-safe ?** Non, pas besoin : seul le thread du moteur appelle `planByBus`.
- **Gain mesuré :** 10 000 appels (`RouteCacheBenchmark`), de 151 à 166 ms sans cache contre 34 à 43 ms avec, soit environ 4 fois plus vite selon l'exécution.

### Q11 — Le journal des événements
- **Structures :** une `ConcurrentLinkedQueue` (les clients y déposent les événements) et une `ArrayDeque` (le moteur y garde les 10 derniers).
- **Pourquoi :** les clients publient **depuis plusieurs threads à la fois**. La `ConcurrentLinkedQueue` est thread-safe, et `offer` coûte O(1).
- **Le moteur** vide la file avec `poll()` jusqu'à `null`, puis garde les 10 plus récents (`addFirst`, `removeLast`) : O(1) par événement, O(10) en mémoire.
- **L'`ArrayDeque` n'a pas besoin d'être thread-safe :** seul le moteur y touche.
- **Avec une `ArrayList` :** sur 80 000 ajouts par 8 threads, jusqu'à 31 430 événements perdus, et des cases vides (`null`), parce que `size++` n'est pas atomique.
- **`EventLog` est dans `metrics`** (et non dans `engine`) pour éviter une dépendance circulaire entre `agent` et `engine`.

### Q15 — Une ville en damier
- **Structure :** un tableau 2D `int[rangée][colonne]` qui garde le numéro de chaque intersection.
- **Fonctionnement :** les intersections sont placées sur une grille, avec un petit décalage au hasard (10 px au plus). Chacune est reliée à sa voisine **de droite** et **du dessous**.
- **Complexité :** O(rangées × colonnes) en temps et en mémoire.
- **Position ↔ indice :** `indice = r × colonnes + c`, et inversement `r = indice / colonnes`, `c = indice % colonnes`.
- **Nombre de routes :** r × (c − 1) + c × (r − 1), soit 229 pour la ville par défaut (9 × 14).
- **Réglage :** `city.roadLayout = organique | damier`, et le scénario `damier`.
- **Comparaison** (graine 42, jusqu'à 16 h) :

| | Organique | Damier |
|---|---|---|
| Intersections | 80 | 126 |
| Nœuds | 811 | 792 |
| Attente moyenne | 26,9 min | 31,3 min |
| Trajet porte-à-porte | 93,9 min | 100,2 min |

  Les trajets sont un peu plus longs en damier : on ne peut pas couper en diagonale.

## D. Test individuel retenu — trip

**Test retenu :** `RouteCacheTest` (paquetage `trip`).

**Comportement vérifié :** un deuxième appel identique à `planByBus` renvoie le trajet mémorisé sans relancer Dijkstra, et le cache donne exactement les mêmes trajets que Dijkstra pour toutes les paires d'arrêts de la ville.

**Cas limite :** la liste mémorisée est partagée par plusieurs clients, donc elle ne doit pas pouvoir être modifiée : `add` lance une `UnsupportedOperationException`.
