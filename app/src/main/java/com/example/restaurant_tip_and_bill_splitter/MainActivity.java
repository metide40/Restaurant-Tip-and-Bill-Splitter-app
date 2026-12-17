package com.example.restaurant_tip_and_bill_splitter;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etBillAmount;
    private SeekBar seekBarTip;
    private RadioGroup rgPeople;
    private Button btnCalculate;

    private TextView tvTipPercent;
    private TextView tvTipAmount;
    private TextView tvTotalBill;
    private TextView tvPerPerson;
    private TextView tvError;

    // State updated live by the listeners, then used when Calculate is pressed
    private int tipPercent = 0;
    private int numberOfPeople = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Link widgets to their XML ids
        etBillAmount = findViewById(R.id.etBillAmount);
        seekBarTip = findViewById(R.id.seekBarTip);
        rgPeople = findViewById(R.id.rgPeople);
        btnCalculate = findViewById(R.id.btnCalculate);

        tvTipPercent = findViewById(R.id.tvTipPercent);
        tvTipAmount = findViewById(R.id.tvTipAmount);
        tvTotalBill = findViewById(R.id.tvTotalBill);
        tvPerPerson = findViewById(R.id.tvPerPerson);
        tvError = findViewById(R.id.tvError);

        // --- SeekBar.OnSeekBarChangeListener: tip percentage, 0-30% ---
        seekBarTip.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tipPercent = progress;
                tvTipPercent.setText(String.format(Locale.US, "Tip: %d%%", tipPercent));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // not needed
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // not needed
            }
        });

        // --- RadioGroup.OnCheckedChangeListener: number of people, 1-4 ---
        rgPeople.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.rb1) {
                    numberOfPeople = 1;
                } else if (checkedId == R.id.rb2) {
                    numberOfPeople = 2;
                } else if (checkedId == R.id.rb3) {
                    numberOfPeople = 3;
                } else if (checkedId == R.id.rb4) {
                    numberOfPeople = 4;
                } else {
                    numberOfPeople = 0;
                }
            }
        });

        // --- Button click triggers the calculation ---
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculate();
            }
        });
    }

    private void calculate() {
        String billText = etBillAmount.getText().toString().trim();

        // Validation: empty
        if (billText.isEmpty()) {
            showError("Please enter the bill amount.");
            return;
        }

        // Validation: non-numeric
        double billAmount;
        try {
            billAmount = Double.parseDouble(billText);
        } catch (NumberFormatException e) {
            showError("Bill amount must be a valid number.");
            return;
        }

        // Validation: negative or zero
        if (billAmount <= 0) {
            showError("Bill amount must be greater than zero.");
            return;
        }

        // Validation: number of people selected
        if (numberOfPeople == 0) {
            showError("Please select the number of people.");
            return;
        }

        // Calculation
        double tipAmount = billAmount * tipPercent / 100.0;
        double totalBill = billAmount + tipAmount;
        double perPerson = totalBill / numberOfPeople;

        // Clear any previous error
        tvError.setVisibility(View.GONE);

        // Display results to two decimal places
        tvTipAmount.setText(String.format(Locale.US, "Tip Amount: %.2f ETB", tipAmount));
        tvTotalBill.setText(String.format(Locale.US, "Total Bill: %.2f ETB", totalBill));
        tvPerPerson.setText(String.format(Locale.US, "Each Person Pays: %.2f ETB", perPerson));
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
        tvTipAmount.setText("Tip Amount: 0.00 ETB");
        tvTotalBill.setText("Total Bill: 0.00 ETB");
        tvPerPerson.setText("Each Person Pays: 0.00 ETB");
    }
}
