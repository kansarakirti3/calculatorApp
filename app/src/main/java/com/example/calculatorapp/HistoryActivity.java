package com.example.calculatorapp;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    private ArrayAdapter<String> adapter;
    private ListView listView;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("History");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        listView = findViewById(R.id.listViewHistory);
        tvEmpty = findViewById(R.id.tvHistoryEmpty);
        
        List<String> reversedHistory = new ArrayList<>(MainActivity.historyList);
        Collections.reverse(reversedHistory);

        if (reversedHistory.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
        } else {
            adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_list_item_1, reversedHistory);
            listView.setAdapter(adapter);
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.history_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        } else if (item.getItemId() == R.id.action_clear_history) {
            MainActivity.historyList.clear();
            if (adapter != null) {
                adapter.clear();
                adapter.notifyDataSetChanged();
            }
            if (tvEmpty != null) tvEmpty.setVisibility(View.VISIBLE);
            if (listView != null) listView.setVisibility(View.GONE);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
