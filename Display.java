import java.util.Locale;
import java.util.Objects;

public final class Display {
    private final String model;
    private final int width;
    private final int height;
    private final float ppi;
    private final Logger logger;

    public Display(String model, int width, int height, float ppi) {
        this(model, width, height, ppi, new Logger("Display"));
    }

    public Display(String model, int width, int height, float ppi, Logger logger) {
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("Display model must not be empty");
        }
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Width and height must be positive integers");
        }
        if (!Float.isFinite(ppi) || ppi <= 0) {
            throw new IllegalArgumentException("PPI must be finite and positive");
        }
        this.model = model;
        this.width = width;
        this.height = height;
        this.ppi = ppi;
        this.logger = Objects.requireNonNull(logger, "logger");
        logger.trace(String.format(Locale.ROOT, "Display %s created (%.1f\", %.1f ppi)",
                model, getDiagonalInches(), ppi));
    }

    public String getModel() {
        return model;
    }

    public float getPpi() {
        return ppi;
    }

    public double getDiagonalInches() {
        return Math.hypot(width, height) / ppi;
    }

    public int compareSize(Display other) {
        int result = Double.compare(getDiagonalInches(), other.getDiagonalInches());
        String relation = result > 0 ? "bigger than" : result < 0 ? "smaller than" : "the same size as";
        logger.info(String.format(Locale.ROOT, "%s (%.1f\") is %s %s (%.1f\")",
                model, getDiagonalInches(), relation, other.model, other.getDiagonalInches()));
        return result;
    }

    public int compareSharpness(Display other) {
        int result = Float.compare(ppi, other.ppi);
        String relation = result > 0 ? "sharper than" : result < 0 ? "less sharp than" : "as sharp as";
        logger.info(String.format(Locale.ROOT, "%s (%.1f ppi) is %s %s (%.1f ppi)",
                model, ppi, relation, other.model, other.ppi));
        return result;
    }

    public void compareWithMonitor(Display other) {
        logger.info("Comparing " + model + " vs " + other.model);
        int size = compareSize(other);
        int sharpness = compareSharpness(other);
        if (size == 0 && sharpness == 0) {
            logger.info("Verdict: " + model + " and " + other.model + " have equal size and sharpness");
        } else if (size >= 0 && sharpness >= 0) {
            logger.info("Verdict: " + model + " is at least as large and sharp as " + other.model);
        } else if (size <= 0 && sharpness <= 0) {
            logger.info("Verdict: " + other.model + " is at least as large and sharp as " + model);
        } else {
            logger.info("Verdict: a tradeoff - " + (size > 0 ? model : other.model)
                    + " is bigger, while " + (sharpness > 0 ? model : other.model) + " is sharper");
        }
    }
}
