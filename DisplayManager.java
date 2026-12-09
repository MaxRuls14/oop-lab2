import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DisplayManager {
    private final String name;
    private final List<Display> assignedDisplays = new ArrayList<>();
    private final Logger logger;

    public DisplayManager(String name) {
        this(name, new Logger("Manager"));
    }

    public DisplayManager(String name, Logger logger) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Manager name must not be empty");
        }
        this.name = name;
        this.logger = Objects.requireNonNull(logger, "logger");
        logger.trace("Manager " + name + " created");
    }

    public String getName() {
        return name;
    }

    public void assignDisplay(Display display) {
        Objects.requireNonNull(display, "display");
        if (assignedDisplays.contains(display)) {
            logger.warn(display.getModel() + " is already assigned to " + name);
            return;
        }
        assignedDisplays.add(display);
        logger.trace(display.getModel() + " assigned to " + name);
    }

    public List<Display> sharperThan(float ppi) {
        List<Display> new_list = new ArrayList<>();
        for (int i = 0; i < assignedDisplays.size(); i++) {
            if (assignedDisplays.get(i).getPpi() >= ppi) {
                new_list.add(assignedDisplays.get(i));
            }
        }
        return new_list;
    }

    public void assist() {
        if (assignedDisplays.isEmpty()) {
            logger.warn(name + " has no displays to compare");
            return;
        }
        logger.info(name + " assists with " + assignedDisplays.size() + " display(s)");
        for (Display display : assignedDisplays) {
            logger.info(name + " shows " + display.getModel());
        }
        if (assignedDisplays.size() == 1) {
            logger.warn(name + " needs at least two displays for a comparison");
            return;
        }
        for (int i = 0; i < assignedDisplays.size() - 1; i++) {
            assignedDisplays.get(i).compareWithMonitor(assignedDisplays.get(i + 1));
        }
    }

    public Display buyDisplay(Display display) {
        Objects.requireNonNull(display, "display");
        if (!assignedDisplays.remove(display)) {
            throw new IllegalArgumentException(display.getModel() + " is not assigned to " + name);
        }
        logger.info(name + " sold " + display.getModel());
        if (assignedDisplays.isEmpty()) {
            logger.warn(name + " has no displays left after the purchase");
        }
        return display;
    }
}
