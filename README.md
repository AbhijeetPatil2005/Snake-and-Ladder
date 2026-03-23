# Snake and Ladder Game

A console-based implementation of the classic Snake and Ladder board game in Java.

## Features

- **Dynamic Board Size**: Create boards of any size (`n x n`, where cells range from 1 to n²)
- **Multiple Players**: Support for 2 or more players
- **Difficulty Levels**: 
  - **Easy**: Larger snakes and smaller ladders (favors advancement)
  - **Hard**: Smaller snakes and larger ladders (more challenging)
- **Randomized Board Generation**: Snakes and ladders are randomly placed with no cycles
- **Turn-Based Gameplay**: Players take turns rolling a 6-sided dice
- **Smart Movement**: Moves that exceed the final cell are blocked

## Game Rules

1. The board has cells numbered from **1 to n²**
2. Each player starts at position **0** (outside the board)
3. Players take turns rolling a dice (random value 1-6)
4. A player moves forward by the dice value (e.g., at position 7 with dice 4 → position 11)
5. If a player lands on a **snake head**, they slide down to the **snake tail**
6. If a player lands on a **ladder start**, they climb up to the **ladder end**
7. If a move would take a player beyond position n², the player stays in place
8. The game continues until only 1 player remains (all others have reached n²)
9. Final rankings are printed in order of completion

## Project Structure

```
Snake and Ladder/
├── src/
│   ├── Main.java                 # Entry point, input handling
│   ├── SnakeAndLadderGame.java   # Game logic, board generation
│   ├── Board.java                # Snake/ladder storage and transitions
│   ├── Player.java               # Player state (position, name)
│   ├── Dice.java                 # Random dice roller
│   └── Difficulty.java           # Difficulty enum (EASY, HARD)
├── README.md                      # This file
└── CLASS_DIAGRAM.md               # Architecture diagram
```

## Compilation

From the project root:

```bash
javac src/*.java
```

All `.class` files will be generated in the `src/` directory.

## Running the Game

```bash
java -cp src Main
```

### Interactive Prompts

1. **Enter board size n**: The board will be n×n (e.g., 5 for 5×5 = 25 cells)
2. **Enter number of players**: Must be at least 2
3. **Enter difficulty level**: Type `easy` or `hard`

### Example Session

```
Enter board size n (board will be n x n): 5
Enter number of players: 3
Enter difficulty level (easy/hard): hard

Generated Snakes:
Snake: 10 -> 3
Snake: 14 -> 5
...

Game started on a 5x5 board (1 to 25).
Difficulty: HARD

Player-1 rolls: 4
Player-1 moves to 4
Player-1 now at 4

Player-2 rolls: 5
Player-2 moves to 5
Player-2 now at 5
...

Final Results:
1. Player-1
2. Player-3
```

## Board Size Recommendations

- **Minimum**: n ≥ 5 (ensures enough space for n snakes and n ladders)
- **Typical**: n = 10 (100 cells, balanced gameplay)
- **Large**: n = 20+ (longer games, more strategic depth)

## Difficulty Levels Explained

### Easy
- Snakes drop players 1 to (n+2) cells
- Ladders advance players (n) to (2·n+3) cells
- **Effect**: More opportunities to advance toward the goal

### Hard
- Snakes drop players (n) to (2·n+3) cells
- Ladders advance players 1 to (n+2) cells
- **Effect**: More frequent setbacks, longer gameplay

## Technical Details

- **Language**: Java (no external dependencies)
- **Build Tool**: Standard `javac` compiler
- **Architecture**: Object-oriented design with 6 classes
- **Cycle Prevention**: Graph traversal ensures no infinite loops in snake/ladder chains

## Known Constraints

- Board size must be large enough to accommodate n snakes and n ladders with unique endpoints (typically n ≥ 5)
- Snakes and ladders are guaranteed to be acyclic (no A→B→...→A chains)
