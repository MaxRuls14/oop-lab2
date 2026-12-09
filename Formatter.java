import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/** Builds a log line without printing it. */
public class Formatter {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final List<String> RANDOM_MESSAGES = List.of(
            "Operation failed",
            "Something went wrong",
            "Invalid input detected");

    private String template;

    public Formatter() {
        this("[%t] [%l] %n: %m");
    }

    public Formatter(String template) {
        setFormat(template);
    }

    public void setFormat(String template) {
        this.template = Objects.requireNonNull(template, "template");
    }

    public String format(LogLevel level, String loggerName, String message) {
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(loggerName, "loggerName");
        Objects.requireNonNull(message, "message");

        StringBuilder line = new StringBuilder(template.length() + message.length());
        for (int index = 0; index < template.length(); index++) {
            char current = template.charAt(index);
            if (current == '%' && index + 1 < template.length()) {
                String value = replacementFor(template.charAt(index + 1), level, loggerName, message);
                if (value != null) {
                    line.append(value);
                    index++;
                    continue;
                }
            }
            line.append(current);
        }
        return line.toString();
    }

    private String replacementFor(char token, LogLevel level, String loggerName, String message) {
        switch (token) {
            case 't':
                return LocalTime.now().format(TIME_FORMAT);
            case 'l':
                return level.name();
            case 'n':
                return loggerName;
            case 'm':
                return message;
            case 'r':
                return RANDOM_MESSAGES.get(ThreadLocalRandom.current().nextInt(RANDOM_MESSAGES.size()));
            default:
                return null;
        }
    }
}
