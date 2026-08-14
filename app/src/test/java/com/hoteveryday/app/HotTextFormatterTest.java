package com.hoteveryday.app;

import static org.junit.Assert.assertEquals;

import com.hoteveryday.app.ui.HotTextFormatter;

import org.junit.Test;

public class HotTextFormatterTest {
    @Test
    public void analyzesLargeHeatValue() {
        HotTextFormatter.HeatAmount amount = HotTextFormatter.analyzeHeat("4054409");
        assertEquals(HotTextFormatter.HeatKind.TEN_THOUSAND, amount.getKind());
        assertEquals(405.4409d, amount.getCompactValue(), 0.0001d);
    }

    @Test
    public void keepsNonNumericHeatText() {
        HotTextFormatter.HeatAmount amount = HotTextFormatter.analyzeHeat("热度飙升");
        assertEquals(HotTextFormatter.HeatKind.TEXT, amount.getKind());
        assertEquals("热度飙升", amount.getText());
    }

    @Test
    public void treatsMissingHeatAsRising() {
        HotTextFormatter.HeatAmount amount = HotTextFormatter.analyzeHeat("");
        assertEquals(HotTextFormatter.HeatKind.RISING, amount.getKind());
    }
}

