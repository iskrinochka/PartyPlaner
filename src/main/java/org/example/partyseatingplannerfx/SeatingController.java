package org.example.partyseatingplannerfx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

public class SeatingController {

    // Felder und Listen aus der FXML-Datei.
    @FXML private TextField guestNameField;
    @FXML private Label guestCountLabel;
    @FXML private ListView<String> guestListView;

    @FXML private TextField sourceField;
    @FXML private TextField targetField;
    @FXML private ComboBox<String> scoreComboBox;
    @FXML private ListView<Relationship> relationshipListView;

    @FXML private TextField anzahlTischeField;
    @FXML private TextField personenProTischField;
    @FXML private VBox seatingContainer;

    private SeatingPlanner planner;
    private ObservableList<String> guestObservableList;
    private ObservableList<Relationship> relationshipObservableList;

    @FXML
    public void initialize() {
        // Das Datenmodell und die JavaFX-Listen werden vorbereitet.
        planner = new SeatingPlanner();
        // ObservableLists sind Datenquellen für die sichtbaren ListViews.
        guestObservableList = FXCollections.observableArrayList();
        relationshipObservableList = FXCollections.observableArrayList();

        // Die sichtbaren Listen bekommen ihre Datenquellen.
        // Wenn die ObservableList geändert wird, zeigt die ListView die neuen Daten.
        guestListView.setItems(guestObservableList);
        relationshipListView.setItems(relationshipObservableList);

        // Jede Zeile bekommt zusätzlich einen kleinen Lösch-Button.
        setupGuestListCells();
        setupRelationshipListCells();

        // Auswahl für die Stärke einer Beziehung.
        scoreComboBox.setItems(FXCollections.observableArrayList(
                "+10 (mag sehr)",
                "+5 (mag)",
                "0 (neutral)",
                "-5 (mag nicht so)",
                "-10 (mag gar nicht)"
        ));
        scoreComboBox.setValue("0 (neutral)");

        addDemoData();
    }

    private void addDemoData() {
        // Kleine Startdaten, damit man die App sofort testen kann.
        planner.addGuest("Anna");
        planner.addGuest("Lisa");
        planner.addGuest("Bob");
        planner.addGuest("Tom");
        planner.addGuest("Maria");
        planner.addGuest("Julia");
        planner.addGuest("David");

        planner.addRelationship("Lisa", "Anna", 10);
        planner.addRelationship("Bob", "Lisa", -10);
        planner.addRelationship("Tom", "Maria", 5);
        planner.addRelationship("Anna", "Bob", 0);
        planner.addRelationship("Julia", "David", 8);

        refreshGuestList();
        refreshRelationshipList();
    }

    @FXML
    private void onAddGuest() {
        String name = guestNameField.getText().trim();

        // Leere Namen werden nicht gespeichert.
        if (name.isEmpty()) {
            showAlert("Bitte einen Namen eingeben!");
            return;
        }

        planner.addGuest(name);
        refreshAllAfterDataChange();
        guestNameField.clear();
        showMessage("Gast hinzugefügt: " + name);
    }

    @FXML
    private void onSortGuests() {
        if (planner.getAnzahlGaeste() == 0) {
            showAlert("Keine Gäste zum Sortieren vorhanden!");
            return;
        }
        planner.sortGuestsByName();
        refreshGuestList();
        clearSeating();
        showMessage("Merge Sort: Gäste wurden sortiert)");
    }

    @FXML
    private void onSearchGuest() {
        String name = guestNameField.getText().trim();
        if (name.isEmpty()) {
            showAlert("Bitte einen Namen zum Suchen eingeben!");
            return;
        }

        // Binary Search braucht eine sortierte Liste.
        planner.sortGuestsByName();
        refreshGuestList();

        // Wenn der Gast gefunden wird, markieren wir ihn.
        Guest found = planner.binarySearch(name);
        if (found != null) {
            showMessage("Gast gefunden: " + found.getName());
            // Der gefundene Name wird in der sichtbaren Liste markiert.
            guestListView.getSelectionModel().select(found.getName());
        } else {
            showAlert("Gast nicht gefunden: " + name);
        }
    }

    @FXML
    private void onAddRelationship() {
        String source = sourceField.getText().trim();
        String target = targetField.getText().trim();
        String scoreText = scoreComboBox.getValue();

        if (source.isEmpty() || target.isEmpty()) {
            showAlert("Bitte Quelle und Ziel eingeben!");
            return;
        }

        if (source.equalsIgnoreCase(target)) {
            showAlert("Ein Gast kann keine Beziehung zu sich selbst haben!");
            return;
        }

        int score = getSelectedScore(scoreText);

        // Die Beziehung wird gespeichert und die alte Sitzordnung wird gelöscht,
        // weil sich die neue Beziehung auf die Sitzplanung auswirken kann.
        planner.addRelationship(source, target, score);
        refreshAllAfterDataChange();
        sourceField.clear();
        targetField.clear();
        showMessage("Beziehung gespeichert: " + source + " -> " + target);
    }

    @FXML
    private void onRefreshRelationships() {
        refreshRelationshipList();
    }

    @FXML
    private void onGenerateSeating() {
        Integer tische = readNumber(anzahlTischeField, "Bitte gültige Zahlen für Tische und Personen eingeben!");
        Integer personenProTisch = readNumber(personenProTischField, "Bitte gültige Zahlen für Tische und Personen eingeben!");

        // Bei falscher Eingabe liefert die Hilfsmethode null.
        if (tische == null || personenProTisch == null) {
            return;
        }

        // Null oder negative Werte machen keinen Sinn.
        if (tische <= 0 || personenProTisch <= 0) {
            showAlert("Tische und Personen müssen größer als 0 sein!");
            return;
        }

        if (planner.getAnzahlGaeste() == 0) {
            clearSeating();
            showAlert("Keine Gäste vorhanden!");
            return;
        }

        int anzahlGaeste = planner.getAnzahlGaeste();
        int maxPlaetze = tische * personenProTisch;
        clearSeating();

        // Vor der Berechnung prüfen wir, ob überhaupt genug Plätze vorhanden sind.
        if (maxPlaetze < anzahlGaeste) {
            showAlert("Sie haben " + anzahlGaeste + " Gäste, aber mit diesen Einstellungen können Sie nur "
                    + maxPlaetze + " haben. Verändern Sie die Einstellungen.");
            return;
        }

        // Map: Tischnummer -> Liste der Gäste an diesem Tisch.
        Map<Integer, List<Guest>> tischMap = planner.generateSeating(tische, personenProTisch);

        // Nach der Berechnung prüfen wir, ob wirklich alle Gäste sitzen.
        if (countPlacedGuests(tischMap) < anzahlGaeste) {
            showAlert("Mit diesen Beziehungen können nicht alle Gäste platziert werden. "
                    + "Verändern Sie die Einstellungen oder die Beziehungen.");
            return;
        }

        showSeating(tischMap);
        showMessage("Sitzplan generiert!");
    }

    private void showSeating(Map<Integer, List<Guest>> tischMap) {
        // Diese Box enthält später alle Tisch-Karten nebeneinander.
        HBox tischeBox = new HBox(25);
        tischeBox.setAlignment(Pos.CENTER);
        tischeBox.setPadding(new Insets(20));

        int tableIndex = 0;
        for (Map.Entry<Integer, List<Guest>> entry : tischMap.entrySet()) {
            // getKey() ist die echte Tischnummer aus der Map.
            int tableNum = entry.getKey() + 1;
            // getValue() ist die Gästeliste für diesen Tisch.
            List<Guest> guests = entry.getValue();

            // Jeder Tisch bekommt seine eigene kleine Karte.
            VBox tableBox = new VBox(10);
            tableBox.setAlignment(Pos.CENTER);
            tableBox.setPadding(new Insets(15));
            tableBox.setPrefWidth(220);
            tableBox.setPrefHeight(280);
            // tableIndex wird nur für wechselnde CSS-Farben benutzt.
            tableBox.getStyleClass().add("table-card-" + ((tableIndex % 7) + 1));

            // Tisch Titel
            Label title = new Label("TISCH " + tableNum);
            title.getStyleClass().add("table-title");

            Pane seatingLayout = createCircularSeatingLayout(guests);

            tableBox.getChildren().addAll(title, seatingLayout);
            tischeBox.getChildren().add(tableBox);
            tableIndex++;
        }

        // Die fertige Tisch-Box wird in den sichtbaren Bereich eingefügt.
        seatingContainer.getChildren().add(tischeBox);
    }

    private Pane createCircularSeatingLayout(List<Guest> guests) {
        // In diesem Pane werden Gäste um einen runden Tisch platziert.
        Pane pane = new Pane();
        pane.getStyleClass().add("round-table-layout");

        // Symbol für die Tischmitte.
        Label tableCenter = new Label("◯");
        tableCenter.getStyleClass().add("plate-icon");
        tableCenter.setLayoutX(86);
        tableCenter.setLayoutY(58);
        // Children sind alle Elemente, die im Pane sichtbar liegen.
        pane.getChildren().add(tableCenter);

        if (guests.isEmpty()) {
            // Leere Tische werden sichtbar markiert.
            Label empty = new Label("(leer)");
            empty.getStyleClass().add("empty-table");
            empty.setLayoutX(70);
            empty.setLayoutY(72);
            pane.getChildren().add(empty);
            return pane;
        }

        // Für jeden Gast werden x- und y-Koordinaten berechnet.
        double[][] positions = getSeatPositions(guests.size());

        // Jeder Gast bekommt eine feste Position am Tisch.
        for (int i = 0; i < guests.size(); i++) {
            // i ist der Index des aktuellen Gastes in der Liste.
            Label guestLabel = createGuestLabel(guests.get(i).getName());
            guestLabel.setLayoutX(positions[i][0]);
            guestLabel.setLayoutY(positions[i][1]);
            // Ohne add() wird das Label nicht angezeigt.
            pane.getChildren().add(guestLabel);
        }

        return pane;
    }

    private double[][] getSeatPositions(int guestCount) {
        double[][] positions = new double[guestCount][2];

        // Mittelpunkt des Kreises im Pane.
        double centerX = 100;
        double centerY = 81;

        // Größe eines Namensschildes.
        double labelWidth = 80;
        double labelHeight = 34;

        // Kleine Gruppen bleiben näher am Tisch.
        double radiusX = guestCount <= 4 ? 42 : 78;
        double radiusY = guestCount == 2 ? 0 : 64;

        // Zwei Gäste sitzen links und rechts, sonst startet es oben.
        // Das ist eine kurze if-else-Schreibweise.
        double startAngle = guestCount == 2 ? Math.PI : -Math.PI / 2;

        // Für jeden Gast wird ein Punkt auf dem Kreis berechnet.
        for (int i = 0; i < guestCount; i++) {
            // i bestimmt, welcher Platz auf dem Kreis gerade berechnet wird.
            double angle = startAngle + (2 * Math.PI * i / guestCount);

            // Das Label wird mittig auf diesen Punkt gesetzt.
            // cos berechnet die x-Richtung, sin berechnet die y-Richtung.
            positions[i][0] = centerX + radiusX * Math.cos(angle) - labelWidth / 2;
            positions[i][1] = centerY + radiusY * Math.sin(angle) - labelHeight / 2;
        }

        return positions;
    }

    private Label createGuestLabel(String name) {
        // Einheitliches Aussehen für einen Gast am Tisch.
        // Ein Label ist ein sichtbares Textfeld mit dem Namen.
        Label label = new Label(name);
        label.setAlignment(Pos.CENTER);
        label.setPrefWidth(80);
        label.setPadding(new Insets(8, 0, 8, 0));
        label.getStyleClass().add("guest-bubble");
        return label;
    }

    private void setupGuestListCells() {
        // Eigene Listenzelle: Name links, Lösch-Button rechts.
        guestListView.setCellFactory(listView -> createDeleteCell(
                guestName -> guestName,
                guestName -> planner.removeGuest(guestName)
        ));
    }

    private void setupRelationshipListCells() {
        // Eigene Listenzelle für Beziehungen mit Lösch-Button.
        relationshipListView.setCellFactory(listView -> createDeleteCell(
                relationship -> relationship.toString(),
                relationship -> planner.removeRelationship(relationship)
        ));
    }

    private <T> ListCell<T> createDeleteCell(Function<T, String> textFunction, Consumer<T> deleteFunction) {
        return new ListCell<T>() {
            private final Label textLabel = new Label();
            private final Region spacer = new Region();
            private final Button deleteButton = new Button("x");
            private final HBox row = new HBox(8, textLabel, spacer, deleteButton);

            {
                // Text links, Abstand in der Mitte, Button rechts.
                row.setAlignment(Pos.CENTER_LEFT);
                HBox.setHgrow(spacer, Priority.ALWAYS);

                // CSS-Klasse für den kleinen roten Button.
                deleteButton.getStyleClass().add("delete-list-button");
                deleteButton.setOnAction(event -> {
                    T item = getItem();
                    if (item == null) return;

                    // Die passende Lösch-Funktion kommt von außen.
                    deleteFunction.accept(item);
                    refreshAllAfterDataChange();
                });
            }

            @Override
            protected void updateItem(T item, boolean empty) {
                // super ruft zuerst die normale JavaFX-Logik der ListCell auf.
                super.updateItem(item, empty);

                // Leere JavaFX-Zeilen bekommen keine Grafik.
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    // Normale Zeilen zeigen Text und Lösch-Button.
                    textLabel.setText(textFunction.apply(item));
                    setGraphic(row);
                }
            }
        };
    }

    private void refreshGuestList() {
        // Die sichtbare Gästeliste wird aus dem Planner neu geladen.
        guestObservableList.clear();
        for (Guest g : planner.getAllGuests()) {
            guestObservableList.add(g.getName());
        }
        guestCountLabel.setText("Alle Gäste: " + planner.getAnzahlGaeste());
    }

    private void refreshRelationshipList() {
        // Die sichtbare Beziehungsliste wird aus dem Planner neu geladen.
        relationshipObservableList.clear();
        for (Relationship r : planner.getRelationships()) {
            relationshipObservableList.add(r);
        }
    }

    private void refreshAllAfterDataChange() {
        // Nach Datenänderungen ist der alte Sitzplan nicht mehr aktuell.
        // Deshalb werden Listen aktualisiert und der Sitzplan gelöscht.
        refreshGuestList();
        refreshRelationshipList();
        clearSeating();
    }

    private void clearSeating() {
        // Entfernt alle gezeichneten Tische aus der Oberfläche.
        // clear() löscht alle Kinder im seatingContainer.
        seatingContainer.getChildren().clear();
    }

    private int getSelectedScore(String scoreText) {
        // Die ComboBox zeigt Text, intern brauchen wir aber eine Zahl.
        if (scoreText.startsWith("+10")) return 10;
        if (scoreText.startsWith("+5")) return 5;
        if (scoreText.startsWith("-10")) return -10;
        if (scoreText.startsWith("-5")) return -5;
        return 0;
    }

    private Integer readNumber(TextField field, String errorMessage) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException e) {
            showAlert(errorMessage);
            return null;
        }
    }

    private int countPlacedGuests(Map<Integer, List<Guest>> tischMap) {
        int count = 0;

        // Alle Gäste an allen Tischen werden zusammengezählt.
        for (List<Guest> guests : tischMap.values()) {
            count += guests.size();
        }

        return count;
    }

    private void showMessage(String msg) {
        // Einfaches Info-Fenster.
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showAlert(String msg) {
        // Warnfenster für falsche Eingaben oder unmögliche Sitzpläne.
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Achtung");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
