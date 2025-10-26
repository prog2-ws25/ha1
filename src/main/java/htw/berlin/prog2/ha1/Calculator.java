package htw.berlin.prog2.ha1;
public class Calculator {

    private String screen = "0";

    private double latestValue;

    private String latestOperation = "";

    /**
     * @return den aktuellen Bildschirminhalt als String
     */
    public String readScreen() {
        return screen;
    }

    public void pressDigitKey(int digit) {
        if (digit > 9 || digit < 0) throw new IllegalArgumentException();

        if (screen.equals("0") || latestValue == Double.parseDouble(screen)) screen = "";

        screen = screen + digit;
    }

    public void pressClearKey() {
        screen = "0";
        latestOperation = "";
        latestValue = 0.0;
    }

    /**
     * Binäre Operation: berechnet bei Bedarf sofort ein Zwischenergebnis.
     */
    public void pressBinaryOperationKey(String operation) {
        if (!latestOperation.isEmpty()) {
            // es gibt schon eine vorherige Operation -> sofort berechnen
            double current = Double.parseDouble(screen);
            double result = switch (latestOperation) {
                case "+" -> latestValue + current;
                case "-" -> latestValue - current;
                case "x" -> latestValue * current;
                case "/" -> {
                    if (current == 0.0) {
                        screen = "Error";
                        yield Double.NaN;
                    }
                    yield latestValue / current;
                }
                default -> throw new IllegalArgumentException();
            };

            if (!screen.equals("Error")) {
                screen = Double.toString(result);
                latestValue = result;

                // Formatierung
                if (screen.endsWith(".0")) screen = screen.substring(0, screen.length() - 2);
                if (screen.contains(".") && screen.length() > 11) {
                    screen = screen.substring(0, 10);
                }
            }
        } else {
            // erste Operation
            latestValue = Double.parseDouble(screen);
        }

        latestOperation = operation;
    }

    public void pressUnaryOperationKey(String operation) {
        latestValue = Double.parseDouble(screen);
        latestOperation = operation;
        var result = switch (operation) {
            case "√" -> Math.sqrt(Double.parseDouble(screen));
            case "%" -> Double.parseDouble(screen) / 100;
            case "1/x" -> {
                double x = Double.parseDouble(screen);
                if (x == 0.0) {
                    screen = "Error";
                    yield Double.NaN;
                }
                yield 1 / x;
            }
            default -> throw new IllegalArgumentException();
        };

        if (!screen.equals("Error")) {
            screen = Double.toString(result);
        }

        if (screen.equals("NaN")) screen = "Error";
        if (screen.endsWith(".0")) screen = screen.substring(0, screen.length() - 2);
        if (screen.contains(".") && screen.length() > 11) screen = screen.substring(0, 10);
    }

    public void pressDotKey() {
        if (!screen.contains(".")) screen = screen + ".";
    }

    public void pressNegativeKey() {
        if (screen.equals("0")) {
            return; // bei 0 nichts ändern
        }
        screen = screen.startsWith("-") ? screen.substring(1) : "-" + screen;
    }

    public void pressEqualsKey() {
        var result = switch (latestOperation) {
            case "+" -> latestValue + Double.parseDouble(screen);
            case "-" -> latestValue - Double.parseDouble(screen);
            case "x" -> latestValue * Double.parseDouble(screen);
            case "/" -> {
                double divisor = Double.parseDouble(screen);
                if (divisor == 0.0) {
                    screen = "Error";
                    yield Double.NaN;
                }
                yield latestValue / divisor;
            }
            default -> throw new IllegalArgumentException();
        };
        if (!screen.equals("Error")) {
            screen = Double.toString(result);
        }
        if (screen.equals("Infinity") || screen.equals("NaN")) screen = "Error";
        if (screen.endsWith(".0")) screen = screen.substring(0, screen.length() - 2);
        if (screen.contains(".") && screen.length() > 11) screen = screen.substring(0, 10);
    }
}