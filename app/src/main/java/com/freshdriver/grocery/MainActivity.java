package com.freshdriver.grocery;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextWatt, editTextHours;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textLightBulbUsageResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextWatt = findViewById(R.id.editTextWatt);
        editTextHours = findViewById(R.id.editTextHours);
        btnCalculate = findViewById(R.id.btnCalculateLightBulbUsage);
        btnCopy = findViewById(R.id.btnCopyLightBulbUsage);
        btnShare = findViewById(R.id.btnShareLightBulbUsage);
        btnReset = findViewById(R.id.btnResetLightBulbUsage);
        resultCard = findViewById(R.id.resultCardLightBulbUsage);
        textLightBulbUsageResult = findViewById(R.id.textLightBulbUsageResult);

        resultCard.setVisibility(View.VISIBLE);
        textLightBulbUsageResult.setText("Daily energy use will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateLightBulbUsage();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateLightBulbUsage() {
        String wattStr = editTextWatt.getText().toString().trim();
        String hoursStr = editTextHours.getText().toString().trim();

        if (wattStr.isEmpty() || hoursStr.isEmpty()) {
            Toast.makeText(this, "Enter watt and hours/day.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double watt = Double.parseDouble(wattStr);
            double hours = Double.parseDouble(hoursStr);

            if (watt <= 0 || hours <= 0) {
                resultText = "Watt and hours must be greater than zero.";
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
            } else {
                // Energy (in kilowatt-hours): (Watts / 1000) * Hours
                double energyKwh = (watt / 1000.0) * hours;
                resultText = "Daily Energy Use: " + String.format("%.3f", energyKwh) + " kWh";
                btnCopy.setVisibility(View.VISIBLE);
                btnShare.setVisibility(View.VISIBLE);
            }

            textLightBulbUsageResult.setText(resultText);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input! Use numbers only.", Toast.LENGTH_SHORT).show();
            textLightBulbUsageResult.setText("Daily energy use will appear here.");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("LightBulbUsage Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextWatt.setText("");
        editTextHours.setText("");
        resultText = "";
        textLightBulbUsageResult.setText("Daily energy use will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}