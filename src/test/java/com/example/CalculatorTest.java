package com.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CalculatorTest {

    @Test
    void testAddition() {
        assertEquals(30, Calculator.add(20, 10));
    }

    @Test
    void testSubtraction() {
        assertEquals(10, Calculator.subtract(20, 10));
    }

    @Test
    void testMultiplication() {
        assertEquals(200, Calculator.multiply(20, 10));
    }

    @Test
    void testDivision() {
        assertEquals(2.0, Calculator.divide(20, 10));
    }

    @Test
    void testDivisionByZero() {
        assertThrows(ArithmeticException.class,
            () -> Calculator.divide(20, 0));
    }
}