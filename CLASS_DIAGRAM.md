# Class Diagram - Snake and Ladder Game

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                          Main                                    │
│      (Entry point, User Input Handling)                         │
│─────────────────────────────────────────────────────────────────│
│  - main(String[] args): void                                   │
│  - readPositiveInt(Scanner, String): int                       │
│  - readMinInt(Scanner, String, int): int                       │
│  - readDifficulty(Scanner): Difficulty                         │
└─────────────────┬───────────────────────────────────────────────┘
                  │ creates
                  ▼
┌─────────────────────────────────────────────────────────────────┐
│                   SnakeAndLadderGame                            │
│      (Core Game Logic & Board Generation)                      │
│─────────────────────────────────────────────────────────────────│
│  Properties:                                                   │
│  - boardSide: int                                              │
│  - lastCell: int (= boardSide²)                                │
│  - difficulty: Difficulty                                      │
│  - random: Random                                              │
│  - board: Board                                                │
│  - players: List<Player>                                       │
│                                                                 │
│  Methods:                                                      │
│  - play(): void                          ◄─── Main gameplay    │
│  - generateBoardObjects(): void          ◄─── Generates snakes │
│  - validateFeasibility(): void           └─── & ladders        │
│  - initializePlayers(int): void                                │
│  - hasCycle(Map): boolean                ◄─── Cycle detection  │
│  - createSnakeCandidate(Set): int[]                            │
│  - createLadderCandidate(Set): int[]                           │
│  - printBoardConfig(): void                                    │
└─────────────────┬───────────────┬───────────────────────────────┘
                  │ uses          │ uses
                  │               │
        ┌─────────▼─────┐   ┌─────▼──────────────┐
        │               │   │                    │
        ▼               ▼   ▼                    ▼
    ┌─────────┐   ┌────────────┐   ┌──────────────────┐
    │ Board   │   │  Player    │   │   Difficulty    │
    ├─────────┤   ├────────────┤   ├──────────────────┤
    │ snakes: │   │ name: String
    │ Map<Int,│   │ position:  │   │ EASY             │
    │  Int>   │   │ int        │   │ HARD             │
    │         │   │            │   │                  │
    │ ladders:│   │ Methods:   │   └──────────────────┘
    │ Map<Int,│   │ getName( ) │
    │  Int>   │   │ getPosition
    │         │   │ setPosition│      ┌──────────┐
    │ Methods:│   └────────────┘      │  Dice    │
    │ addSnake│                       ├──────────┤
    │ addLdder│                       │ roll():  │
    │ applyJ  │                       │  int     │
    │ ump()   │                       └──────────┘
    │ getSnaks
    │ getLdrs │
    └─────────┘
```

## Class Descriptions

### **Main**
- **Responsibility**: Program entry point and user input validation
- **Key Methods**:
  - `main()`: Initializes Scanner, collects user inputs, creates game instance
  - `readPositiveInt()`: Loops until user enters valid positive integer
  - `readMinInt()`: Loops until user enters integer ≥ minimum threshold
  - `readDifficulty()`: Loops until user enters "easy" or "hard"

### **SnakeAndLadderGame**
- **Responsibility**: Core game orchestration, board generation, gameplay loop
- **Key Methods**:
  - `play()`: Main gameplay loop; handles turns, movement, snake/ladder logic
  - `generateBoardObjects()`: Places exactly n snakes and n ladders randomly
  - `hasCycle()`: Detects cycles in snake/ladder transition graph
  - `validateFeasibility()`: Ensures board is large enough for game setup

### **Board**
- **Responsibility**: Stores and manages snakes and ladders
- **Data**:
  - `snakes`: Map of head position → tail position
  - `ladders`: Map of start position → end position
- **Key Methods**:
  - `applyJump()`: Returns new position after snake/ladder transition (or same position if no transition)

### **Player**
- **Responsibility**: Tracks individual player state
- **Data**:
  - `name`: Player identifier (e.g., "Player-1")
  - `position`: Current board position (0 = outside board, 1 to n² = on board)

### **Dice**
- **Responsibility**: Generates random roll (1-6)
- **Key Methods**:
  - `roll()`: Returns random integer from 1 to 6

### **Difficulty** (Enum)
- **Values**: `EASY`, `HARD`
- **Used**: To configure snake/ladder drop and rise ranges during generation

## Data Flow Diagram

```
User Input
    │
    ├─ n (board size)
    ├─ players (count)
    └─ difficulty
         │
         ▼
    ┌─────────────────────────┐
    │ SnakeAndLadderGame()    │
    │ Constructor             │
    └────┬────────────────────┘
         │
         ├─→ validateFeasibility()  [Check if board is large enough]
         │
         ├─→ initializePlayers()    [Create Player objects]
         │
         └─→ generateBoardObjects() [Random placement with cycle check]
              │
              ├─→ createSnakeCandidate()
              ├─→ createLadderCandidate()
              └─→ hasCycle()          [Detects and prevents cycles]
         │
         ▼
    ┌─────────────────────────┐
    │ play()                  │
    │ (Main Gameplay Loop)    │
    └────┬────────────────────┘
         │
         └─ While activePlayers.size() >= 2:
            │
            ├─ Player rolls Dice
            │
            ├─ Calculate new position: pos + diceValue
            │
            ├─ Check if pos > n²: if yes, skip move
            │
            ├─ Call Board.applyJump(pos): handle snake/ladder
            │
            ├─ Check if pos == n²: if yes, player wins
            │
            └─ Cycle to next player
         │
         ▼
    Print Final Rankings
```

## Interaction Sequence (Single Turn)

```
1. SnakeAndLadderGame.play()
   │
   ├─ current ← Remove next Player from queue
   │
   ├─ diceValue ← Dice.roll()
   │
   ├─ attempted ← current.position + diceValue
   │
   ├─ if (attempted > lastCell)
   │  └─ Player stays in place, re-queued
   │
   ├─ else
   │  ├─ current.setPosition(attempted)
   │  │
   │  ├─ updatedPos ← Board.applyJump(attempted)
   │  │   │
   │  │   └─ if (Board.snakes.contains(attempted))
   │  │       └─ return Board.snakes[attempted]  (slide down)
   │  │
   │  │   └─ if (Board.ladders.contains(attempted))
   │  │       └─ return Board.ladders[attempted] (climb up)
   │  │
   │  │   └─ return attempted (no transition)
   │  │
   │  ├─ current.setPosition(updatedPos)
   │  │
   │  └─ if (current.position == lastCell)
   │      └─ Add to winners list (player is out)
   │
   └─ Re-queue player or continue
```

## Key Design Decisions

| Aspect | Choice | Reason |
|--------|--------|--------|
| Snake/Ladder Gen | Random with cycle check | Ensures no infinite loops |
| Position 0 | Outside board | Standard snake & ladder rule |
| Board Size | n×n cells (1 to n²) | Generic, scalable design |
| Difficulty | Easy/Hard variant sizes | Differentiate difficulty without changing rules |
| Turn Queue | LinkedList | FIFO ordering, efficient add/remove |
| Winner Tracking | Separate list in play() | Maintains final rankings |
