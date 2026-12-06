
package com.example.myweightjourney_savannahpierce;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Automated unit tests for WeightValidator.
 *
 * Developer: Savannah Pierce
 * Course: CS 499 - Computer Science Capstone
 * Category: Software Design and Engineering
 *
 * Tests valid inputs, boundary conditions, invalid inputs,
 * and special numeric values.
 */
public class WeightValidatorTest {

    // Valid input tests

    @Test
    public void validWholeNumber_isAccepted() {
        assertNull(WeightValidator.validateWeight("180"));
    }

    @Test
    public void validDecimal_isAccepted() {
        assertNull(WeightValidator.validateWeight("180.5"));
    }

    @Test
    public void surroundingWhitespace_isAccepted() {
        assertNull(WeightValidator.validateWeight(" 180 "));
    }

    @Test
    public void maximumAllowedWeight_isAccepted() {
        assertNull(WeightValidator.validateWeight("1500"));
    }

    @Test
    public void smallPositiveWeight_isAccepted() {
        assertNull(WeightValidator.validateWeight("0.01"));
    }

    // Boundary condition tests

    @Test
    public void aboveMaximumWeight_isRejected() {
        assertEquals(
                "Please enter a weight of 1500 lbs or less.",
                WeightValidator.validateWeight("1500.01")
        );
    }

    @Test
    public void zeroWeight_isRejected() {
        assertEquals(
                "Weight must be greater than zero.",
                WeightValidator.validateWeight("0")
        );
    }

    @Test
    public void negativeWeight_isRejected() {
        assertEquals(
                "Weight must be greater than zero.",
                WeightValidator.validateWeight("-50")
        );
    }

    // Missing input tests

    @Test
    public void emptyInput_isRejected() {
        assertEquals(
                "Please enter a weight.",
                WeightValidator.validateWeight("")
        );
    }

    @Test
    public void whitespaceOnly_isRejected() {
        assertEquals(
                "Please enter a weight.",
                WeightValidator.validateWeight("   ")
        );
    }

    @Test
    public void nullInput_isRejected() {
        assertEquals(
                "Please enter a weight.",
                WeightValidator.validateWeight(null)
        );
    }

    // Invalid numeric format tests

    @Test
    public void alphabeticalInput_isRejected() {
        assertEquals(
                "Please enter a valid number for weight.",
                WeightValidator.validateWeight("abc")
        );
    }

    @Test
    public void malformedDecimal_isRejected() {
        assertEquals(
                "Please enter a valid number for weight.",
                WeightValidator.validateWeight("180.5.2")
        );
    }

    // Special numeric value tests

    @Test
    public void notANumber_isRejected() {
        assertEquals(
                "Please enter a finite weight.",
                WeightValidator.validateWeight("NaN")
        );
    }

    @Test
    public void positiveInfinity_isRejected() {
        assertEquals(
                "Please enter a finite weight.",
                WeightValidator.validateWeight("Infinity")
        );
    }

    @Test
    public void negativeInfinity_isRejected() {
        assertEquals(
                "Please enter a finite weight.",
                WeightValidator.validateWeight("-Infinity")
        );
    }
}
