# FlashForge

A JavaFX desktop study app. Build decks of flashcards and multiple-choice questions, study them card by card, take timed quizzes, and look back at your past scores. Everything is saved to local files, so decks and scores are still there the next time you open the app.

**CSCI 282 group project:** Jordan Davis, Tate Verzwyvelt, Ziyan Rajani

## Requirements

- **JDK 21 or newer** (tested with JDK 21 and JDK 25)
- **Internet connection on the first run only**, so Maven can download JavaFX 21
- IntelliJ IDEA is recommended, but not required

You do not need to install JavaFX or Maven yourself. The project's `pom.xml` downloads JavaFX, and the included Maven wrapper (`mvnw` / `mvnw.cmd`) downloads Maven.

## How to run

### Option A: IntelliJ IDEA (recommended)

1. **File → Open** and select this folder (the one containing `pom.xml`). Choose **Open as Project** if asked.
2. Wait for IntelliJ to finish importing the Maven project (progress bar at the bottom).
3. If asked for a JDK, pick JDK 21 or newer (**File → Project Structure → Project → SDK**).
4. Open `src/main/java/com/flashforge/App.java` and click the green **Run** arrow next to `main`.

### Option B: Command line

From this folder:

| System | Command |
| --- | --- |
| Windows | `mvnw.cmd javafx:run` |
| macOS / Linux | `./mvnw javafx:run` |

If Maven is already installed, `mvn javafx:run` works too.

## Using the app

On the first run the app creates a ready-made deck called **Presentation** (5 multiple-choice questions), so every screen has something to show.

| Screen | What you can do |
| --- | --- |
| **Main menu** | Go to Decks, Study, Quiz or History |
| **Decks** | Create, rename and delete decks; open a deck to edit its cards |
| **Card editor** | Add, edit and delete cards. Fill in 2–4 options and pick the correct one for a multiple-choice card, or leave the options blank for a plain flip card |
| **Study** | Pick a deck, then flip through its cards (Previous / Flip / Next) |
| **Quiz** | Pick a deck, then answer its multiple-choice cards in random order, 20 seconds per question |
| **Results** | Score, percent and a short message; Try Again or go back to the menu |
| **History** | Every quiz taken, newest first |

### Saved data

Decks and quiz history are stored as text files in a `data` folder inside the project folder:

- `data/decks.txt`: every deck and card
- `data/history.txt`: one line per finished quiz

**To reset the app** (for example, before a demo), close it and delete the `data` folder. The next run starts fresh with only the Presentation deck.

## Project structure

```
src/main/java/
├── module-info.java              Java module setup (requires JavaFX, exports our packages)
└── com/flashforge/
    ├── App.java                  Entry point; owns the window and switches between screens
    ├── model/
    │   ├── Deck.java             A named list of flashcards
    │   ├── Flashcard.java        Question, answer, optional multiple-choice options
    │   └── QuizResult.java       One finished quiz: deck, score, total, date
    ├── data/
    │   └── DataManager.java      The only class that reads and writes files
    └── ui/
        ├── MainMenuView.java     Main menu
        ├── DeckManagerView.java  Create, rename, delete and open decks
        ├── CardEditorView.java   Add, edit and delete cards in one deck
        ├── DeckPickerView.java   Choose a deck before studying or quizzing
        ├── StudyView.java        Flip-card study mode
        ├── QuizView.java         Timed multiple-choice quiz
        ├── ResultsView.java      Quiz score screen
        └── HistoryView.java      List of past quiz scores
```

Each screen is a class with a `getView()` method that builds and returns its layout. `App` puts that layout in the window. Screens never open each other directly: they receive `Runnable` actions (for example "go back") from `App`, so all navigation lives in one place.

## Troubleshooting

| Problem | Fix |
| --- | --- |
| `modules are not supported in -source 8` | Reload the Maven project (Maven panel → Reload). The `pom.xml` sets Java 21. |
| `javafx` imports are red in IntelliJ | Right-click `pom.xml` → **Add as Maven Project**, then reload. |
| `Unsupported class file major version` | Your JDK is older than 21. Install JDK 21 or newer. |
| The app shows old test decks | Close the app and delete the `data` folder. |
