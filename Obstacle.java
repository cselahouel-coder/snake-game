import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Obstacle {

    private static final int OBSTACLES_PER_LEVEL = 4;
    private static final int MAX_OBSTACLES = 36;

    private final List<Point> obstacles;
    private final Random random;

    public Obstacle() {
        obstacles = new ArrayList<>();
        random = new Random();
    }

    public List<Point> getObstacles() {
        return obstacles;
    }

    public boolean contains(Point point) {
        return obstacles.contains(point);
    }

    public void clear() {
        obstacles.clear();
    }

    public void addForLevel(int level, int cols, int rows, List<Point> snakeBody, Point foodPosition) {
        int target = Math.min(MAX_OBSTACLES, Math.max(0, (level - 1) * OBSTACLES_PER_LEVEL));
        if (obstacles.size() >= target) {
            return;
        }

        Point head = null;
        if (snakeBody != null && !snakeBody.isEmpty()) {
            head = snakeBody.get(0);
        }

        int attempts = 0;
        while (obstacles.size() < target && attempts < 1000) {
            attempts++;
            Point candidate = new Point(random.nextInt(cols), random.nextInt(rows));
            if (obstacles.contains(candidate)) {
                continue;
            }
            if (snakeBody != null && snakeBody.contains(candidate)) {
                continue;
            }
            if (candidate.equals(foodPosition)) {
                continue;
            }
            if (head != null && Math.abs(candidate.x - head.x) + Math.abs(candidate.y - head.y) <= 3) {
                continue;
            }
            obstacles.add(candidate);
        }
    }
}
