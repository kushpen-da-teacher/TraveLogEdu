package com.travelog; // Make sure this matches your package name

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity; // Or your BaseActivity if you have one for common functionality

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date; // For timestamp

public class AddLogActivity extends AppCompatActivity { // Or extend BaseActivity

    private static final String TAG = "AddLogActivity";

    private EditText editTextTitle;
    private EditText editTextDescription;
    // Add other EditText fields for location, etc.
    private Button buttonSaveLog;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_log);

        editTextTitle = findViewById(R.id.editTextLogTitle); // You'll define these IDs in the layout
        editTextDescription = findViewById(R.id.editTextLogDescription);
        // Initialize other EditTexts here
        buttonSaveLog = findViewById(R.id.buttonSaveLog); // You'll define this ID in the layout

        db = FirebaseFirestore.getInstance();

        buttonSaveLog.setOnClickListener(v -> saveLog());
    }

    private void saveLog() {
        String title = editTextTitle.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();
        // Get values from other EditTexts

        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences sharedPreferences = getSharedPreferences("userInfo", MODE_PRIVATE);
        String nickname = sharedPreferences.getString("nickname", "");
        String ownerUid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        TravelLog newLog = new TravelLog(title, new Timestamp(new Date()), description, ownerUid, nickname);
        db.collection("logs")
                .add(newLog)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "DocumentSnapshot written with ID: " + documentReference.getId());
                    Toast.makeText(AddLogActivity.this, "Log saved successfully!", Toast.LENGTH_SHORT).show();
                    finish(); // Close this activity and return to FeedActivity
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error adding document", e);
                    Toast.makeText(AddLogActivity.this, "Error saving log: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
