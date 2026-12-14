import java.awt.Point;
import java.util.LinkedList;
import java.util.List;

public class Snake {

    public enum Direction {
        UP(0, -1),
        DOWN(0, 1),
        LEFT(-1, 0),
        RIGHT(1, 0);

        private final int dx;
        private final int dy;

        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }

        public int getDx() {
            return dx;
        }

        public int getDy() {
            return dy;
        }

        public boolean isOpposite(Direction other) {
            return dx == -other.dx && dy == -other.dy;
        }
    }

    private final LinkedList<Point> body;
    private final int startCol;
    private final int startRow;
    private Direction direction;
    private Direction pendingDirection;

    public Snake(int cols, int rows) {
        body = new LinkedList<>();
        startCol = cols / 2;
        startRow = rows / 2;
        reset();
    }

    public void reset() {
        body.clear();
        body.add(new Point(startCol, startRow));
        body.add(new Point(startCol - 1, startRow));
        body.add(new Point(startCol - 2, startRow));
        direction = Direction.RIGHT;
        pendingDirection = Direction.RIGHT;
    }

    public List<Point> getBody() {
        return body;
    }

    public Point getHead() {
        return new Point(body.getFirst());
    }

    public Direction getDirection() {
        return direction;
    }

    public int getLength() {
        return body.size();
    }

    public void changeDirection(Direction newDirection) {
        if (newDirection == null || newDirection == pendingDirection) {
            return;
        }
        if (newDirection.isOpposite(pendingDirection)) {
            return;
        }
        pendingDirection = newDirection;
    }

    public Point getNextHead() {
        Point head = body.getFirst();
        return new Point(head.x + pendingDirection.getDx(), head.y + pendingDirection.getDy());
    }

    public void move(boolean grow) {
        direction = pendingDirection;
        body.addFirst(new Point(body.getFirst().x + direction.getDx(), body.getFirst().y + direction.getDy()));
        if (!grow) {
            body.removeLast();
        }
    }

    public boolean collidesWithWall(int cols, int rows) {
        Point head = body.getFirst();
        return head.x < 0 || head.x >= cols || head.y < 0 || head.y >= rows;
    }

    public boolean collidesWithSelf() {
        Point head = body.getFirst();
        for (int i = 1; i < body.size(); i++) {
            if (head.equals(body.get(i))) {
                return true;
            }
        }
        return false;
    }

    public boolean collidesWithObstacle(List<Point> obstacles) {
        return obstacles != null && obstacles.contains(body.getFirst());
    }
}
