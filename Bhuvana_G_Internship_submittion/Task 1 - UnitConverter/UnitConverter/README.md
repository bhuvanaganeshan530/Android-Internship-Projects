# Unit Converter (Android, Java + XML)

Converts values between units in four categories: **Length, Weight, Volume, Temperature**.

## How to run
1. Unzip, then in Android Studio choose **File > Open** and select the `UnitConverter` folder.
2. Let Gradle sync finish (it downloads Gradle 8.7 and the Android Gradle Plugin on first run; needs internet).
3. Pick an emulator or a USB-connected phone and press **Run**.

Requires a recent Android Studio (Koala or newer) and JDK 17 (bundled with Android Studio).

## Feature checklist
| Requirement | Where |
|---|---|
| Numeric input field | `EditText` `editValue` in `activity_main.xml` (`numberDecimal\|numberSigned`) |
| Source-unit Spinner | `spinnerFrom` |
| Target-unit Spinner | `spinnerTo` |
| Convert button | `buttonConvert` -> `MainActivity.performConversion()` |
| Result TextView with unit label | `textResult`, e.g. `100 cm = 39.3701 in` |
| 3+ categories | Length, Weight, Volume, Temperature (`UnitConverter.java`) |
| Toast validation | empty input and non-numeric input in `performConversion()` |
| Category selector resets unit spinners | `loadUnitsForCategory()` |

## Project layout
- `UnitConverter.java` – all conversion data and formulas (no Android code, easy to test)
- `MainActivity.java` – UI wiring, validation, Toasts
- `res/layout/activity_main.xml` – screen layout
- `res/values/` – strings, colours, theme

## Conversion approach
Length, Weight and Volume convert through a base unit (metre, kilogram, litre):
`result = value x fromFactor / toFactor`. Temperature goes through Celsius using the
standard formulas (F = C x 9/5 + 32, K = C + 273.15).
