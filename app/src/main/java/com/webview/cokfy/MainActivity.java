package com.webview.cokfy;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextSpend, editTextLimit;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextSpend = findViewById(R.id.editTextSpend);
        editTextLimit = findViewById(R.id.editTextLimit);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkSpendStatus();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void checkSpendStatus() {
        String spendStr = editTextSpend.getText().toString().trim();
        String limitStr = editTextLimit.getText().toString().trim();

        if (spendStr.isEmpty() || limitStr.isEmpty()) {
            Toast.makeText(this, "Enter today's spend and your daily limit.", Toast.LENGTH_SHORT).show();
            return;
        }

        double spend, limit;
        try {
            spend = Double.parseDouble(spendStr);
            limit = Double.parseDouble(limitStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (spend < 0 || limit <= 0) {
            resultText = "Spend must be ≥0, limit >0.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        DecimalFormat df = new DecimalFormat("#.##");
        String label;
        double margin = limit - spend;
        if (spend > limit) {
            label = "Overspend! Over by " + df.format(spend - limit);
        } else if (spend == limit) {
            label = "At the limit. Spend with caution.";
        } else if (margin < limit * 0.15) {
            label = "Safe, but close! Only " + df.format(margin) + " remaining.";
        } else {
            label = "Safe: " + df.format(margin) + " left to spend.";
        }
        resultText = label;
        textResult.setText(resultText);

        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("SpendPulse Result", resultText);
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
        editTextSpend.setText("");
        editTextLimit.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}