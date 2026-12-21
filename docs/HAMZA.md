# CarNBus — partie de Hamza

Préparation assistée par Codex. Base du professeur b491cd0. La partie A a été refaite sur main (9f01a51). Les autres observations portent sur la branche hamza/graphes. Les questions d’exploration décrivent la version de départ.

## A. Expérimentation

### Fiche d'expérience

Pour mon scénario `bus-dix-places`, j’ai gardé les deux bus par ligne et j’ai changé seulement `fleet.busCapacity` à 10. Je voulais savoir si j’allais attendre aussi longtemps avec deux bus de dix places qu’avec quatre bus de cinq places.

Les simulations ont roulé de 6 h à 16 h à ×16, avec la graine 42 et sans activer l’heure de pointe. Les chiffres viennent du moteur de la branche `main` au tick 6 000, sans ouvrir la fenêtre Swing. Le rythme est mesuré sur la dernière seconde réelle. La cible est de 320 ticks/s. Les clients qui attendent encore leur Uber sont comptés même si une voiture leur est déjà attribuée.

| **Scénario** | **Heure simulée** | **En attente (bus / Uber)** | **Bus FULL** | **Attente moyenne** | **Trajet porte-à-porte** | **Prix moyen d'un trajet** | **Rythme du moteur en ×16** |
| ------------ | ----------------- | --------------------------- | ------------ | ------------------- | ------------------------ | -------------------------- | --------------------------- |
| defaut | 16:00 | 41 / 3 | 0 | 26,77 min | 93,56 min | 5,93 $ | 320,0 ticks/s |
| bus-dix-places | 16:00 | 41 / 4 | 0 | 25,32 min | 90,11 min | 5,88 $ | 320,4 ticks/s |
| gros-bus | 16:00 | 41 / 5 | 0 | 25,07 min | 89,98 min | 5,94 $ | 319,9 ticks/s |
| plus-de-bus | 16:00 | 24 / 3 | 0 | 13,45 min | 65,14 min | 5,80 $ | 320,0 ticks/s |
| sans-uber | 16:00 | 52 / 0 | 0 | 29,59 min | 107,05 min | 3,50 $ | 320,0 ticks/s |
| flotte-uber | 16:00 | 11 / 138 | 0 | 50,40 min | 115,70 min | 10,35 $ | 320,0 ticks/s |
| flotte-uber-fifo | 16:00 | 11 / 175 | 0 | 55,47 min | 129,20 min | 8,22 $ | 320,0 ticks/s |
| correspondances-cheres | 16:00 | 38 / 4 | 0 | 26,18 min | 89,83 min | 5,85 $ | 320,0 ticks/s |
| terminus-populaires | 16:00 | 42 / 4 | 0 | 29,22 min | 96,22 min | 5,97 $ | 319,8 ticks/s |
| ville-dense | 16:00 | 32 / 4 | 1 | 27,02 min | 92,50 min | 5,54 $ | 319,9 ticks/s |
| grande-ville | 16:00 | 75 / 5 | 0 | 25,99 min | 98,43 min | 4,59 $ | 320,0 ticks/s |
| stress-test | 16:00 | 233 / 713 | 0 | 12,45 min | 80,74 min | 5,33 $ | 320,0 ticks/s |

L’attente est calculée par montée. Le temps porte-à-porte et le prix moyen concernent les trajets terminés. Pour les essais complémentaires, le moteur a avancé jusqu’au même tick sans attendre entre les ticks. Les clients et les Uber sont traités en parallèle, donc deux essais peuvent donner des chiffres un peu différents.

### Questions de discussion

#### Où est-ce que les clients attendent dans `defaut` ?

À 10 h, 12 h, 14 h et 16 h, il y avait 25, 31, 25 puis 41 personnes qui attendaient le bus. Pour les Uber, c’était 2, 3, 5 puis 3. La file Uber est restée courte. Pour le bus, la file a baissé avant de remonter. Je ne peux donc pas dire qu’elle s’est stabilisée.

À 16 h, 26 personnes attendaient à un arrêt où plusieurs lignes se croisent et 15 à un arrêt desservi par une seule ligne. Les gens qui changent de ligne s’ajoutent à ceux qui commencent leur trajet à cet arrêt. Même si un bus passe, il faut encore que ce soit la bonne ligne dans la bonne direction.

#### Quelle capacité suffit avec `gros-bus` ?

Si je regarde seulement la colonne FULL à 16 h, cinq places semblent suffire. Pourtant, à midi, il y avait un bus plein. J’ai donc comparé la file à plusieurs heures et vérifié s’il y avait au moins un bus plein à chaque tick.

| Places par bus | File à 10 h | À 12 h | À 14 h | À 16 h | Ticks avec au moins un bus plein sur 6 000 |
|---|---:|---:|---:|---:|---:|
| 5 | 25 | 31 | 25 | 41 | 3 030 |
| 6 | 25 | 29 | 23 | 41 | 1 280 |
| 7 | 24 | 27 | 23 | 41 | 1 010 |
| 8 | 24 | 27 | 23 | 41 | 0 |
| 12 | 24 | 27 | 23 | 41 | 0 |
| 20 | 24 | 27 | 23 | 41 | 0 |
| 40 | 24 | 27 | 23 | 41 | 0 |

Pour moi, la file se stabilise si elle ne continue pas à grossir sur plusieurs relevés. Entre midi et 16 h, elle passe de 31 à 41 avec cinq places et de 27 à 41 avec huit places. Huit places, c’est la première capacité testée où aucun bus ne s’est rempli. Même à 40 places, la file remonte à 41. Je n’ai donc pas trouvé de capacité qui garantit une file stable. Les recettes des bus sont restées à 1 018,50 $ dans tous ces essais. Avec 40 places, seulement 2,7 % des places étaient occupées à 16 h. Je ne vois pas d’avantage à passer de 8 à 40 ici. Pour calculer la rentabilité, il faudrait aussi connaître le coût des bus.

#### Deux gros bus ou quatre petits ?

Avec `bus-dix-places` et `plus-de-bus`, j’ai 20 places par ligne dans les deux cas. Avec quatre petits bus, l’attente passe de 25,32 à 13,45 min. Ça fait 11,87 min de moins par montée, soit environ 47 %. Sur les 361 clients générés, 310 sont arrivés au lieu de 297. Si je viens de manquer mon bus, les places libres dans celui qui vient de partir ne m’aident pas. Ce qui change mon attente, c’est le temps avant le prochain.

#### Qui perd avec `sans-uber` ?

Le prix moyen passe de 5,93 $ à 3,50 $, mais le trajet prend 107,05 min au lieu de 93,56 min. Il y a aussi 52 personnes qui attendent le bus au lieu de 41. Les plus pénalisés seraient les gens loin des arrêts. Le scénario met aussi la proportion de clients hors réseau à zéro. Ces gens disparaissent donc de la comparaison. Le prix moyen ne dit rien sur leur accès au transport.

#### Combien d’Uber faut-il avec 60 % de clients hors réseau ?

Avec les cinq voitures de `flotte-uber`, la file passe de 22 à 138 entre 8 h et 16 h. Dans les essais complémentaires, j’ai regardé à partir de combien de voitures la file arrêtait de monter de midi à 14 h puis de 14 h à 16 h.

| Uber | File à 12 h | À 14 h | À 16 h |
|---|---:|---:|---:|
| 5 | 86 | 112 | 135 |
| 8 | 59 | 76 | 89 |
| 10 | 48 | 55 | 58 |
| 11 | 42 | 44 | 53 |
| 12 | 37 | 38 | 41 |
| 13 | 30 | 28 | 27 |
| 14 | 23 | 20 | 17 |
| 15 | 19 | 14 | 12 |

Entre 1 et 15 voitures, j’ai testé chaque nombre entier. Le tableau reprend les principaux essais. À 13 Uber, la file baisse aux deux relevés de l’après-midi pour la première fois. Elle avait quand même augmenté le matin. Je retiens donc 13 pour cet après-midi seulement.

Pour comparer les trois niveaux de demande, j’ai pris le même critère pour chacun. Je cherche le plus petit nombre de voitures pour lequel la file à 16 h ne dépasse pas celle de midi. J’accepte donc une hausse temporaire à 14 h. J’ai commencé à une voiture dans chaque cas et j’ai augmenté la flotte une voiture à la fois.

| Part hors réseau | Première flotte qui respecte ce critère | File à midi | À 14 h | À 16 h | Avec une voiture de moins, de midi à 16 h |
|---|---:|---:|---:|---:|---|
| 15 % | 5 | 3 | 4 | 3 | de 3 à 9 |
| 30 % | 10 | 6 | 8 | 3 | de 4 à 7 |
| 60 % | 13 | 30 | 28 | 27 | de 37 à 41 |

Quand la part hors réseau double de 15 % à 30 %, la flotte passe de 5 à 10. Quand elle double encore, elle passe de 10 à 13. Dans ces essais, le nombre de voitures ne suit donc pas une proportion fixe. L’heure choisie compte aussi. À 60 %, même avec 13 voitures, il y a 13 personnes en attente à 8 h et 27 à 16 h. Elle baisse seulement sur la fin de la journée.

 Avec 13 voitures, 23,7 % du temps où les Uber étaient occupés servait à aller chercher un client. Même le client le plus proche peut être loin et l’Uber doit suivre les rues pour le rejoindre.

#### Qui gagne avec `flotte-uber-fifo` ?

En servant le client le plus ancien, la plus longue attente avant une montée passe de 504,4 à 424,7 min. C’est un avantage pour quelqu’un que les Uber risquent de laisser de côté parce qu’il est loin. Par contre, un client qui vient d’arriver juste à côté d’une voiture doit attendre son tour. L’attente moyenne passe de 50,40 à 55,47 min et il reste 175 personnes dans la file Uber au lieu de 138. Le record ne tient pas compte des gens qui attendent toujours à 16 h.

#### Est-ce que les trajets s’allongent avec `correspondances-cheres` ?

La durée moyenne passe de 93,56 à 89,83 min et le nombre de correspondances de 373 à 319. Les 30 minutes servent à choisir le trajet. Le client ne reste pas automatiquement 30 minutes à l’arrêt. Dans un autre essai à 16 h, la file à l’arrêt 46 est passée de quatre à deux personnes, alors qu’à l’arrêt 6 elle est passée de trois à quatre. Le temps que le client pense perdre en changeant de ligne influence donc aussi les endroits où il attend.

#### Les bus reviennent-ils vides avec `terminus-populaires` ?

À 16 h, 30 des 42 personnes qui attendent le bus sont à des arrêts de correspondance. Pour savoir si les bus repartent vides, j’ai compté les départs aux deux bouts de chaque ligne dans un essai complémentaire. Sur 178 départs, 157 se sont faits à vide, contre 152 avec les réglages de base. L’écart est donc de cinq départs seulement. Aucun nouveau client n’apparaît au terminus. Un bus peut aussi reprendre des gens dès l’arrêt suivant. Il faudrait vérifier son occupation sur le reste du retour avant de couper des départs. Une société de transport pourrait faire repartir certains bus à mi-ligne pour desservir les arrêts les plus occupés.

#### Qu’est-ce qui change avec `ville-dense` ?

En rapprochant les intersections, la carte passe de 811 à 1 178 nœuds, soit 367 de plus. La création, la sauvegarde et la lecture d’une nouvelle carte ont pris 417,3 ms contre 414,0 ms. Un seul chronométrage par carte ne suffit pas pour conclure qu’elle charge vraiment plus lentement. À 16 h, le moteur tient 319,9 ticks/s et le trajet moyen passe de 93,56 à 92,50 min. Le moteur doit traiter un plus grand graphe, mais la durée d’un trajet dépend des tronçons parcourus et des attentes. Ajouter des nœuds ne rallonge pas tous les chemins.

#### Est-ce que `grande-ville` est bien desservie ?

Il y a huit lignes et les bus sont occupés à 7,8 % à 16 h. Pourtant, 75 personnes attendent le bus. Comme le scénario génère aussi plus de clients, j’ai comparé la proportion de clients déjà arrivés. Ça donne 619 sur 750 (82,5 %) contre 298 sur 361 (82,5 % une fois arrondi) avec `defaut`. Le trajet moyen prend quand même 4,87 min de plus. Pour savoir quels quartiers sont moins bien desservis, je comparerais le temps d’attente par arrêt et la distance entre chaque quartier et la ligne la plus proche.

#### Est-ce que le moteur suit avec `stress-test` ?

La cible est de 320 ticks/s. Le moteur est descendu à 311,8 à 14 h et il était revenu à 320,0 à 16 h. La file Uber, elle, est passée de 137 à 713 personnes entre 8 h et 16 h. Le moteur peut donc suivre même si les voitures n’arrivent pas à servir tout le monde.

À 16 h, aucune voiture n’était en route à vide vers un client. Il restait donc 713 demandes non attribuées. Pour choisir le client le plus proche, chaque Uber libre qui consulte une file de cette taille doit trier 713 demandes par distance. C’est une opération qui devient plus coûteuse avec la longueur de la file. Sur les 90 échantillons d’exécution relevés avec Java Flight Recorder, la méthode du projet qui ressort le plus souvent en premier dans la pile est `Customer.currentRide()` (16 fois). Je ne peux donc pas affirmer que le tri est à lui seul la principale cause du ralentissement.

La file conserve davantage de clients en mémoire. Par contre, le journal de Java indique environ 6 Mio de mémoire utilisée après les nettoyages vers la cinquième et la dix-huitième seconde. À cette précision, je ne vois pas de hausse nette de la mémoire totale après nettoyage.

### Limites du modèle

| Simplification | Effet sur mes conclusions | Amélioration possible |
|---|---|---|
| Tous les véhicules avancent à la même vitesse. | Les quatre petits bus peuvent garder des passages réguliers même si la route est très occupée. Le gain de 11,87 min pourrait changer dans le trafic. | Faire varier le temps sur chaque tronçon selon le nombre de véhicules. |
| Les clients ne marchent pas. | Le scénario sans Uber enlève aussi les clients hors réseau. Je ne sais pas combien auraient pu rejoindre un arrêt à pied. | Permettre la marche jusqu’à un arrêt proche et compter ces minutes dans le trajet. |
| Le trajet est décidé une seule fois. | Un client qui voit passer un bus plein continue d’attendre, même si une autre ligne lui permettrait d’arriver plus vite. | Recalculer le trajet après un refus d’embarquement. |
| Le point de départ et la destination imposent le mode de transport. | À 3,50 $ le trajet de bus, je ne peux pas savoir combien de clients choisiraient de payer plus pour arriver plus vite. | Donner à chaque client un budget et une durée maximale acceptable. |
| Les bus font des allers-retours sans ajuster leur horaire. | Si deux bus finissent par se suivre, quatre bus sur la ligne ne garantissent plus quatre passages bien espacés. | Retarder un départ au terminus quand le bus précédent est trop proche. |
| Chaque Uber choisit son client séparément. | Le seuil de 13 voitures dépend de la façon dont les demandes sont attribuées. | Comparer avec une répartition qui tient compte de toutes les voitures libres en même temps. |
| La demande ne suit pas les déplacements du matin et du soir. | Une flotte qui suffit l’après-midi dans mon essai pourrait être débordée à la sortie des bureaux. | Faire varier le nombre de départs par quartier et par heure. |
| Les tarifs restent fixes. | Les recettes identiques des bus de 5 et de 40 places ne disent pas ce qui changerait avec des abonnements. | Ajouter des abonnements et compter les revenus sur plusieurs journées. |

## B. Exploration

### 1. model

1. Dans `CityMap`, les voisins sont stockés dans un tableau à deux dimensions `int[][]`. Chaque nœud peut avoir un nombre différent de voisins. La méthode `buildAdjacency` commence par compter le nombre de voisins de chaque nœud pour créer les tableaux avec la bonne taille. Ensuite, si A est connecté à B, on ajoute B dans les voisins de A et inversement. On utilise `fill` pour savoir à quel indice ajouter le prochain voisin. Un tableau de `int` prend moins de mémoire qu’une liste de listes de `Integer`.

2. `List.copyOf` permet d’empêcher la modification des listes de l’extérieur. Comme il n’y a pas de setters et que le modèle utilise des records, le moteur et l’interface graphique peuvent lire la même carte. Par contre, il faut faire attention à `neighbors(id)` puisqu’elle retourne directement le tableau original, donc il ne faut pas le modifier.

3. `isStop` permet de savoir si une intersection est desservie par une ligne de bus. `isTransferStop` vérifie si au moins deux lignes passent par cette intersection. Finalement, `terminals()` retourne les extrémités des lignes de bus. Une intersection peut être un terminus et une correspondance en même temps.

4. J’ai utilisé le débogueur Java `jdb` et j’ai mis un point d’arrêt à la ligne 47 de `CityMap`, à la fin du constructeur. Avec `TestMaps.defaultCity()` et la graine 42, j’ai obtenu 811 pour `nodeCount()` et 5 pour `neighbors(0).length`. Donc, le nœud 0 possède 5 voisins, ce qui veut dire que son degré est de 5.

### 3. graph

1. Dans `ShortestPath.find`, on utilise une `PriorityQueue` qui contient des objets `Entry`. Chaque objet contient un nœud et le coût pour s’y rendre. Avec `poll()`, on récupère toujours celui qui a le plus petit coût. On utilise aussi `cost` pour garder le meilleur coût trouvé jusqu’à maintenant et `previous` pour pouvoir reconstruire le chemin à la fin avec `walkBack`.

2. Par exemple, si on trouve un premier chemin vers le nœud X qui coûte 9 et qu’on trouve ensuite un autre chemin qui coûte 6, les deux vont rester dans la file. Quand on va récupérer celui qui coûte 9, la condition `head.cost() > cost.get(head.node())` va permettre de l’ignorer puisqu’on a déjà trouvé un meilleur chemin. Ça évite de devoir parcourir la file pour supprimer l’ancienne entrée, ce qui prendrait O(n).

3. L’algorithme de Dijkstra est utilisé à trois endroits, mais ce qui représente un nœud et la façon de calculer le coût changent.

   - Dans `BusLinePlanner`, un nœud représente une intersection. Le coût est calculé avec la longueur du tronçon multipliée par `1 + 3 × utilisations`. Ça permet d’éviter de toujours utiliser les mêmes routes.
   - Dans `TripPlanner`, un `Boarding` représente un arrêt et une ligne de bus. Pour rester sur la même ligne, `BusNetwork` compte les tronçons et ajoute une minute d’arrêt. Pour changer de ligne, on utilise `transferMinutes`.
   - Dans `Roads`, chaque déplacement vers un voisin coûte une minute. Après avoir fait la Q14, cette utilisation de Dijkstra sert à comparer les résultats avec le BFS.

4. Pour la complexité, V représente le nombre de nœuds et E le nombre d’arêtes. Comme on peut avoir plusieurs entrées pour un même nœud dans la file de priorité, on peut avoir jusqu’à O(V + E) entrées. Les opérations d’ajout et de retrait du minimum prennent un temps logarithmique. En supposant que les opérations sur les tables de hachage prennent en moyenne un temps constant, on obtient une complexité en temps de O((V + E) log(V + E)), ce qui revient à O((V + E) log V) pour un graphe simple. Pour la mémoire, on a O(V + E) à cause de la file et des tables de hachage.

### 9. map

1. La méthode `RoadLayout.sampleIntersections` essaie 30 000 positions aléatoires en respectant les marges de la carte. À chaque fois qu’une position est générée, on vérifie si elle est assez loin des intersections déjà placées. Si la distance est inférieure à `intersectionSpacing`, on ne garde pas cette position. C’est comme ça qu’on évite d’avoir deux intersections trop proches.

2. `gabrielGraph` permet de déterminer quelles intersections vont être reliées ensemble. Si on prend deux intersections et qu’on dessine un cercle dont le diamètre est le segment qui les relie, il ne doit pas y avoir d’autre intersection à l’intérieur pour qu’on puisse les connecter. Ensuite, `graphIsConnected` vérifie si tous les nœuds sont accessibles à partir du nœud 0. Finalement, `roadsNeverCrossOutsideIntersections` vérifie que deux routes ne se croisent pas ailleurs qu’à une intersection.

3. Dans `MapStore.loadOrGenerate`, on vérifie le `fingerprint` enregistré dans la table `meta`. Celui-ci dépend de la version du schéma, de la graine et des paramètres de `Settings.City`. Si la table n’existe pas ou que le `fingerprint` est différent, on génère une nouvelle carte et on la sauvegarde. Par exemple, si je change seulement la capacité des bus, la carte va rester la même puisque ce paramètre ne fait pas partie de `Settings.City`.

4. `MapStore.load` charge les données de SQLite dans un objet `CityMap` en mémoire et ferme ensuite la connexion. Ça permet aux agents d’accéder directement aux données de la carte sans devoir faire une requête SQL à chaque tick de la simulation. Pour ma Q9, `CityReport` fait ses requêtes SQL avant le démarrage du moteur.

### 10.1. Dépendances entre les neuf paquetages

Dans le diagramme, une flèche de A vers B veut dire que le paquetage A utilise des classes du paquetage B. Je n’ai pas inclus `Main` puisqu’il représente le point d’entrée du programme et qu’il ne fait pas partie des neuf paquetages.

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
    trip --> GR["graph"]
    trip --> model
    trip --> settings
    map --> GR
    map --> model
    map --> settings
```

Ce que j’ai remarqué, c’est qu’aucun des huit autres paquetages ne dépend de `ui`. Le moteur s’occupe de faire fonctionner la simulation et de produire des `Snapshot`. Ensuite, c’est l’interface graphique qui récupère ces informations pour les afficher.

L’avantage de cette séparation, c’est qu’on peut tester le fonctionnement de la simulation sans avoir besoin d’ouvrir une fenêtre. Par exemple, on peut appeler directement `Simulation.tick()` dans un test unitaire.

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
