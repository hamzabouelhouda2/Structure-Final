# CarNBus — partie d'Adam

Questions : Q1, Q3, Q6, Q13. Exploration : sections 2, 6, 7 et 10.2. Test : agent.

## A. Expérimentation

On a lancé chaque scénario à ×16 à partir de 6 h (graine 42, sans heure de pointe), puis on a mis sur pause vers 16 h et noté le tableau de bord. « En attente bus » = « En attente » moins la file Uber.

| Scénario | Heure | En attente bus | En attente Uber | Attente moyenne | Porte-à-porte | Occupation des bus | Plus longue attente |
|---|---|---|---|---|---|---|---|
| defaut | 16:14 | 35 | 6 | 26,4 min | 93,5 min | 30 % | 126 min |
| gros-bus | 16:06 | 38 | 5 | 24,8 min | 89,7 min | 3 % | 122 min |
| terminus-populaires | 16:11 | 42 | 5 | 29,4 min | 95,4 min | 20 % | 226 min |
| stress-test | 16:04 | 238 | 711 | 12,4 min | 80,7 min | 18 % | 541 min |

![defaut vers 16 h](captures/defaut.jpg)

### gros-bus

Avec la fenêtre, passer de 5 à 40 places fait baisser l'occupation de 30 % à 3 %, mais l'attente moyenne baisse seulement de 26,4 à 24,8 min.

![gros-bus vers 16 h : occupation 3 %](captures/gros-bus.jpg)

On a aussi essayé plusieurs capacités sur 24 h, avec un petit programme sans fenêtre, pour voir à partir de quand la file arrête de grossir :

- 2 places : la file monte tout le temps (57 clients à 10 h, 272 le lendemain à 6 h).
- 3 places : elle monte encore (40 → 123).
- 4 places : elle monte lentement (29 → 54).
- 5 places : elle reste entre 25 et 47. C'est la plus petite capacité qui semble stable.

Au-dessus de 8 places, ça ne change presque plus rien : l'attente reste autour de 25 min. Les recettes des bus ne changent presque pas (1 046,50 $ en defaut et 1 022,00 $ avec gros-bus), parce que ce sont les mêmes clients qui finissent par monter.

Donc 40 places, ce n'est pas un bon investissement ici. Les bus sont remplis à 3 % au lieu de 30 %, et on gagne moins de 2 minutes d'attente. Ce qui fait attendre les gens, c'est surtout le temps entre deux bus, pas le manque de places. On n'a pas pu calculer la rentabilité, car le modèle ne donne pas le prix d'un bus. On a aussi testé une seule graine.

### terminus-populaires

Dans la fenêtre, il y a un peu plus de monde qui attend un bus (42 au lieu de 35), et la plus longue attente passe de 126 à 226 min.

![terminus-populaires vers 16 h](captures/terminus-populaires.jpg)

Avec le programme sans fenêtre, on a mesuré l'occupation des bus selon la moitié de ligne où ils se trouvent :

| | Bus qui part d'un terminus | Bus qui arrive à un terminus |
|---|---|---|
| defaut | 21 % | 29 % |
| terminus-populaires | 18 % | 33 % |

Les bus qui repartent ne sont pas vides, mais ils sont presque deux fois moins remplis. C'est normal : personne n'apparaît au terminus, donc le bus prend seulement les gens des arrêts suivants. Comme une ligne a deux terminus, il y a quand même du monde qui va vers l'autre bout.

On a aussi vu que 65 % de l'attente se passe aux 13 arrêts de correspondance (sur 51 arrêts). Les files se forment surtout là où on change de ligne.

Une vraie société de transport pourrait mettre plus de bus dans le sens chargé, ou faire revenir certains bus au centre sans s'arrêter.

### stress-test

Le moteur tient : à ×16, le tableau de bord affiche un rythme de 320,0 ticks/s à 10 h 30 et de 319,3 ticks/s à 15 h 53, pour 320 visés.

![stress-test à 15 h 53 : rythme du moteur 319,3 ticks/s](captures/stress-test-rythme.jpg)
 Sans limite de vitesse, il fait environ 5 000 ticks/s, donc il a beaucoup de marge.

Avec un profileur, on a vu ce qui prend le plus de temps :
- `Snapshot.capture` : 22 %
- le tri des demandes dans `Uber.requestsByDistance` : 20 %
- `TripPlanner` : 15 %
- `UberRequests.refresh` : 14 %

L'indice de l'énoncé est donc correct : chaque Uber libre trie toutes les demandes, en O(D log D). Mais ce n'est pas la seule chose qui coûte.

Le vrai problème, ce sont les Uber. À 16 h 04, 711 clients attendent un Uber, 39 Uber sur 40 sont occupés, et le plus ancien attend depuis 561 min. Seulement 6 443 clients sur 8 043 sont arrivés. Une heure plus tard, à 17 h 01, la file Uber est passée à 787 clients et le plus ancien attend depuis 627 min. Sans fenêtre, on voit que la file ne s'arrête jamais de grossir : 236 clients à 9 h 20, 709 à 16 h, 1 396 à 2 h. La mémoire reste petite (2 ou 3 Mo), mais elle grossit avec le nombre de clients, donc sur un très long essai elle finirait par compter.

![stress-test à 16 h 04](captures/stress-test-16h04.jpg)

![stress-test à 17 h 01 : la file Uber a encore grossi](captures/stress-test-17h01.jpg)

### Limites du modèle

- Le prix d'un bus n'existe pas, donc on ne peut pas dire si un plus gros bus est rentable.
- La demande ne change pas pendant la journée. Une vraie heure de pointe pourrait dépasser une petite capacité.
- L'attente moyenne compte seulement les gens qui sont montés. Dans stress-test, 12,4 min cache des clients qui attendent depuis plus de 9 h.

## B. Exploration

### 2. settings

1. Les valeurs par défaut sont dans `src/main/resources/simulation.properties`. Quand on choisit `gros-bus`, `ScenarioChooser` appelle `Scenarios.load("gros-bus")`. Ça ouvre le fichier `/scenarios/gros-bus.properties` avec `Resources.open`. Ensuite `Settings.withOverrides` charge d'abord toutes les valeurs par défaut, puis le scénario remplace seulement `fleet.busCapacity`. À la fin, `Settings.from` vérifie chaque valeur avec `Keys` et crée l'objet `Settings`.
2. Les fichiers sont lus comme des ressources du classpath, pas avec un chemin sur le disque. Donc le bouton Play marche peu importe le dossier où IntelliJ lance le programme. Ça marcherait aussi dans un `.jar`, où le fichier n'existe pas vraiment sur le disque.
3. Avec `fleet.busCapacity = 0`, le programme s'arrête tout de suite avec le message `fleet.busCapacity = 0 : hors plage [1 .. 100]`. C'est `Keys.check` qui refuse la valeur. Dans la fenêtre, `ScenarioChooser` affiche « Scénario invalide ». Sans cette vérification, la simulation démarrerait avec des bus toujours pleins et personne ne pourrait monter. Ce serait beaucoup plus dur de trouver la cause.

### 6. metrics

1. `compteur++` se fait en trois étapes : lire, ajouter 1, écrire. Si deux threads lisent 41 en même temps, les deux écrivent 42. Il y a eu deux montées, mais une seule est comptée.
2. `LongAdder` sépare le compteur en plusieurs cases, donc les threads ne se bloquent pas entre eux. `sum()` additionne les cases à la fin. C'est bien quand il y a beaucoup d'écritures et peu de lectures. `AtomicLong` est mieux quand on a besoin de la valeur exacte tout de suite, par exemple pour comparer ou garder un maximum (comme en Q1).
3. On a remplacé `delivered` par un simple `long`. `MetricsRaceTest` a échoué les trois fois : 772 217, 789 575 et 759 278 au lieu de 800 000. Le résultat change à chaque fois, c'est une race condition. On a ensuite remis le code comme avant.

### 7. engine

1. Un tick a 4 phases :
   1. les bus avancent un par un ;
   2. les Uber agissent en parallèle ;
   3. les clients descendent, puis montent, en parallèle ;
   4. le moteur fait le bilan : il retire les clients arrivés, ajoute les nouveaux et publie le `Snapshot`.

   Les phases 2 et 3 sont en parallèle parce qu'il y a beaucoup d'agents presque indépendants. Le bilan reste sur un seul thread parce qu'il modifie la liste `customers`, qui n'est pas thread-safe. Les bus avancent en premier pour que les clients voient des bus immobiles.
2. `run()` calcule l'heure du prochain tick avec `nextTick += tickPeriodNanos()`, puis attend avec `parkNanos`. Comme on part de l'heure prévue, les petits retards ne s'additionnent pas. Si le moteur est en retard, il enchaîne les ticks sans dormir. Si le retard dépasse 0,25 s, il repart à zéro.
3. `DashboardPanel` regarde combien de ticks ont été faits pendant la dernière seconde. Si c'est moins que la cible, le moteur n'arrive pas à suivre : la simulation avance moins vite, mais les résultats restent les mêmes.
4. On a mis un point d'arrêt dans `Customer.update`, mais il n'est jamais atteint. Le moteur appelle directement `getOffIfArrived` et `boardIfPossible`, et `update` sert seulement dans les tests. Avec un point d'arrêt dans `getOffIfArrived`, on voit les threads `simulation-engine`, `ForkJoinPool.commonPool-worker-1` et `AWT-EventQueue-0`. Avec `parallelStream`, le thread du moteur travaille aussi. Après Q13, ce sont les threads `simulation-worker-1` à `4` qui travaillent, et le moteur attend.
5. Les données partagées :

   | Donnée | Qui écrit | Qui lit | Protection |
   |---|---|---|---|
   | `Bus.passengers` | les clients | les clients, le moteur | `AtomicInteger` |
   | `Customer.state` | Uber et clients | Uber, clients, moteur | `AtomicReference` |
   | compteurs de `Metrics` | Uber, clients, moteur | le moteur | `LongAdder` (et `AtomicLong` pour Q1) |
   | `Simulation.snapshot` | le moteur | l'interface | `volatile` + objet immuable |
   | `speed`, `paused` | l'interface | le moteur | `volatile` |

6. `volatile` garantit que l'interface voit le nouveau snapshot et tout ce qui a été écrit avant. Comme `Snapshot` ne change plus après sa création, on n'a pas besoin de verrou. Sans `volatile`, l'interface pourrait garder un vieux snapshot et la carte aurait l'air figée. Si `Snapshot` pouvait changer, l'interface pourrait afficher un mélange de deux ticks.

### 10.2. Une classe bien écrite et une classe difficile

**Bien écrite : `Movement`.** Elle fait une seule chose : avancer de nœud en nœud. Les méthodes sont courtes, il n'y a pas de nombre magique, et les erreurs sont claires. `Bus` et `Uber` l'utilisent au lieu d'en hériter.

**Difficile : `Customer`.** Elle fait environ 200 lignes, plus que la limite de 150 du projet. Elle gère deux cas différents : en bus, le client agit lui-même ; en Uber, c'est l'Uber qui appelle ses méthodes. En plus, seul `state` est atomique. Les autres champs sont sûrs seulement à cause de l'ordre des phases, et il faut lire `Simulation` pour le comprendre. On pourrait déjà sortir la partie paiement dans une autre classe.

## C. Développement

### Q1 — La plus longue attente

J'ai ajouté un `AtomicLong longestWaitTicks` dans `Metrics`. À chaque montée, j'appelle `accumulateAndGet(waitTicks, Math::max)`.

Avec un simple `long`, il peut y avoir un problème. Si le record est 100, qu'un thread A a attendu 300 et un thread B 200, les deux lisent 100 en même temps. A écrit 300, puis B écrit 200, et le vrai record est perdu. `accumulateAndGet` lit, calcule le maximum et essaie de l'écrire avec `compareAndSet`. Si un autre thread a écrit entre-temps, il recommence.

`LongAdder` ne marche pas ici parce qu'il fait des sommes, pas des maximums.

Complexité : O(1) en temps par montée (quelques essais de plus s'il y a un conflit) et O(1) en mémoire.

Test : `LongestWaitTest`. Le test de l'énoncé (8 threads, 999 999) passe presque toujours, même avec du code faux. J'ai donc ajouté un test où deux clients battent le record en même temps 100 000 fois.

### Q3 — Le taux d'occupation des bus

J'ai créé `BusOccupancy`. Sa méthode `of` parcourt une seule fois la liste des véhicules, saute les Uber, additionne les passagers et les places, et garde le bus qui a le plus de passagers.

Le calcul est fait dans `Snapshot.capture` parce que l'interface ne doit jamais lire les agents. On calcule une fois par tick, quand rien ne bouge.

Je divise le total des passagers par le total des places au lieu de faire la moyenne des taux. Avec un bus à 5/5 et un bus à 0/45, la moyenne des taux donne 50 %, mais en vrai seulement 5 places sur 50 sont utilisées, donc 10 %.

Complexité : O(V) en temps pour V véhicules, O(1) en mémoire.

Pièges évités : je convertis en `double` (sinon la division entière donne 0), et s'il n'y a aucun bus, le taux vaut 0.

À l'écran vers 16 h : 30 % en defaut, 3 % avec gros-bus, 18 % avec stress-test.

### Q6 — Premier arrivé, premier servi

`UberRequests` garde les demandes dans une `ArrayDeque`, triée par `waitingSince()`. La clé `fleet.uberDispatch` choisit la stratégie : `nearest` (par défaut) ou `fifo`. J'ai aussi ajouté le scénario `flotte-uber-fifo`.

La file est refaite à chaque tick, donc on n'a pas besoin de retirer les clients déjà pris. Les Uber cherchent en parallèle et `ArrayDeque` n'est pas thread-safe, alors ils lisent la file sans la modifier. C'est `tryClaim()` qui décide qui obtient le client. Si le premier est déjà pris, l'Uber essaie le suivant.

Complexité pour un Uber libre, avec D demandes et U Uber :
- `nearest` : O(D log D) en temps (tri) et O(D) en mémoire ;
- `fifo` : au plus U essais, donc O(U) en temps et O(1) en mémoire.

Résultats dans la fenêtre vers 16 h (`flotte-uber` contre `flotte-uber-fifo`) :

| | nearest | fifo |
|---|---|---|
| Client Uber le plus ancien | 554 min | 437 min |
| Clients en attente d'un Uber | 137 | 177 |
| Clients arrivés | 212 | 174 |
| Courses Uber | 86 | 48 |
| Recettes Uber | 1 720,80 $ | 1 009,80 $ |

![flotte-uber (nearest) vers 16 h](captures/flotte-uber.jpg)

![flotte-uber-fifo vers 16 h](captures/flotte-uber-fifo.jpg)

`fifo` est plus juste : le client le plus oublié attend environ 2 h de moins. Mais c'est moins efficace, parce que les Uber traversent la ville à vide pour aller chercher les plus anciens. On a 18 % de clients arrivés en moins et presque deux fois moins de courses. Sans fenêtre, sur 5 graines, on obtient la même chose (environ 1 h 35 de moins pour le plus ancien, 17 % d'arrivées en moins). Un compromis serait de prendre le plus proche, sauf si quelqu'un attend depuis trop longtemps.

### Q13 — Remplacer parallelStream

J'ai créé `WorkerPool`, qui contient un `newFixedThreadPool(N)` créé une seule fois au début. À chaque phase, `forEach` coupe la liste en N morceaux avec `subList` (les tailles diffèrent d'au plus 1), crée une tâche par morceau et appelle `invokeAll`. N vient de la clé `engine.workerThreads` (4 par défaut).

`invokeAll` attend que toutes les tâches soient finies. Ensuite, j'appelle `get()` sur chaque résultat. Ça garantit que le moteur voit tout ce que les threads ont écrit avant de passer à la phase suivante. Si un thread plante, `get()` fait remonter l'erreur au lieu de la cacher.

Complexité pour C clients : O(C) en tout, environ O(C/N) par thread. En mémoire, O(N), car `subList` ne copie rien.

Mesures sur `stress-test`, sans fenêtre, sur un ordinateur à 2 cœurs :

| Threads | Rythme à ×16 (cible 320) | Sans limite (ticks/s) |
|---|---|---|
| 1 | 320 | 5 754 |
| 2 | 320 | 5 303 |
| 4 | 320 | 5 008 |
| 8 | 320 | 4 636 |

À ×16, ça ne change rien, car un tick prend beaucoup moins de temps que le temps disponible. Sans limite, plus de threads est même un peu plus lent : chaque client demande très peu de travail, et réveiller les threads à chaque tick coûte plus cher que ce qu'on gagne. Le parallélisme serait utile avec beaucoup plus de clients ou plus de calcul par client.

## D. Test individuel — agent

**Comportement vérifié** — `BusTest.aBusReachingARoadPointIsNotAtAStop` : un bus arrêté sur un point de route n'est pas à un arrêt, et `BusStops` ne le propose à aucun client.
**Cas limite** — Le tick exact où le bus est immobile sur le nœud 1, entre deux tronçons. Si on enlève la vérification `map.isStop` dans `Bus.isAtStop`, le test échoue.
