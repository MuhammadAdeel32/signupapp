package com.example.signupapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import java.util.Calendar;
import java.util.Locale;

public class SignUpActivity extends AppCompatActivity {

    EditText etUsername, etPassword, etConfirm, etDate;
    Spinner spRollNo;
    DBHelper db;
    FirebaseCrashlytics fc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        db = new DBHelper(this);
        fc = FirebaseCrashlytics.getInstance();
        fc.log("SignUpActivity opened");

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etConfirm = findViewById(R.id.etConfirm);
        etDate = findViewById(R.id.etDate);
        spRollNo = findViewById(R.id.spRollNo);

        spRollNo.setAdapter(ArrayAdapter.createFromResource(this,
                R.array.roll_numbers, android.R.layout.simple_spinner_dropdown_item));

        etDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            DatePickerDialog d = new DatePickerDialog(this, (view, y, m, day) ->
                    etDate.setText(String.format(Locale.US, "%02d/%02d/%04d", day, m + 1, y)),
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
            d.getDatePicker().setMaxDate(System.currentTimeMillis());
            d.show();
        });

        findViewById(R.id.btnSignUp).setOnClickListener(v -> signUp());

        findViewById(R.id.btnView).setOnClickListener(v -> {
            fc.log("Open records screen");
            startActivity(new Intent(this, RecordsActivity.class));
        });

        findViewById(R.id.btnCrash).setOnClickListener(v -> {
            fc.log("Test Crash tapped");
            throw new RuntimeException("Test Crash");
        });
    }

    private void signUp() {
        fc.log("SignUp tapped");
        String u = etUsername.getText().toString().trim();
        String p = etPassword.getText().toString().trim();
        String c = etConfirm.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        boolean rollOk = spRollNo.getSelectedItemPosition() > 0;
        String roll = spRollNo.getSelectedItem().toString();

        if (u.length() < 3 || u.contains(" ")) { err(etUsername, "Min 3 characters, no spaces"); return; }
        if (p.length() < 6) { err(etPassword, "Minimum 6 characters"); return; }
        if (!p.equals(c)) { err(etConfirm, "Passwords do not match"); return; }
        if (!rollOk) {
            Toast.makeText(this, "Please choose a roll number", Toast.LENGTH_SHORT).show();
            return;
        }
        if (date.isEmpty()) { err(etDate, "Pick a registration date"); return; }

        try {
            fc.log("Validation passed");
            if (db.exists(u, roll)) {
                Toast.makeText(this, "Username or Roll No already registered", Toast.LENGTH_SHORT).show();
                return;
            }
            fc.setUserId(u);
            fc.setCustomKey("rollNo", roll);
            db.insertUser(new User(u, p, roll, date));
            fc.log("Saved to SQLite");
            Toast.makeText(this, "Sign up successful", Toast.LENGTH_SHORT).show();
            etUsername.setText("");
            etPassword.setText("");
            etConfirm.setText("");
            etDate.setText("");
            spRollNo.setSelection(0);
            startActivity(new Intent(this, RecordsActivity.class));
        } catch (Exception e) {
            fc.recordException(e);
        }
    }

    private void err(EditText et, String msg) {
        et.setError(msg);
        et.requestFocus();
    }
}
