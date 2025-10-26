package htw.berlin.prog2.ha1;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Retro calculator")
class CalculatorTest {

    @Test
    @DisplayName("should display result after adding two positive multi-digit numbers")
    void testPositiveAddition() {
        Calculator calc = new Calculator();

        calc.pressDigitKey(2);
        calc.pressDigitKey(0);
        calc.pressBinaryOperationKey("+");
        calc.pressDigitKey(2);
        calc.pressDigitKey(0);
        calc.pressEqualsKey();

        String expected = "40";
        String actual = calc.readScreen();

        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("should display result after getting the square root of two")
    void testSquareRoot() {
        Calculator calc = new Calculator();

        calc.pressDigitKey(2);
        calc.pressUnaryOperationKey("√");

        String expected = "1.41421356";
        String actual = calc.readScreen();

        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("should display error when dividing by zero")
    void testDivisionByZero() {
        Calculator calc = new Calculator();

        calc.pressDigitKey(7);
        calc.pressBinaryOperationKey("/");
        calc.pressDigitKey(0);
        calc.pressEqualsKey();

        String expected = "Error";
        String actual = calc.readScreen();

        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("should display error when drawing the square root of a negative number")
    void testSquareRootOfNegative() {
        Calculator calc = new Calculator();

        calc.pressDigitKey(7);
        calc.pressNegativeKey();
        calc.pressUnaryOperationKey("√");

        String expected = "Error";
        String actual = calc.readScreen();

        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("should not allow multiple decimal dots")
    void testMultipleDecimalDots() {
        Calculator calc = new Calculator();

        calc.pressDigitKey(1);
        calc.pressDotKey();
        calc.pressDigitKey(7);
        calc.pressDotKey();
        calc.pressDigitKey(8);

        String expected = "1.78";
        String actual = calc.readScreen();

        assertEquals(expected, actual);
    }
    @Test
    void multiDigitNumber() {
        Calculator c = new Calculator();
        c.pressDigitKey(1);
        c.pressDigitKey(2);
        assertEquals("12", c.readScreen());
    }

    @Test
    void doubleEqualsAddsAgain() {
        Calculator c = new Calculator();
        c.pressDigitKey(2);
        c.pressBinaryOperationKey("+");
        c.pressDigitKey(3);
        c.pressEqualsKey();   // 2 + 3 = 5
        c.pressEqualsKey();   // wieder +3 => 8
        assertEquals("8", c.readScreen());
    }


    @Test
    void singleClearOnlyResetsEntry() { // C nur Eingabe zurücksetzen
        Calculator c = new Calculator();
        c.pressDigitKey(2);
        c.pressBinaryOperationKey("+");
        c.pressDigitKey(3);

        c.pressClearKey();
        assertEquals("0", c.readScreen());

        c.pressDigitKey(4);
        c.pressEqualsKey();
        assertEquals("6", c.readScreen());
    }





    //TODO hier weitere Tests erstellen
}

