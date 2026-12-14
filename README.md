# Snake Game

> **Gameplay Demo:** [Watch Screen Recording (MP4)](Screen%20Recording%202026-12-12%20195025.mp4)

A complete 2D Snake game built with Java Swing for a university OOP lab assignment. It uses only the standard Java JDK (`javax.swing.*`, `java.awt.*`, and `javax.sound.sampled.*`) - no external dependencies.

## Project Structure

```
src/
  Main.java          Entry point. Launches GameFrame on the Swing Event Dispatch Thread with SwingUtilities.invokeLater.
  GameFrame.java     Main JFrame window. Sets the title, dark theme, non-resizable layout, and hosts GamePanel.
  GamePanel.java     Core JPanel. Swing Timer game loop, keyboard input, grid/food/snake/obstacle rendering with Graphics2D, HUD, footer instructions, and Start/Paused/Game Over overlays.
  Snake.java         Snake model. LinkedList<Point> body, direction handling (prevents 180-degree reversal), movement, growth, and wall/self/obstacle collision checks.
  Food.java          Food model. Random spawning that never places food on the snake or on obstacles.
  Obstacle.java      Obstacle model. Level-based wall obstacle placement, kept away from the snake body, food, and the snake head.
  SoundManager.java  Retro sound effects synthesized with javax.sound.sampled (AudioFormat / SourceDataLine) for eating, leveling up, and game over. Audio failures are caught safely.
```

## Features

- Smooth grid movement with a Swing `Timer` game loop
- +10 points per food eaten
- Persistent high score saved locally to `highscore.txt` (created in the directory you run the game from)
- Increasing difficulty: every 50 points advances a level, the timer delay decreases (game speeds up), and new slate wall obstacles spawn
- Retro beep sound effects generated in code - no audio files needed
- Modern dark theme (`#181825` background), neon green snake with a distinct head and eyes, red/gold food, and slate obstacles
- Keyboard controls with on-screen instructions

## Controls

| Key | Action |
| --- | --- |
| Arrow Keys or WASD | Move the snake |
| SPACE or ENTER | Start the game / resume when paused / restart on game over |
| P | Pause or resume |
| R | Restart |

## Compile and Run

From the project root directory:

```
javac src/*.java
java -cp src Main
```

On Windows PowerShell the same commands work:

```powershell
javac src/*.java
java -cp src Main
```

The game window opens focused and ready - press SPACE or ENTER to start playing.
