import java.awt.Point;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Food {

    private final Random random;
    private Point position;

    public Food() {
        random = new Random();
    }

    public Point getPosition() {
        return position == null ? null : new Point(position);
    }

    public boolean isAt(Point point) {
        return position != null && position.equals(point);
    }

    public void spawn(int cols, int rows, List<Point> snakeBody, List<Point> obstacles) {
        Set<Point> occupied = new HashSet<>();
        if (snakeBody != null) {
            occupied.addAll(snakeBody);
        }
        if (obstacles != null) {
            occupied.addAll(obstacles);
        }

        for (int attempt = 0; attempt < 1000; attempt++) {
            Point candidate = new Point(random.nextInt(cols), random.nextInt(rows));
            if (!occupied.contains(candidate)) {
                position = candidate;
                return;
            }
        }

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Point candidate = new Point(col, row);
                if (!occupied.contains(candidate)) {
                    position = candidate;
                    return;
                }
            }
        }

        position = null;
    }
}
