package com.example.unitconverter;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class UnitConverter {

    public static final String LENGTH = "Length";
    public static final String WEIGHT = "Weight";
    public static final String VOLUME = "Volume";
    public static final String TEMPERATURE = "Temperature";

    public static final List<String> CATEGORIES =
            Collections.unmodifiableList(Arrays.asList(LENGTH, WEIGHT, VOLUME, TEMPERATURE));

    public static final class Unit {
        public final String name;
        public final String symbol;
        public final double factor; 
        Unit(String name, String symbol, double factor) {
            this.name = name;
            this.symbol = symbol;
            this.factor = factor;
        }

        @Override
        public String toString() {
            return name + " (" + symbol + ")";
        }
    }

    private static final Map<String, List<Unit>> UNITS = new LinkedHashMap<>();

    static {
        UNITS.put(LENGTH, Arrays.asList(
                new Unit("Millimetre", "mm", 0.001),
                new Unit("Centimetre", "cm", 0.01),
                new Unit("Metre", "m", 1.0),
                new Unit("Kilometre", "km", 1000.0),
                new Unit("Inch", "in", 0.0254),
                new Unit("Foot", "ft", 0.3048),
                new Unit("Yard", "yd", 0.9144),
                new Unit("Mile", "mi", 1609.344)));
        // Base unit: weights(US customary units  for gram, tonne,, etc.)
        UNITS.put(WEIGHT, Arrays.asList(
                new Unit("Milligram", "mg", 0.000001),
                new Unit("Gram", "g", 0.001),
                new Unit("Kilogram", "kg", 1.0),
                new Unit("Tonne", "t", 1000.0),
                new Unit("Ounce", "oz", 0.028349523125),
                new Unit("Pound", "lb", 0.45359237)));

        // Base unit: litre (US customary units for cup, gallon, etc.)
        UNITS.put(VOLUME, Arrays.asList(
                new Unit("Millilitre", "mL", 0.001),
                new Unit("Litre", "L", 1.0),
                new Unit("Cubic metre", "m³", 1000.0),
                new Unit("Teaspoon (US)", "tsp", 0.00492892159375),
                new Unit("Tablespoon (US)", "tbsp", 0.01478676478125),
                new Unit("Fluid ounce (US)", "fl oz", 0.0295735295625),
                new Unit("Cup (US)", "cup", 0.2365882365),
                new Unit("Gallon (US)", "gal", 3.785411784)));

        // Temperature: factor is unused, conversion is done via Celsius.
        UNITS.put(TEMPERATURE, Arrays.asList(
                new Unit("Celsius", "°C", 1.0),
                new Unit("Fahrenheit", "°F", 1.0),
                new Unit("Kelvin", "K", 1.0)));
    }

    private UnitConverter() {
    }

    /** Units available for a category (in dropdown order). */
    public static List<Unit> getUnits(String category) {
        List<Unit> list = UNITS.get(category);
        if (list == null) {
            return new ArrayList<>();
        }
        return list;
    }

    /** Converts {@code value} from one unit to another within the same category. */
    public static double convert(String category, Unit from, Unit to, double value) {
        if (TEMPERATURE.equals(category)) {
            return convertTemperature(from.symbol, to.symbol, value);
        }
        return value * from.factor / to.factor;
    }

    public static boolean isBelowAbsoluteZero(String category, Unit from, double value) {
        if (!TEMPERATURE.equals(category)) {
            return false;
        }
        return toCelsius(from.symbol, value) < -273.15 - 1e-9;
    }

    private static double toCelsius(String symbol, double value) {
        switch (symbol) {
            case "°F":
                return (value - 32.0) * 5.0 / 9.0;
            case "K":
                return value - 273.15;
            default:
                return value;
        }
    }

    private static double convertTemperature(String fromSymbol, String toSymbol, double value) {
        double celsius = toCelsius(fromSymbol, value);
        switch (toSymbol) {
            case "°F":
                return celsius * 9.0 / 5.0 + 32.0;
            case "K":
                return celsius + 273.15;
            default:
                return celsius;
        }
    }

    public static String format(double value) {
        if (value == 0.0) {
            return "0";
        }
        double abs = Math.abs(value);
        if (abs >= 1e9 || abs < 1e-4) {
            return String.format(java.util.Locale.US, "%.4E", value);
        }
       
        BigDecimal exact = new BigDecimal(value);
        BigDecimal rounded = abs >= 1
                ? exact.setScale(6, RoundingMode.HALF_UP)
                : exact.round(new MathContext(6, RoundingMode.HALF_UP));
        String text = rounded.stripTrailingZeros().toPlainString();
        return text.equals("-0") ? "0" : text;
    }
}
