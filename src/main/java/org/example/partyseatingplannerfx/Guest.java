package org.example.partyseatingplannerfx;

public class Guest {
    // Name des Gastes.
    private String name;

    // Nächster Gast in der doppelt verketteten Liste.
    private Guest next;

    // Vorheriger Gast in der doppelt verketteten Liste.
    private Guest prev;

    public Guest(String name) {
        // Beim Erstellen ist der Gast noch nicht mit anderen Gästen verbunden.
        this.name = name;
        this.next = null;
        this.prev = null;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Guest getNext() {
        return next;
    }

    public void setNext(Guest next) {
        this.next = next;
    }

    public Guest getPrev() {
        return prev;
    }

    public void setPrev(Guest prev) {
        this.prev = prev;
    }

    @Override
    public String toString() {
        // So wird der Gast als Text angezeigt.
        return name;
    }
}
