package com.travelog;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseUser;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class FeedActivity extends BaseActivity {

    private TextView titleTextView;
    private RecyclerView recyclerView;
    private LogAdapter logAdapter;
    private List<TravelLog> logList = new ArrayList<>();
    private FirebaseFirestore db;

    private static final String TAG = "FeedActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("FeedActivity", "onCreate: Activity created");
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_feed);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            Log.d("FeedActivity", "Window insets applied");
            return insets;
        });

        // Initialize views
        titleTextView = findViewById(R.id.title);
        recyclerView = findViewById(R.id.recycler_logs);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        logAdapter = new LogAdapter(this, logList);
        recyclerView.setAdapter(logAdapter);
        db = FirebaseFirestore.getInstance();

        // FAB to add a new log
        FloatingActionButton fab = findViewById(R.id.fab_add_log);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(FeedActivity.this, AddLogActivity.class);
            startActivity(intent);
        });

        // Update UI with user information
        updateUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLogs();
    }

    private void loadLogs() {
        Log.d(TAG, "loadLogs: start");
        db.collection("logs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    logList.clear();
                    Log.d(TAG, "loadLogs succeeded: " + queryDocumentSnapshots.size() + " documents");
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        TravelLog log = doc.toObject(TravelLog.class);
                        log.setId(doc.getId());
                        logList.add(log);
                    }
                    logAdapter.setLogs(logList);
                })
                .addOnFailureListener(e -> Log.e("FeedActivity", "Failed to load logs: " + e.getMessage()));
    }

    private void updateUI() {
        String userEmail = getCurrentUserEmail();
        if (userEmail != null) {
            titleTextView.setText("Feed - " + userEmail);
        }
    }

}