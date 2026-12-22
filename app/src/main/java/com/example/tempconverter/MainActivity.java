package com.example.tempconverter;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // 1. UI COMPONENTS

    private EditText etTemperature;
    private RadioGroup rgUnits;
    private Switch switchLive;
    private Button btnConvert;

    private TextView tvInputUnit;
    private TextView tvCelsius;
    private TextView tvFahrenheit;
    private TextView tvKelvin;

    private TextView tvCelsiusValue;
    private TextView tvFahrenheitValue;
    private TextView tvKelvinValue;

    private TextView tvError;

    private View rowCelsius;
    private View rowFahrenheit;
    private View rowKelvin;

    private DecimalFormat decimalFormat;


    // 2. INITIALIZE APPLICATION

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        initializeFormatting();

        updateSelectedUnitUI(
                rgUnits.getCheckedRadioButtonId()
        );

        // Set button visibility based on Live Conversion
        updateConvertButtonVisibility(
                switchLive.isChecked()
        );

        setupListeners();
    }


    // 3. CONNECT XML COMPONENTS

    private void initializeViews() {

        etTemperature = findViewById(R.id.etTemperature);
        rgUnits = findViewById(R.id.rgUnits);
        switchLive = findViewById(R.id.switchLive);
        btnConvert = findViewById(R.id.btnConvert);

        tvInputUnit = findViewById(R.id.tvInputUnit);

        tvCelsius = findViewById(R.id.tvCelsius);
        tvFahrenheit = findViewById(R.id.tvFahrenheit);
        tvKelvin = findViewById(R.id.tvKelvin);

        tvCelsiusValue = findViewById(R.id.tvCelsiusValue);
        tvFahrenheitValue = findViewById(R.id.tvFahrenheitValue);
        tvKelvinValue = findViewById(R.id.tvKelvinValue);

        rowCelsius = findViewById(R.id.rowCelsius);
        rowFahrenheit = findViewById(R.id.rowFahrenheit);
        rowKelvin = findViewById(R.id.rowKelvin);

        tvError = findViewById(R.id.tvError);
    }


    // 4. DECIMAL FORMATTING

    private void initializeFormatting() {

        DecimalFormatSymbols symbols =
                new DecimalFormatSymbols(Locale.US);

        decimalFormat = new DecimalFormat("0.00", symbols);
    }


    // 5. UPDATE SELECTED UNIT UI

    private void updateSelectedUnitUI(int selectedUnit) {

        if (selectedUnit == R.id.rbCelsius) {

            tvInputUnit.setText("°C");

            rowCelsius.setVisibility(View.GONE);
            rowFahrenheit.setVisibility(View.VISIBLE);
            rowKelvin.setVisibility(View.VISIBLE);

        } else if (selectedUnit == R.id.rbFahrenheit) {

            tvInputUnit.setText("°F");

            rowFahrenheit.setVisibility(View.GONE);
            rowCelsius.setVisibility(View.VISIBLE);
            rowKelvin.setVisibility(View.VISIBLE);

        } else if (selectedUnit == R.id.rbKelvin) {

            tvInputUnit.setText("K");

            rowKelvin.setVisibility(View.GONE);
            rowCelsius.setVisibility(View.VISIBLE);
            rowFahrenheit.setVisibility(View.VISIBLE);
        }
    }


    // 6. LIVE CONVERSION BUTTON VISIBILITY

    private void updateConvertButtonVisibility(boolean liveEnabled) {

        if (liveEnabled) {

            btnConvert.setVisibility(View.GONE);

        } else {

            btnConvert.setVisibility(View.VISIBLE);
        }
    }


    // 7. EVENT LISTENERS

    private void setupListeners() {

        // TextWatcher

        etTemperature.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {

                if (switchLive.isChecked()) {
                    convertTemperature();
                }
            }
        });


        // RadioGroup listener

        rgUnits.setOnCheckedChangeListener((group, checkedId) -> {

            updateSelectedUnitUI(checkedId);

            if (switchLive.isChecked()) {
                convertTemperature();
            }
        });


        // Switch listener

        switchLive.setOnCheckedChangeListener(
                (CompoundButton buttonView, boolean isChecked) -> {

                    updateConvertButtonVisibility(isChecked);

                    if (isChecked) {

                        convertTemperature();

                    } else {

                        clearError();
                    }
                }
        );


        // Manual conversion button

        btnConvert.setOnClickListener(v -> {
            convertTemperature();
        });
    }


    // 8. MAIN CONVERSION METHOD

    private void convertTemperature() {

        String input = etTemperature.getText()
                .toString()
                .trim();


        // Empty input validation

        if (input.isEmpty()) {

            showError("Please enter a temperature.");
            clearResults();
            return;
        }


        // Number validation

        double value;

        try {

            value = Double.parseDouble(input);

            if (Double.isNaN(value) ||
                    Double.isInfinite(value)) {

                showError("Please enter a valid number.");
                clearResults();
                return;
            }

        } catch (NumberFormatException e) {

            showError("Invalid temperature value.");
            clearResults();
            return;
        }


        // Source unit

        int selectedUnit = rgUnits.getCheckedRadioButtonId();

        double celsius;
        double fahrenheit;
        double kelvin;


        // 9. CELSIUS CONVERSION

        if (selectedUnit == R.id.rbCelsius) {

            celsius = value;

            if (celsius < -273.15) {

                showError(
                        "Celsius cannot be below -273.15 °C."
                );

                clearResults();
                return;
            }

            fahrenheit = (celsius * 9.0 / 5.0) + 32;

            kelvin = celsius + 273.15;
        }


        // 10. FAHRENHEIT CONVERSION

        else if (selectedUnit == R.id.rbFahrenheit) {

            fahrenheit = value;

            if (fahrenheit < -459.67) {

                showError(
                        "Fahrenheit cannot be below -459.67 °F."
                );

                clearResults();
                return;
            }

            celsius = (fahrenheit - 32) * 5.0 / 9.0;

            kelvin = celsius + 273.15;
        }


        // 11. KELVIN CONVERSION

        else if (selectedUnit == R.id.rbKelvin) {

            kelvin = value;

            if (kelvin < 0) {

                showError("Kelvin cannot be below 0 K.");

                clearResults();
                return;
            }

            celsius = kelvin - 273.15;

            fahrenheit = (celsius * 9.0 / 5.0) + 32;
        }

        else {

            showError("Please select a temperature unit.");

            clearResults();
            return;
        }


        // 12. DISPLAY RESULTS

        clearError();

        tvCelsiusValue.setText(
                decimalFormat.format(celsius) + " °C"
        );

        tvFahrenheitValue.setText(
                decimalFormat.format(fahrenheit) + " °F"
        );

        tvKelvinValue.setText(
                decimalFormat.format(kelvin) + " K"
        );
    }


    // 13. ERROR HANDLING

    private void showError(String message) {

        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }


    private void clearError() {

        tvError.setText("");
        tvError.setVisibility(View.GONE);
    }


    // 14. CLEAR RESULTS

    private void clearResults() {

        tvCelsiusValue.setText("-- °C");

        tvFahrenheitValue.setText("-- °F");

        tvKelvinValue.setText("-- K");
    }
}
