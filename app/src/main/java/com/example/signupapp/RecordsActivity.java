package com.example.signupapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import java.util.ArrayList;
import java.util.List;

public class RecordsActivity extends AppCompatActivity {

    ListView lv;
    TextView tvCount, tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);
        setTitle("Registered Users");
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        lv = findViewById(R.id.lvRecords);
        tvCount = findViewById(R.id.tvCount);
        tvEmpty = findViewById(R.id.tvEmpty);
        lv.setEmptyView(tvEmpty);
    }

    @Override
    protected void onResume() {
        super.onResume();
        FirebaseCrashlytics.getInstance().log("Records screen loaded");
        List<String> rows = new ArrayList<>();
        for (User u : new DBHelper(this).getAllUsers()) {
            rows.add(u.username + "\nRoll No: " + u.rollNo + "\nRegistered: " + u.regDate);
        }
        tvCount.setText("Total records: " + rows.size());
        lv.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
