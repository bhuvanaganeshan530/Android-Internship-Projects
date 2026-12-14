package com.example.unitconverter;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerCategory;
    private Spinner spinnerFrom;
    private Spinner spinnerTo;
    private EditText editValue;
    private Button buttonConvert;
    private TextView textResult;
    private List<UnitConverter.Unit> currentUnits;
   
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerFrom = findViewById(R.id.spinnerFrom);
        spinnerTo = findViewById(R.id.spinnerTo);
        editValue = findViewById(R.id.editValue);
        buttonConvert = findViewById(R.id.buttonConvert);
        textResult = findViewById(R.id.textResult);

        setupCategorySpinner();

        buttonConvert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performConversion();
            }
        });
    }

    private void setupCategorySpinner() {
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, UnitConverter.CATEGORIES);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadUnitsForCategory(UnitConverter.CATEGORIES.get(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });
    }

    private void loadUnitsForCategory(String category) {
        currentUnits = UnitConverter.getUnits(category);

        ArrayAdapter<UnitConverter.Unit> unitAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, currentUnits);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerFrom.setAdapter(unitAdapter);
        spinnerTo.setAdapter(unitAdapter);

        spinnerFrom.setSelection(0);
        spinnerTo.setSelection(currentUnits.size() > 1 ? 1 : 0);

        textResult.setText(R.string.result_placeholder);
    }

    private void performConversion() {
        String input = editValue.getText().toString().trim();

        if (TextUtils.isEmpty(input)) {
            Toast.makeText(this, R.string.error_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        double value;
        try {
            value = Double.parseDouble(input);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.error_not_number, Toast.LENGTH_SHORT).show();
            return;
        }
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            Toast.makeText(this, R.string.error_not_number, Toast.LENGTH_SHORT).show();
            return;
        }

        String category = (String) spinnerCategory.getSelectedItem();
        UnitConverter.Unit from = (UnitConverter.Unit) spinnerFrom.getSelectedItem();
        UnitConverter.Unit to = (UnitConverter.Unit) spinnerTo.getSelectedItem();

        if (UnitConverter.isBelowAbsoluteZero(category, from, value)) {
            Toast.makeText(this, R.string.error_absolute_zero, Toast.LENGTH_SHORT).show();
            return;
        }

        double result = UnitConverter.convert(category, from, to, value);

        String text = UnitConverter.format(value) + " " + from.symbol
                + " = " + UnitConverter.format(result) + " " + to.symbol;
        textResult.setText(text);
    }
}
