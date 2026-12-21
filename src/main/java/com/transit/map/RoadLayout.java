package com.transit.map;

import com.transit.model.Edge;
import com.transit.settings.Settings;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Les intersections et les routes qui les relient, avant le découpage en tronçons.
 *
 * @param intersections positions des intersections ; l'indice d'une intersection est son identifiant
 * @param roads         routes non orientées entre indices d'intersections
 */
record RoadLayout(List<Point> intersections, List<Edge> roads) {

    /** Aucune intersection plus près que ça du bord de la carte. */
    static final double MARGIN = 150;
    /** Points tirés au hasard par l'échantillonneur ; assez pour remplir même la ville la plus dense permise. */
    static final int SAMPLING_ATTEMPTS = 30_000;
    /**
     * Décalage maximal au hasard d'une intersection du damier, en pixels, dans chaque direction. Bien plus petit
     * que l'espacement (au moins 80 px) : deux voisines restent à au moins {@code espacement - 2 × 10} px.
     */
    static final double GRID_JITTER = 10;

    record Point(double x, double y) {
        double distanceTo(Point o) {
            return Math.hypot(x - o.x, y - o.y);
        }
    }

    // FAIT Q15 (★★★) : second mode de génération, une ville en damier (tableau 2D)
    static RoadLayout generate(Settings.City city, Random rng) {
        return switch (city.roadLayout()) {
            case ORGANIQUE -> organic(city, rng);
            case DAMIER -> grid(city, rng);
        };
    }

    private static RoadLayout organic(Settings.City city, Random rng) {
        List<Point> intersections = sampleIntersections(city, rng);
        return new RoadLayout(intersections, gabrielGraph(intersections));
    }

    /**
     * Une ville en damier : les intersections sur une grille de {@code rangées × colonnes}, espacées de
     * {@code intersectionSpacing} et légèrement décalées au hasard. Chacune est reliée à sa voisine de droite
     * et à sa voisine du dessous.
     *
     * <p>{@code index[r][c]} est l'identifiant de l'intersection de la rangée {@code r}, colonne {@code c}.
     * Comme elles sont ajoutées rangée par rangée, {@code index[r][c] = r × colonnes + c}.
     */
    static RoadLayout grid(Settings.City city, Random rng) {
        double spacing = city.intersectionSpacing();
        int columns = (int) ((city.width() - 2 * MARGIN) / spacing) + 1;
        int rows = (int) ((city.height() - 2 * MARGIN) / spacing) + 1;

        int[][] index = new int[rows][columns];
        List<Point> intersections = new ArrayList<>(rows * columns);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                index[r][c] = intersections.size();
                intersections.add(new Point(MARGIN + c * spacing + jitter(rng), MARGIN + r * spacing + jitter(rng)));
            }
        }

        List<Edge> roads = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (c + 1 < columns) {
                    roads.add(new Edge(index[r][c], index[r][c + 1]));
                }
                if (r + 1 < rows) {
                    roads.add(new Edge(index[r][c], index[r + 1][c]));
                }
            }
        }
        return new RoadLayout(intersections, roads);
    }

    /** Un décalage au hasard entre {@code -GRID_JITTER} et {@code +GRID_JITTER}. */
    private static double jitter(Random rng) {
        return (rng.nextDouble() * 2 - 1) * GRID_JITTER;
    }

    /**
     * Échantillonnage de Poisson par « lancer de fléchettes » : on garde un point au hasard seulement s'il est loin de tous les autres.
     */
    static List<Point> sampleIntersections(Settings.City city, Random rng) {
        List<Point> points = new ArrayList<>();
        double minX = MARGIN, maxX = city.width() - MARGIN;
        double minY = MARGIN, maxY = city.height() - MARGIN;
        for (int attempt = 0; attempt < SAMPLING_ATTEMPTS; attempt++) {
            Point candidate = new Point(minX + rng.nextDouble() * (maxX - minX), minY + rng.nextDouble() * (maxY - minY));
            if (points.stream().allMatch(p -> p.distanceTo(candidate) >= city.intersectionSpacing())) {
                points.add(candidate);
            }
        }
        return points;
    }

    /**
     * La route (i, j) existe si et seulement si aucun autre point n'est dans le cercle de diamètre [i, j].
     * Le résultat est planaire et contient l'arbre couvrant minimal, donc il est connexe.
     */
    static List<Edge> gabrielGraph(List<Point> points) {
        List<Edge> roads = new ArrayList<>();
        for (int i = 0; i < points.size(); i++) {
            for (int j = i + 1; j < points.size(); j++) {
                if (circleIsEmpty(points, i, j)) {
                    roads.add(new Edge(i, j));
                }
            }
        }
        return roads;
    }

    /** Test de Gabriel : aucun autre point dans le cercle de diamètre [i, j]. */
    private static boolean circleIsEmpty(List<Point> points, int i, int j) {
        Point p = points.get(i), q = points.get(j);
        Point center = new Point((p.x() + q.x()) / 2, (p.y() + q.y()) / 2);
        double radius = p.distanceTo(q) / 2;
        for (int k = 0; k < points.size(); k++) {
            if (k != i && k != j && points.get(k).distanceTo(center) < radius) {
                return false;
            }
        }
        return true;
    }
}
