# CarNBus — partie de Hamza

Préparation assistée par Codex. Base du professeur b491cd0. Les observations portent sur la branche hamza/graphes. Les questions d’exploration décrivent la version de départ.

## A. Expérimentation

Le scénario bus-dix-places conserve les réglages par défaut et change uniquement la capacité. Il permet de comparer 2 × 10 et 4 × 5 places par ligne. Les deux offrent 20 places simultanées par ligne.

Relevés sans fenêtre sous Java 21 après correction de la graine, sans activer le bouton d’heure de pointe. Le moteur tourne à ×16 de 6 h à 16 h. Au tick 6 000, les valeurs viennent de Snapshot.stats() et Snapshot.waiting(), qui alimentent le tableau de bord. Les clients ASSIGNED attendent encore leur Uber. Le rythme est calculé sur les 320 derniers ticks avec publishedAtNanos. La cible est de 320 ticks/s. Le rendu Swing peut modifier le rythme sur un autre poste.

| Scénario à 16 h | File bus | File Uber | Bus FULL | Attente par montée (min) | Porte-à-porte (min) | Prix moyen ($) | Ticks/s |
|---|---:|---:|---:|---:|---:|---:|---:|
| defaut | 41 | 5 | 0 | 27,04 | 94,25 | 5,91 | 320,0 |
| bus-dix-places | 41 | 4 | 0 | 25,10 | 89,94 | 5,90 | 320,0 |
| plus-de-bus | 24 | 5 | 0 | 13,62 | 65,50 | 5,80 | 319,9 |
| sans-uber | 57 | 0 | 0 | 29,20 | 102,32 | 3,50 | 320,0 |
| flotte-uber | 11 | 139 | 0 | 48,59 | 114,90 | 10,19 | 320,0 |

### Pourquoi les files se forment-elles ?

Avec defaut, la file bus passe de 25 à 25 puis à 41 à 10 h, 14 h et 16 h. La file Uber passe de 3 à 6 puis à 5. Ces trois relevés ne prouvent pas une stabilité durable. À 16 h, 26 des 41 personnes attendent à une correspondance contre 15 aux autres arrêts. Les voyageurs qui changent de ligne s’ajoutent aux départs locaux et doivent attendre le bon bus. Zéro bus plein à 16 h ne décrit pas toute la journée.

### Capacité ou fréquence ?

Avec les mêmes 361 clients générés dans les trois premiers essais, augmenter la capacité de 5 à 10 réduit l’attente moyenne de 1,94 min. À capacité totale égale, augmenter la fréquence réduit l’attente de 25,10 à 13,62 min, environ 46 %. Une place libre dans un bus éloigné ne réduit pas le délai avant le prochain passage. Les arrivées passent de 297 à 309. Le coût des véhicules et des chauffeurs manque pour juger la rentabilité.

### Que perd-on sans Uber ?

Le prix moyen tombe à 3,50 $, mais la durée moyenne atteint 102,32 min. Le scénario supprime aussi les demandes hors réseau. Les personnes éloignées des lignes disparaissent donc de la comparaison. Une baisse du prix des trajets terminés ne prouve pas que tout le monde gagne.

### Combien d’Uber faut-il ?

À 60 % hors réseau, cinq Uber laissent 52, 112 puis 139 personnes à 10 h, 14 h et 16 h. L’essai complémentaire ci-dessous avance directement avec Simulation.tick(), sans temporisation. Les relevés incluent les passagers déjà attribués qui attendent leur voiture.

| Uber | 8 h | 10 h | 12 h | 14 h | 16 h |
|---:|---:|---:|---:|---:|---:|
| 5 | 22 | 52 | 85 | 113 | 139 |
| 8 | 18 | 38 | 61 | 74 | 90 |
| 10 | 13 | 24 | 47 | 55 | 63 |
| 12 | 11 | 21 | 34 | 32 | 35 |
| 14 | 12 | 16 | 26 | 22 | 20 |
| 16 | 12 | 12 | 16 | 10 | 10 |
| 18 | 8 | 11 | 14 | 8 | 12 |
| 20 | 9 | 8 | 9 | 8 | 14 |
| 22 | 10 | 8 | 9 | 11 | 13 |
| 24 | 8 | 8 | 9 | 7 | 11 |

Vers 14 à 16 véhicules, la hausse continue disparaît sur cet essai. Il faudrait répéter avec d’autres graines et débits pour estimer le seuil et tester sa proportionnalité. Uber.claimNearestRequest compare les distances à vol d’oiseau, puis driveTo suit les routes. Un client apparemment proche peut nécessiter un long détour à vide.

### Limites

| Hypothèse | Conséquence pour nos résultats | Amélioration |
|---|---|---|
| Un tronçon prend toujours une minute | Doubler la fréquence ne crée jamais plus de congestion. Le gain peut être surestimé. | Faire dépendre la durée du nombre de véhicules sur le tronçon. |
| Aucune marche | La demande Uber peut être surestimée près des arrêts. | Autoriser quelques minutes à pied jusqu’au réseau. |
| Itinéraire fixé dès le départ | Une longue file persiste même si une autre ligne devient préférable. | Recalculer après le passage d’un bus plein. |
| Les durées porte-à-porte portent sur les arrivées | Avec 139 personnes encore en attente, les plus longs délais peuvent manquer à la moyenne. | Afficher aussi l’ancienneté des demandes encore ouvertes. |

## B. Exploration

### 1. model

1. CityMap.neighbors est un int[][] de tailles variables. Pour une arête a–b, buildAdjacency incrémente les deux degrés, alloue les tableaux aux bonnes tailles, puis insère b chez a et a chez b avec les indices fill. neighbors(id) donne directement le tableau. Une liste de listes d’Integer ajoute des références et des objets ou conversions inutiles pour des entiers.
2. List.copyOf protège la structure des listes contre une modification extérieure. Sans setters et avec les records du modèle, le moteur et MapRenderer sur le thread Swing peuvent lire la même carte. Il reste une précaution importante. neighbors(id) expose un tableau partagé qui doit rester en lecture seule.
3. isStop indique qu’une ligne dessert l’intersection. isTransferStop exige au moins deux lignes. terminals() renvoie les extrémités des lignes. Un terminus peut aussi être une correspondance.
4. Avec le débogueur Java jdb, point d’arrêt à la ligne 47 de CityMap, fin du constructeur, sur TestMaps.defaultCity() avec la graine 42. nodeCount() donne 811 et neighbors(0).length donne 5. Le degré du nœud 0 est donc 5.

### 3. graph

1. ShortestPath.find place des Entry dans une PriorityQueue. Chaque entrée associe un nœud et un coût cumulé. poll() retire le coût minimal. cost contient le meilleur coût connu et previous permet à walkBack de reconstruire la route.
2. Si un trajet vers X coûte d’abord 9, puis 6, la file peut conserver les deux entrées. Celle à 9 est périmée et ignorée par le test head.cost() > cost.get(head.node()). Rechercher et retirer une entrée arbitraire coûterait un parcours linéaire de la file.
3. Dans BusLinePlanner, un nœud est une intersection et le coût est la longueur multipliée par 1 + 3 × utilisations. Dans TripPlanner, un Boarding représente un couple arrêt et ligne. BusNetwork facture les tronçons plus la minute d’arrêt ou transferMinutes pour changer de ligne. Dans Roads, un nœud routier rejoint son voisin en une minute. Après Q14, cette troisième utilisation de Dijkstra sert à la comparaison.
4. Pour V nœuds et E pas, la version à entrées périmées peut ajouter O(V + E) entrées, chacune avec un coût logarithmique. Temps O((V + E) log(V + E)) avec des tables de hachage en coût moyen, soit O((V + E) log V) pour un graphe simple. Mémoire O(V + E) avec la file.

### 9. map

1. RoadLayout.sampleIntersections propose 30 000 positions dans la zone délimitée par les marges. Une position est retenue seulement si toutes les autres sont à au moins intersectionSpacing. Deux points acceptés ne peuvent donc pas être trop proches.
2. gabrielGraph relie deux intersections si le disque ouvert ayant leur segment pour diamètre ne contient aucune autre intersection. graphIsConnected compte les nœuds atteignables depuis 0. roadsNeverCrossOutsideIntersections examine les paires de tronçons sans sommet commun et refuse une intersection intérieure.
3. MapStore.loadOrGenerate compare la valeur de meta pour fingerprint à la version du schéma, la graine et Settings.City. Une table absente ou une empreinte différente provoque une génération puis une sauvegarde. Changer uniquement la capacité ne change pas la carte.
4. MapStore.load reconstruit CityMap en mémoire et ferme la connexion. Les agents consultent les voisins en RAM sans attendre SQLite à chaque tick. CityReport lit la base avant le démarrage du moteur.

### 10.1. Dépendances entre les neuf paquetages

Une flèche de A vers B indique que A utilise des classes de B. Le point d’entrée Main reste en dehors de ces neuf paquetages.

```mermaid
flowchart TD
    ui --> engine
    ui --> agent
    ui --> model
    ui --> settings
    ui --> trip
    engine --> agent
    engine --> metrics
    engine --> model
    engine --> settings
    engine --> trip
    agent --> metrics
    agent --> model
    agent --> trip
    metrics --> model
    trip --> graph
    trip --> model
    trip --> settings
    map --> graph
    map --> model
    map --> settings
```

Le moteur produit des Snapshot sans connaître Swing. L’interface décide quand les lire et comment les dessiner. Cette séparation permet par exemple d’appeler Simulation.tick() dans un test sans ouvrir de fenêtre. Aucune des huit autres composantes ne dépend de ui.

## C. Développement — Hamza

### Q5 — Portrait du graphe

- CityMap.graphStats parcourt les nœuds une seule fois et ignore les points de route.
- neighbors(id).length donne le degré immédiatement. Les compteurs gardent la somme, le maximum et les degrés 1.
- Temps O(V), mémoire supplémentaire O(1). Sur street, les degrés 1, 3, 1 et 1 donnent 1,5 de moyenne et trois culs-de-sac.
- Pour 811 nœuds et 900 tronçons non orientés, les listes stockent 1 800 entiers, soit 7 200 octets hors références et en-têtes.
- Une matrice int de 811² cases prend 2 630 884 octets hors en-têtes. Elle accélère le test d’une liaison mais oblige à lire 811 cases pour énumérer les voisins.
- La ville par défaut donne une moyenne de 4,65, un maximum de 7 au nœud 14 et zéro cul-de-sac.

### Q9 — Lignes de bus en SQL

- CityReport relie bus_line_nodes.node à nodes.id pour retrouver le type du nœud.
- WHERE garde les intersections, GROUP BY rassemble les passages de chaque ligne et COUNT compte ses arrêts.
- La deuxième requête inclut les points de route. Le tri décroissant et LIMIT 1 gardent la plus longue ligne, puis le plus petit numéro en cas d’égalité.
- Pour P passages et L lignes, Java reçoit seulement L comptes et au plus une ligne gagnante. Il utilise O(L) en temps et en mémoire.
- Avec les index du projet, SQLite peut parcourir les P passages par ligne, chercher chaque nœud parmi V en O(log V) et trier les L totaux en O(L log L). Le coût estimé est O(P log V + L log L).
- En Java, on pourrait compter avec une boucle par ligne. Ici, le SQL fait déjà le regroupement et le tri avant de renvoyer les résultats.
- La ligne 91 compte 11 arrêts et 52 nœuds. Les sept lignes sont présentes dans la console.

### Q10 — Zone accessible

- ServiceArea choisit le premier arrêt maximisant linesAt(id).size(). Le départ reçoit la distance 0.
- ArrayDeque retire en tête et ajoute en queue. Tous les nœuds situés à d sont donc traités avant ceux à d + 1.
- Le tableau des distances sert aussi à savoir si un nœud a été visité. Une valeur de −1 indique un nœud encore inconnu. On inscrit la distance avant de le mettre en file.
- En profondeur, la première visite pourrait suivre un détour. Le BFS donne la distance minimale en tronçons.
- Temps O(V + E), mémoire O(V). Les points de route comptent dans le trajet mais seules les intersections figurent dans le résultat.
- Le calcul se fait une fois au lancement. StudentPanel affiche le nombre obtenu. Sur la carte par défaut, 16 intersections sont à dix minutes ou moins de l’arrêt 1, départ compris.

### Q14 — Trajets Uber

- Roads.fastestRoute appelle bfsRoute. Pour chaque nœud découvert, previous garde le nœud qui y mène. buildRoute part de l’arrivée et remonte jusqu’au départ, puis inverse la liste.
- Minimiser les tronçons minimise les minutes puisque chaque tronçon prend une minute.
- Si A–C coûte 9 et A–B puis B–C coûtent 1 chacun, BFS choisirait le tronçon direct à 9 alors que Dijkstra trouverait le coût 2.
- Le BFS prend O(V + E) en temps et O(V) de mémoire. Dijkstra avec la file du projet prend O((V + E) log V) sur un graphe simple et jusqu’à O(V + E) de mémoire.
- RouteBenchmark, Java 21, graine 42, 200 échauffements par méthode puis les mêmes 1 000 couples sur la ville par défaut. BFS 17,29 ms et Dijkstra 192,04 ms, longueurs identiques. Une seule mesure, sensible à la machine et à l’ordre de passage.
- Sur street, la route de 4 à 0 suit 4 → 2 → 1 → 0. Pour un départ égal à l’arrivée, la liste contient seulement ce nœud.

## D. Test individuel retenu — map

**Comportement vérifié** — CityReportTest.roadPointCountsForLengthButNotForStops sauvegarde TestMaps.cross() dans une base temporaire et vérifie 4 arrêts pour la ligne 7 et 3 pour la ligne 5.
**Cas limite** — Les deux lignes ont quatre nœuds. Le point de route compte dans la longueur seulement, et le tri départage les deux lignes par leur numéro.

Le test de non-régression distinct est décrit dans [le rapport de bug](bugs/demande-aleatoire.md).
