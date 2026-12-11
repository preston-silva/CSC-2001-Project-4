import processing.core.PImage;
import java.util.ArrayList;
import java.util.Random;
import java.util.List;

public class Snowman extends Movable {
    public static final String SNOWMAN_KEY = "snowman";
    public static final int SNOWMAN_ACTION_PERIOD = 0;
    public static final int SNOWMAN_ANIMATION_PERIOD = 1;
    public static final int SNOWMAN_LIMIT = 2;
    public static final int SNOWMAN_NUM_PROPERTIES = 3;
    private final int resourceLimit;
    private final Random random = new Random();

    public Snowman(String id, Point position, List<PImage> images, double actionPeriod,
                   double animationPeriod, int resourceLimit) {
        super(id, position, images, actionPeriod, animationPeriod);
        this.resourceLimit = resourceLimit;
    }

    public int getResourceLimit() {
        return this.resourceLimit;
    }

    /**
     * Dudes can move to any unoccupied point or points occupied by stumps.
     */
    @Override
    public boolean isInvalidMove(WorldModel world, Point destination) {
        return !world.withinBounds(destination)
                || (world.isOccupied(destination)
                && !(world.getOccupancyCell(destination) instanceof Obstacle));
    }

    //Chooses a random valid tile one step up, down, left, or right and returns the current position if no valid step is available
    private Point chooseRandomStep(WorldModel world, Point position) {
        List<Point> neighbors = List.of(
                new Point(position.x - 1, position.y),
                new Point(position.x + 1, position.y),
                new Point(position.x, position.y - 1),
                new Point(position.x, position.y + 1)
        );

        List<Point> validSteps = new ArrayList<>();
        for (Point neighbor : neighbors) {
            if (!isInvalidMove(world, neighbor)) {
                validSteps.add(neighbor);
            }
        }

        if (validSteps.isEmpty()) {
            return position;
        }

        return validSteps.get(random.nextInt(validSteps.size()));
    }

    //Attempts one random step and leaves snow on the tile just left and plans the next move even if the Snowman stays in place
    @Override
    public void executeActivity(WorldModel world, ImageStore imageStore,
                                EventScheduler scheduler) {
        Point oldPosition = getPosition();
        Point nextPosition = chooseRandomStep(world, oldPosition);

        if (!oldPosition.equals(nextPosition)) {
            world.moveEntity(scheduler, this, nextPosition);

            Background snow = new Background("snow", imageStore.getImageList("snow"));
            world.setBackgroundCell(oldPosition, snow);
        }

        scheduler.scheduleEvent(
                this,
                new Activity(this, world, imageStore),
                getActionPeriod()
        );
    }
    /**
     * The default movement of the Dude assumes we haven't yet reached the target.
     * Each subclass will specify behaviours for when we reach the target.
     */
    public boolean moveTo(WorldModel world, Entity target, EventScheduler scheduler) {
        Point nextPos = this.nextPosition(world, target.getPosition());

        if (!this.getPosition().equals(nextPos)) {
            world.moveEntity(scheduler, this, nextPos);
        }
        return false;
    }

}
