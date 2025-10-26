package htw.berlin.prog2.ha1;

/**
 * Eine Klasse, die das Verhalten des Online Taschenrechners imitiert, welcher auf
 * https://www.online-calculator.com/ aufgerufen werden kann (ohne die Memory-Funktionen)
 * und dessen Bildschirm bis zu zehn Ziffern plus einem Dezimaltrennzeichen darstellen kann.
 * Enthält mit Absicht noch diverse Bugs oder unvollständige Funktionen.
 */
public class Calculator {

    private String screen = "0";
    private double latestValue;
    private String latestOperation = "";
    private String lastBinaryOp = "";
    private double lastRightOperand = 0.0;
    private boolean equalsJustPressed = false;
    private boolean clearedOnce = false; // neu: Status für CE/C
    private boolean rightOperandStarted = false; // neu: markiert, dass der rechte Operand direkt nach Operation eingegeben wurde


    /**
     * @return den aktuellen Bildschirminhalt als String
     */
    public String readScreen() {
        return screen;
    }

    /**
     * Empfängt den Wert einer gedrückten Zifferntaste. Da man nur eine Taste auf einmal
     * drücken kann muss der Wert positiv und einstellig sein und zwischen 0 und 9 liegen.
     * Führt in jedem Fall dazu, dass die gerade gedrückte Ziffer auf dem Bildschirm angezeigt
     * oder rechts an die zuvor gedrückte Ziffer angehängt angezeigt wird.
     * @param digit Die Ziffer, deren Taste gedrückt wurde
     */
    public void pressDigitKey(int digit) {
        // Bei jeder Eingabe den CE-Status zurücksetzen
        clearedOnce = false;

        if(digit > 9 || digit < 0) throw new IllegalArgumentException();

        // Wenn der Bildschirm "0" ist oder wir gerade das neu gesetzte latestValue anzeigen,
        // dann beginnt die Eingabe des rechten Operanden (nach einer binären Operation)
        if(screen.equals("0") || latestValue == Double.parseDouble(screen)) {
            // Markiere, ob diese Eingabe wirklich die rechte Operanden-Eingabe nach einer Operation ist
            rightOperandStarted = (latestValue == Double.parseDouble(screen));
            screen = "";
        } else {
            rightOperandStarted = false;
        }

        screen = screen + digit;
    }

    /**
     * Empfängt den Befehl der C- bzw. CE-Taste (Clear bzw. Clear Entry).
     * Einmaliges Drücken der Taste löscht die zuvor eingegebenen Ziffern auf dem Bildschirm
     * so dass "0" angezeigt wird, jedoch ohne zuvor zwischengespeicherte Werte zu löschen.
     * Wird daraufhin noch einmal die Taste gedrückt, dann werden auch zwischengespeicherte
     * Werte sowie der aktuelle Operationsmodus zurückgesetzt, so dass der Rechner wieder
     * im Ursprungszustand ist.
     */
    public void pressClearKey() {
        if (!clearedOnce && !"0".equals(screen)) { // erste Stufe: nur Entry
            screen = "0";
            clearedOnce = true;
            // Wenn CE gedrückt wurde, dann ist die Eingabe des rechten Operanden nicht mehr "frisch"
            rightOperandStarted = false;
            return;
        }
        // zweite Stufe: alles zurück
        screen = "0";
        latestOperation = "";
        latestValue = 0.0;
        lastBinaryOp = "";
        lastRightOperand = 0.0;
        equalsJustPressed = false;
        clearedOnce = false;
        rightOperandStarted = false;
    }

    /**
     * Empfängt den Wert einer gedrückten binären Operationstaste, also eine der vier Operationen
     * Addition, Substraktion, Division, oder Multiplikation, welche zwei Operanden benötigen.
     * Beim ersten Drücken der Taste wird der Bildschirminhalt nicht verändert, sondern nur der
     * Rechner in den passenden Operationsmodus versetzt.
     * Beim zweiten Drücken nach Eingabe einer weiteren Zahl wird direkt des aktuelle Zwischenergebnis
     * auf dem Bildschirm angezeigt. Falls hierbei eine Division durch Null auftritt, wird "Error" angezeigt.
     * @param operation "+" für Addition, "-" für Substraktion, "x" für Multiplikation, "/" für Division
     */
    public void pressBinaryOperationKey(String operation)  {
        // Bei jeder Eingabe den CE-Status zurücksetzen
        clearedOnce = false;

        equalsJustPressed = false;
        latestValue = Double.parseDouble(screen);
        latestOperation = operation;
        // nach dem Drücken einer Operation wird der rechte Operand neu eingegeben
        rightOperandStarted = false;
    }

    /**
     * Empfängt den Wert einer gedrückten unären Operationstaste, also eine der drei Operationen
     * Quadratwurzel, Prozent, Inversion, welche nur einen Operanden benötigen.
     * Beim Drücken der Taste wird direkt die Operation auf den aktuellen Zahlenwert angewendet und
     * der Bildschirminhalt mit dem Ergebnis aktualisiert.
     * @param operation "√" für Quadratwurzel, "%" für Prozent, "1/x" für Inversion
     */
    public void pressUnaryOperationKey(String operation) {
        // Bei jeder Eingabe den CE-Status zurücksetzen
        clearedOnce = false;

        latestValue = Double.parseDouble(screen);
        latestOperation = operation;
        var result = switch(operation) {
            case "√" -> Math.sqrt(Double.parseDouble(screen));
            case "%" -> Double.parseDouble(screen) / 100;
            case "1/x" -> 1 / Double.parseDouble(screen);
            default -> throw new IllegalArgumentException();
        };
        screen = Double.toString(result);
        if(screen.equals("NaN")) screen = "Error";
        if(screen.contains(".") && screen.length() > 11) screen = screen.substring(0, 10);

    }

    /**
     * Empfängt den Befehl der gedrückten Dezimaltrennzeichentaste, im Englischen üblicherweise "."
     * Fügt beim ersten Mal Drücken dem aktuellen Bildschirminhalt das Trennzeichen auf der rechten
     * Seite hinzu und aktualisiert den Bildschirm. Daraufhin eingegebene Zahlen werden rechts vom
     * Trennzeichen angegeben und daher als Dezimalziffern interpretiert.
     * Beim zweimaligem Drücken, oder wenn bereits ein Trennzeichen angezeigt wird, passiert nichts.
     */
    public void pressDotKey() {
        // Bei jeder Eingabe den CE-Status zurücksetzen
        clearedOnce = false;

        if(!screen.contains(".")) screen = screen + ".";
    }

    /**
     * Empfängt den Befehl der gedrückten Vorzeichenumkehrstaste ("+/-").
     * Zeigt der Bildschirm einen positiven Wert an, so wird ein "-" links angehängt, der Bildschirm
     * aktualisiert und die Inhalt fortan als negativ interpretiert.
     * Zeigt der Bildschirm bereits einen negativen Wert mit führendem Minus an, dann wird dieses
     * entfernt und der Inhalt fortan als positiv interpretiert.
     */
    public void pressNegativeKey() {
        // Bei jeder Eingabe den CE-Status zurücksetzen
        clearedOnce = false;

        screen = screen.startsWith("-") ? screen.substring(1) : "-" + screen;
    }

    /**
     * Empfängt den Befehl der gedrückten "="-Taste.
     * Wurde zuvor keine Operationstaste gedrückt, passiert nichts.
     * Wurde zuvor eine binäre Operationstaste gedrückt und zwei Operanden eingegeben, wird das
     * Ergebnis der Operation angezeigt. Falls hierbei eine Division durch Null auftritt, wird "Error" angezeigt.
     * Wird die Taste weitere Male gedrückt (ohne andere Tasten dazwischen), so wird die letzte
     * Operation (ggf. inklusive letztem Operand) erneut auf den aktuellen Bildschirminhalt angewandt
     * und das Ergebnis direkt angezeigt.
     */
    public void pressEqualKey() {
        // keine Operation -> nichts tun
        if (latestOperation == null || latestOperation.isEmpty()) return;

        // nur binäre Ops unterstützen
        boolean isBinary = latestOperation.equals("+")
                || latestOperation.equals("-")
                || latestOperation.equals("x")
                || latestOperation.equals("/");
        if (!isBinary) return;

        try {
            double result;

            if (!equalsJustPressed) {
                // erstes "=": left = latestValue, right = screen
                double left  = latestValue;
                double right = Double.parseDouble(screen);

                result = switch (latestOperation) {
                    case "+" -> left + right;
                    case "-" -> left - right;
                    case "x" -> left * right;
                    case "/" -> (right == 0) ? Double.NaN : left / right;
                    default -> left; // sollte nicht passieren
                };

                // für Wiederholung merken
                lastBinaryOp = latestOperation;
                lastRightOperand = right;
                equalsJustPressed = true;

            } else {
                // wiederholtes "=": current <op> lastRightOperand
                double current = Double.parseDouble(screen);

                result = switch (lastBinaryOp) {
                    case "+" -> current + lastRightOperand;
                    case "-" -> current - lastRightOperand;
                    case "x" -> current * lastRightOperand;
                    case "/" -> (lastRightOperand == 0) ? Double.NaN : current / lastRightOperand;
                    default -> current;
                };
            }

            if (Double.isNaN(result) || Double.isInfinite(result)) {
                screen = "Error";
                return;
            }

            screen = Double.toString(result);
            if (screen.endsWith(".0")) screen = screen.substring(0, screen.length() - 2);
            if (screen.contains(".") && screen.length() > 11) screen = screen.substring(0, 10);

            latestValue = result;

        } catch (NumberFormatException ex) {
            screen = "Error";
        }
    }


    // Backwards-compatible wrapper: some tests call pressEqualsKey()
    public void pressEqualsKey() {
        pressEqualKey();
    }

}
