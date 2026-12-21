package com.transit.ui;

import com.transit.engine.BusOccupancy;
import com.transit.engine.Snapshot;
import com.transit.trip.ServiceArea;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/**
 * La boîte « Vos fonctionnalités » du tableau de bord : c'est ici que les questions de
 * développement affichent leurs résultats (voir {@code docs/QUESTIONS.md}).
 *
 * <p>Pour afficher quelque chose : ajoutez une ligne à la liste dans {@link #refresh(Snapshot)}.
 * Si une donnée n'est pas encore dans le {@link Snapshot}, ajoutez-la d'abord dans
 * {@code Snapshot.capture} (thread du moteur), puis lisez-la ici (thread de l'interface).
 */
class StudentPanel extends JPanel {

    private static final Font FONT = new Font("SansSerif", Font.PLAIN, 12);
    /** Largeur du texte, en pixels, pour qu'il passe à la ligne dans la boîte. */
    private static final int TEXT_WIDTH = 210;
    private static final String EMPTY = "Vos fonctionnalités s'afficheront ici. "
            + "Voir docs/QUESTIONS.md et les TODO Q1 à Q15 dans le code.";

    private final List<JLabel> labels = new ArrayList<>();

    private final String zone;

    StudentPanel(ServiceArea area) {
        if (area.stop() == -1) {
            zone = "Aucun arrêt desservi";
        } else {
            zone = "Zone de " + area.minutes() + " min autour de l’arrêt " + area.stop()
                    + " — " + area.intersectionCount() + " intersections";
        }
        setBackground(Palette.BACKGROUND);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Palette.WAITING_BUS),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    void refresh(Snapshot snapshot) {
        List<String> lines = new ArrayList<>();
        // FAIT Q1 : plus longue attente avant de monter
        lines.add(String.format("Plus longue attente : %.0f min", snapshot.stats().longestWaitMinutes()));
        // FAIT Q2 : clients en attente, ligne par ligne
        lines.addAll(waitingByLine(snapshot));
        // FAIT Q3 : taux d'occupation moyen des bus et bus le plus chargé
        lines.add(describe(snapshot.stats().busOccupancy()));
        // TODO Q8 : nombre de clients qui ont abandonné
        // FAIT Q9 : statistiques SQL dans la console
        // FAIT Q10 : nombre d'intersections dans la zone de K minutes autour de l'arrêt le plus desservi
        lines.add(zone);
        // FAIT Q11 : les 10 derniers événements, le plus récent en haut
        snapshot.latestEvents().forEach(event -> lines.add(event.tick() + " · " + event.text()));
        show(lines.isEmpty() ? List.of(EMPTY) : lines);
    }

    /**
     * FAIT Q2 : une ligne de texte par ligne de bus qui a des clients en attente, triée par numéro.
     * Les lignes sans client en attente ne sont pas affichées.
     */
    private static List<String> waitingByLine(Snapshot snapshot) {
        if (snapshot.waitingByLine().isEmpty()) {
            return List.of("Aucun client n'attend un bus");
        }
        List<String> result = new ArrayList<>();
        new TreeMap<>(snapshot.waitingByLine()).forEach((line, count) ->
                result.add("Ligne " + line + " : " + count + (count == 1 ? " client" : " clients")));
        return result;
    }

    private static String describe(BusOccupancy occupancy) {
        String average = String.format("Occupation moyenne : %.0f %%", occupancy.averageRate() * 100);
        return occupancy.busiest()
                .map(bus -> average + " — plus chargé : " + bus.id() + " (" + bus.passengers() + "/" + bus.capacity() + ")")
                .orElse(average);
    }

    /** Du HTML de largeur fixe : Swing passe alors à la ligne au lieu de couper le texte. */
    private static String wrapped(String text) {
        return "<html><div style='width:" + TEXT_WIDTH + "px'>" + text + "</div></html>";
    }

    /** Remplace le contenu de la boîte par ces lignes (réutilise les étiquettes existantes). */
    private void show(List<String> lines) {
        while (labels.size() < lines.size()) {
            JLabel label = new JLabel();
            label.setFont(FONT);
            label.setForeground(Palette.TEXT);
            labels.add(label);
            add(label);
        }
        for (int i = 0; i < labels.size(); i++) {
            labels.get(i).setText(i < lines.size() ? wrapped(lines.get(i)) : "");
            labels.get(i).setVisible(i < lines.size());
        }
    }
}
