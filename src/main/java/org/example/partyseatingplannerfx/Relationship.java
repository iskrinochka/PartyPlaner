package org.example.partyseatingplannerfx;

public class Relationship {
    // Gast, von dem die Beziehung ausgeht.
    private Guest source;

    // Gast, zu dem die Beziehung geht.
    private Guest target;

    // Bewertung: positiv, neutral oder negativ.
    private int score;

    public Relationship(Guest source, Guest target, int score) {
        // Eine Beziehung verbindet zwei Gäste mit einer Punktzahl.
        this.source = source;
        this.target = target;
        this.score = score;
    }

    public Guest getSource() {
        return source;
    }

    public Guest getTarget() {
        return target;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    @Override
    public String toString() {
        // Diese Texte sieht man später in der Beziehungsliste.
        String art = score > 0 ? "mag" : (score < 0 ? "mag NICHT" : "neutral zu");
        return source.getName() + " " + art + " " + target.getName() + " (" + score + ")";
    }

    public boolean matches(String sourceName, String targetName) {
        // Hilft beim Löschen einer Beziehung nach zwei Namen.
        return source.getName().equalsIgnoreCase(sourceName) &&
                target.getName().equalsIgnoreCase(targetName);
    }
}
