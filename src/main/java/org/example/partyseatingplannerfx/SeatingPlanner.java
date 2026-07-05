package org.example.partyseatingplannerfx;

import java.util.*;

public class SeatingPlanner {
    // Anfang der doppelt verketteten Gästeliste.
    private Guest head;

    // Anzahl wird extra gespeichert, damit sie schnell angezeigt werden kann.
    private int anzahlGaeste;

    // Hier liegen alle Beziehungen zwischen den Gästen.
    private List<Relationship> relationships;

    public SeatingPlanner() {
        this.head = null;
        this.anzahlGaeste = 0;
        this.relationships = new ArrayList<>();
    }

    // ========== GASTE VERWALTEN ==========

    public void addGuest(String name) {
        Guest newGuest = new Guest(name);

        // Wenn die Liste leer ist, wird der neue Gast der erste Gast.
        if (head == null) {
            head = newGuest;
        } else {
            // Sonst gehen wir bis zum Ende der Liste.
            Guest current = head;
            while (current.getNext() != null) {
                current = current.getNext();
            }

            // Der neue Gast wird hinten angehängt.
            current.setNext(newGuest);
            newGuest.setPrev(current);
        }

        anzahlGaeste++;
    }

    public boolean removeGuest(String name) {
        if (head == null) return false;

        // Zuerst suchen wir den Gast in der Liste.
        Guest current = head;
        while (current != null && !current.getName().equalsIgnoreCase(name)) {
            current = current.getNext();
        }

        if (current == null) return false;

        // Der vorherige Gast zeigt nun auf den nächsten Gast.
        if (current.getPrev() != null) {
            current.getPrev().setNext(current.getNext());
        } else {
            head = current.getNext();
        }

        // Der nächste Gast zeigt nun auf den vorherigen Gast.
        if (current.getNext() != null) {
            current.getNext().setPrev(current.getPrev());
        }

        // Beziehungen mit dem gelöschten Gast werden auch entfernt.
        Guest removedGuest = current;
        relationships.removeIf(rel -> rel.getSource() == removedGuest || rel.getTarget() == removedGuest);
        anzahlGaeste--;
        return true;
    }

    public List<Guest> getAllGuests() {
        List<Guest> list = new ArrayList<>();

        // Aus der verketteten Liste wird eine normale ArrayList gemacht.
        Guest current = head;
        while (current != null) {
            list.add(current);
            current = current.getNext();
        }
        return list;
    }

    public Guest findGuest(String name) {
        Guest current = head;

        // Lineare Suche durch die verkettete Liste.
        while (current != null) {
            if (current.getName().equalsIgnoreCase(name)) {
                return current;
            }
            current = current.getNext();
        }
        return null;
    }

    public int getAnzahlGaeste() {
        return anzahlGaeste;
    }

    // ========== BEZIEHUNGEN ==========

    public void addRelationship(String sourceName, String targetName, int score) {
        Guest source = findGuest(sourceName);
        Guest target = findGuest(targetName);

        // Eine Beziehung wird nur gespeichert, wenn beide Gäste existieren.
        if (source != null && target != null) {
            relationships.add(new Relationship(source, target, score));
        }
    }

    public List<Relationship> getRelationships() {
        return relationships;
    }

    public boolean removeRelationship(Relationship relationship) {
        return relationships.remove(relationship);
    }

    // ========== ALGORITHMUS 1: MERGE SORT ==========

    public void sortGuestsByName() {
        List<Guest> list = getAllGuests();
        List<Guest> sorted = mergeSort(list);

        // Nach dem Sortieren wird die verkettete Liste neu aufgebaut.
        rebuildLinkedList(sorted);
    }

    private List<Guest> mergeSort(List<Guest> list) {
        if (list.size() <= 1) return list;

        // Die Liste wird in zwei Hälften geteilt.
        int mid = list.size() / 2;
        List<Guest> left = mergeSort(new ArrayList<>(list.subList(0, mid)));
        List<Guest> right = mergeSort(new ArrayList<>(list.subList(mid, list.size())));

        // Danach werden beide sortierten Hälften zusammengefügt.
        return merge(left, right);
    }

    private List<Guest> merge(List<Guest> left, List<Guest> right) {
        List<Guest> result = new ArrayList<>();
        int i = 0, j = 0;

        // Immer der alphabetisch kleinere Name kommt zuerst in die neue Liste.
        while (i < left.size() && j < right.size()) {
            if (left.get(i).getName().compareToIgnoreCase(right.get(j).getName()) <= 0) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }

        // Reste werden angehängt, falls eine Hälfte schon leer ist.
        while (i < left.size()) result.add(left.get(i++));
        while (j < right.size()) result.add(right.get(j++));
        return result;
    }

    private void rebuildLinkedList(List<Guest> sorted) {
        if (sorted.isEmpty()) {
            head = null;
            return;
        }
        head = sorted.get(0);
        head.setPrev(null);

        // Jeder Gast bekommt wieder seinen nächsten und vorherigen Nachbarn.
        Guest current = head;
        for (int i = 1; i < sorted.size(); i++) {
            Guest next = sorted.get(i);
            current.setNext(next);
            next.setPrev(current);
            current = next;
        }
        current.setNext(null);
    }

    // ========== ALGORITHMUS 2: BINARY SEARCH ==========

    public Guest binarySearch(String name) {
        List<Guest> list = getAllGuests();
        int left = 0, right = list.size() - 1;

        // Binary Search sucht immer in der Mitte der Liste.
        // Danach wird nur links oder rechts weitergesucht.
        // Wichtig: Die Liste sollte vorher sortiert sein.
        while (left <= right) {
            int mid = (left + right) / 2;
            int cmp = list.get(mid).getName().compareToIgnoreCase(name);
            if (cmp == 0) return list.get(mid);
            else if (cmp < 0) left = mid + 1;
            else right = mid - 1;
        }
        return null;
    }

    // ========== ALGORITHMUS 3: GREEDY ALGORITHM ==========

    public Map<Integer, List<Guest>> generateSeating(int anzahlTische, int personenProTisch) {
        List<Guest> alleGaeste = getAllGuests();
        Map<Integer, List<Guest>> tische = new LinkedHashMap<>();

        // Alle Tische werden zuerst leer vorbereitet.
        for (int i = 0; i < anzahlTische; i++) {
            tische.put(i, new ArrayList<>());
        }

        // Bei nur einem Tisch müssen alle Gäste an diesen Tisch.
        if (anzahlTische == 1) {
            tische.get(0).addAll(sortiereEinenTisch(alleGaeste));
            return tische;
        }

        // Gäste mit +10 werden als kleine Gruppe behandelt.
        List<List<Guest>> gruppen = erstelleGreedyGruppen(alleGaeste);

        // Schwierige Gruppen kommen zuerst, damit Greedy bessere Chancen hat.
        sortGroupsForGreedy(gruppen);

        // Greedy benutzt nur die echte Kapazität pro Tisch.
        if (platziereGruppenGreedy(gruppen, tische, personenProTisch)) {
            return tische;
        }

        // Wenn keine Lösung gefunden wurde, bleiben alle Tische leer.
        leereTische(tische);
        return tische;
    }

    private List<List<Guest>> erstelleGreedyGruppen(List<Guest> gaeste) {
        List<List<Guest>> gruppen = new ArrayList<>();
        Set<Guest> besuchteGaeste = new HashSet<>();

        // Jeder Gast kommt genau in eine Gruppe.
        for (Guest gast : gaeste) {
            if (besuchteGaeste.contains(gast)) continue;

            List<Guest> gruppe = new ArrayList<>();
            sammlePlusZehnFreunde(gast, gruppe, besuchteGaeste);
            gruppen.add(gruppe);
        }

        return gruppen;
    }

    private void sammlePlusZehnFreunde(Guest gast, List<Guest> gruppe, Set<Guest> besuchteGaeste) {
        if (besuchteGaeste.contains(gast)) return;

        // Der Gast gehört jetzt zu dieser Gruppe.
        besuchteGaeste.add(gast);
        gruppe.add(gast);

        // Alle direkten +10 Freunde kommen in dieselbe Gruppe.
        for (Relationship rel : relationships) {
            if (rel.getScore() < 10) continue;

            if (rel.getSource() == gast) {
                sammlePlusZehnFreunde(rel.getTarget(), gruppe, besuchteGaeste);
            }
            if (rel.getTarget() == gast) {
                sammlePlusZehnFreunde(rel.getSource(), gruppe, besuchteGaeste);
            }
        }
    }

    private void sortGroupsForGreedy(List<List<Guest>> gruppen) {
        gruppen.sort((gruppe1, gruppe2) -> {
            // Größere Gruppen sind schwieriger zu platzieren.
            int size = gruppe2.size() - gruppe1.size();
            if (size != 0) return size;

            // Gruppen mit -10 Konflikten sind auch schwieriger.
            int conflicts = countHardConflicts(gruppe2) - countHardConflicts(gruppe1);
            if (conflicts != 0) return conflicts;

            // Danach kommen Gruppen mit vielen Beziehungen.
            int relationshipCount = countRelationships(gruppe2) - countRelationships(gruppe1);
            if (relationshipCount != 0) return relationshipCount;

            // Zum Schluss wird nach dem ersten Namen sortiert.
            return gruppe1.get(0).getName().compareToIgnoreCase(gruppe2.get(0).getName());
        });
    }

    private void leereTische(Map<Integer, List<Guest>> tische) {
        for (List<Guest> tisch : tische.values()) {
            tisch.clear();
        }
    }

    private boolean platziereGruppenGreedy(List<List<Guest>> gruppen, Map<Integer, List<Guest>> tische, int personenProTisch) {
        for (List<Guest> gruppe : gruppen) {
            int besterTisch = findeBestenTisch(gruppe, tische, personenProTisch);

            // Wenn kein Tisch passt, ist dieser Versuch gescheitert.
            if (besterTisch == -1) {
                return false;
            }

            // Greedy setzt die ganze Gruppe an den aktuell besten Tisch.
            tische.get(besterTisch).addAll(gruppe);
        }

        return true;
    }

    private int findeBestenTisch(List<Guest> gruppe, Map<Integer, List<Guest>> tische, int personenProTisch) {
        int besterTisch = -1;
        int bestePunktzahl = Integer.MIN_VALUE;

        // Jeder Tisch wird geprüft und bewertet.
        for (int t = 0; t < tische.size(); t++) {
            List<Guest> tisch = tische.get(t);
            if (tisch.size() + gruppe.size() > personenProTisch) continue;
            if (hatVerboteneBeziehung(gruppe, tisch)) continue;

            int punktzahl = berechnePunktzahlFuerTisch(gruppe, tisch);

            // Höhere Punktzahl bedeutet: Dieser Tisch passt besser.
            if (punktzahl > bestePunktzahl) {
                bestePunktzahl = punktzahl;
                besterTisch = t;
            }
        }

        return besterTisch;
    }

    private List<Guest> sortiereEinenTisch(List<Guest> gaeste) {
        List<Guest> sortiert = new ArrayList<>(gaeste);

        // Bei einem Tisch können -10 Gäste nicht getrennt werden.
        // Deshalb werden sie nur möglichst weit auseinander angezeigt.
        for (Relationship rel : relationships) {
            if (rel.getScore() <= -10) {
                    setzeGastNachVorneUndHinten(sortiert, rel.getSource(), rel.getTarget());
            }
        }

        return sortiert;
    }

    private void setzeGastNachVorneUndHinten(List<Guest> gaeste, Guest ersterGast, Guest zweiterGast) {
        int indexErsterGast = gaeste.indexOf(ersterGast);
        int indexZweiterGast = gaeste.indexOf(zweiterGast);

        // Falls ein Gast nicht in der Liste ist, machen wir nichts.
        if (indexErsterGast == -1 || indexZweiterGast == -1) return;

        // Ein Gast kommt eher nach vorne.
        Collections.swap(gaeste, 0, indexErsterGast);

        // Der andere Gast kommt ungefähr gegenüber.
        int gegenueber = gaeste.size() / 2;
        indexZweiterGast = gaeste.indexOf(zweiterGast);
        Collections.swap(gaeste, gegenueber, indexZweiterGast);
    }

    private int countHardConflicts(List<Guest> gruppe) {
        int count = 0;

        // Die Konflikte aller Gäste in der Gruppe werden zusammengezählt.
        for (Guest gast : gruppe) {
            count += countHardConflicts(gast);
        }

        return count;
    }

    private int countHardConflicts(Guest gast) {
        int count = 0;

        // Gezählt werden nur sehr schlechte Beziehungen.
        for (Relationship rel : relationships) {
            if ((rel.getSource() == gast || rel.getTarget() == gast) && rel.getScore() <= -10) {
                count++;
            }
        }
        return count;
    }

    private int countRelationships(List<Guest> gruppe) {
        int count = 0;

        // Die Beziehungen aller Gäste in der Gruppe werden zusammengezählt.
        for (Guest gast : gruppe) {
            count += countRelationships(gast);
        }

        return count;
    }

    private int countRelationships(Guest gast) {
        int count = 0;

        // Jede Beziehung zählt, egal ob positiv, neutral oder negativ.
        for (Relationship rel : relationships) {
            if (rel.getSource() == gast || rel.getTarget() == gast) {
                count++;
            }
        }
        return count;
    }

    private boolean hatVerboteneBeziehung(Guest gast, List<Guest> tisch) {
        for (Guest anderer : tisch) {
            for (Relationship rel : relationships) {
                // Es ist egal, in welcher Richtung die Beziehung gespeichert wurde.
                boolean gleichePersonen = (rel.getSource() == gast && rel.getTarget() == anderer)
                        || (rel.getSource() == anderer && rel.getTarget() == gast);
                // -10 bedeutet: Diese zwei Gäste dürfen nicht zusammen sitzen.
                if (gleichePersonen && rel.getScore() <= -10) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean hatVerboteneBeziehung(List<Guest> gruppe, List<Guest> tisch) {
        // Kein Gast der Gruppe darf einen -10 Konflikt am Tisch haben.
        for (Guest gast : gruppe) {
            if (hatVerboteneBeziehung(gast, tisch)) {
                return true;
            }
        }

        // Auch innerhalb der Gruppe darf kein -10 Konflikt sein.
        for (Guest gast : gruppe) {
            if (hatVerboteneBeziehung(gast, gruppe)) {
                return true;
            }
        }

        return false;
    }

    private int berechnePunktzahlFuerTisch(Guest gast, List<Guest> tisch) {
        int gesamt = 0;

        // Positive Beziehungen erhöhen die Punktzahl, negative senken sie.
        for (Guest anderer : tisch) {
            for (Relationship rel : relationships) {
                if (rel.getSource() == gast && rel.getTarget() == anderer) {
                    gesamt += rel.getScore();
                }
                if (rel.getSource() == anderer && rel.getTarget() == gast) {
                    gesamt += rel.getScore();
                }
            }
        }
        return gesamt;
    }

    private int berechnePunktzahlFuerTisch(List<Guest> gruppe, List<Guest> tisch) {
        int gesamt = 0;

        // Die ganze Gruppe wird mit dem Tisch verglichen.
        for (Guest gast : gruppe) {
            gesamt += berechnePunktzahlFuerTisch(gast, tisch);
        }

        return gesamt;
    }

    // Beziehung löschen
    public boolean removeRelationship(String sourceName, String targetName) {
        return relationships.removeIf(rel -> rel.matches(sourceName, targetName));
    }
}
