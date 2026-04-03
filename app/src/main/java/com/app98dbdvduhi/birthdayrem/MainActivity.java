package com.app98dbdvduhi.birthdayrem;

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

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private EditText editTextDay, editTextMonth, editTextYear;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextDay = findViewById(R.id.editTextDay);
        editTextMonth = findViewById(R.id.editTextMonth);
        editTextYear = findViewById(R.id.editTextYear);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Remaining time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateRemainingTime();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateRemainingTime() {
        String dayStr = editTextDay.getText().toString().trim();
        String monthStr = editTextMonth.getText().toString().trim();
        String yearStr = editTextYear.getText().toString().trim();

        if (dayStr.isEmpty() || monthStr.isEmpty() || yearStr.isEmpty()) {
            Toast.makeText(this, "Enter day, month, and year.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            int birthDay = Integer.parseInt(dayStr);
            int birthMonth = Integer.parseInt(monthStr);
            int birthYear = Integer.parseInt(yearStr);

            if (birthDay < 1 || birthDay > 31 || birthMonth < 1 || birthMonth > 12 || birthYear < 1900) {
                Toast.makeText(this, "Please enter a valid date.", Toast.LENGTH_SHORT).show();
                return;
            }

            Calendar now = Calendar.getInstance();
            int currYear = now.get(Calendar.YEAR);
            int currMonth = now.get(Calendar.MONTH) + 1;  // 0-based
            int currDay = now.get(Calendar.DAY_OF_MONTH);

            int nYear = currYear;
            if (currMonth > birthMonth || (currMonth == birthMonth && currDay > birthDay)) {
                nYear++;
            }
            // Next birthday
            Calendar nextBirthday = Calendar.getInstance();
            nextBirthday.set(Calendar.YEAR, nYear);
            nextBirthday.set(Calendar.MONTH, birthMonth - 1); // 0-based
            nextBirthday.set(Calendar.DAY_OF_MONTH, birthDay);
            if (nextBirthday.before(now)) {
                nextBirthday.add(Calendar.YEAR, 1);
            }

            long diffMillis = nextBirthday.getTimeInMillis() - now.getTimeInMillis();
            long diffDays = diffMillis / (24 * 60 * 60 * 1000);
            long diffMonths = diffDays / 30; // Not exact, but conveys months clearly for reminder
            long daysLeft = diffDays % 30;

            resultText = String.format("Remaining: %d month(s), %d day(s)", diffMonths, daysLeft);
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("BirthdayRem Result", resultText);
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
        editTextDay.setText("");
        editTextMonth.setText("");
        editTextYear.setText("");
        resultText = "";
        textResult.setText("Remaining time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}