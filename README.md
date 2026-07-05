# Party Seating Planner FX

Party Seating Planner FX is a JavaFX desktop application for creating seating plans for parties and events. The application allows users to add guests, define relationships between them, configure tables, and generate a seating arrangement.

## Features

- Add and remove guests
- Store guests in a doubly linked list
- Add relationships between guests with positive, neutral, or negative scores
- Sort guests by name
- Search for guests
- Generate a seating plan based on table count and table capacity
- Display the seating plan in a JavaFX interface

## Algorithms Used

The project uses several basic data structures and algorithms. Guests are stored in a **doubly linked list**, which allows the application to move through the guest list in both directions.

**Merge sort** is used to sort guests alphabetically by name. **Binary search** is used to find guests efficiently after the list has been sorted.

The seating plan is generated with a **greedy algorithm**. Guests with strong positive relationships are grouped together first, and the algorithm then tries to place each group at the best available table while respecting table capacity and avoiding strong negative conflicts.

## Technologies

- Java
- JavaFX
- Maven

## How to Run

1. Clone the repository.
2. Open the project in IntelliJ IDEA.
3. Select the saved run configuration named `PartySeatingPlanner`.
4. Run the project using this configuration.

The project includes the run configuration in `.idea/runConfigurations/PartySeatingPlanner.xml`, so users should not need to create the configuration manually.

