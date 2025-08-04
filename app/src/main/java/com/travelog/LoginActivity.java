package com.travelog;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.util.Log;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    EditText emailEditText;
    EditText passwordEditText;
    Button loginButton;
    TextView registerLinkTextView;
    
    private FirebaseAuth mAuth;

    private FirebaseFirestore firestore;

    private static final String TAG = "LoginActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("LoginActivity", "onCreate: Activity created");
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        firestore = FirebaseFirestore.getInstance();

        emailEditText  = findViewById(R.id.et_email);
        passwordEditText = findViewById(R.id.et_password);
        loginButton = findViewById(R.id.btn_login);
        registerLinkTextView = findViewById(R.id.link_register);

        // Set up listeners and logic for your views
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d("LoginActivity", "Login button clicked");
                performLogin();
            }
        });

        registerLinkTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(LoginActivity.this, RegistrationActivity.class);
                startActivity(intent);
            }
        });
    }

    private void performLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        
        // Validate input
        if (email.isEmpty() || password.isEmpty()) {
            Log.w("LoginActivity", "Empty email and/or password field");
            Toast.makeText(LoginActivity.this, "Please fill in all fields", Toast.LENGTH_LONG).show();
            return;
        }

        // Show loading state
        loginButton.setEnabled(false);
        loginButton.setText("Logging in...");

        // Perform Firebase authentication
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Sign in success, update UI with the signed-in user's information
                        Log.i("LoginActivity", "signInWithEmail:success");
                        getUserData();
                    } else {
                        // If sign in fails, display a message to the user.
                        Log.w("LoginActivity", "signInWithEmail:failure", task.getException());
                        
                        String errorMessage = "Authentication failed. ";
                        
                        if (task.getException() != null) {
                            errorMessage += task.getException().getMessage();
                        }
                        
                        Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                    
                    // Reset button state
                    loginButton.setEnabled(true);
                    loginButton.setText("Login");
                });
    }

    private void getUserData() {
        String userId = mAuth.getCurrentUser().getUid();
        firestore.collection("users").document(userId).get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful()) {
                            DocumentSnapshot document = task.getResult();
                            if (document.exists()) {
                                // User data exists, you can use it
                                String nickname = document.getString("nickname");
                                int age = document.getLong("age").intValue();
                                int travelerLevel = document.getLong("travelerLevel").intValue();
                                String profilePictureUrl = document.getString("profilePictureUrl");
                                Log.d(TAG, "getUserData onComplete: nickname: " + nickname);
                                Log.d(TAG, "getUserData onComplete: age: " + age);
                                Log.d(TAG, "getUserData onComplete: travelerLevel: " + travelerLevel);

                                SharedPreferences sharedPreferences = getSharedPreferences("userInfo", MODE_PRIVATE);
                                SharedPreferences.Editor editor = sharedPreferences.edit();
                                editor.putString("nickname", nickname);
                                editor.putInt("age", age);
                                editor.putInt("travelerLevel", travelerLevel);
                                editor.putString("profilePictureUrl", profilePictureUrl);
                                editor.apply();

                                Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                                // Navigate to FeedActivity
                                Intent intent = new Intent(LoginActivity.this, FeedActivity.class);
                                startActivity(intent);
                                finish();

                            } else {
                                // User data doesn't exist, handle accordingly
                                Log.d(TAG, "getUserData onComplete: user data doesn't exist");
                                Toast.makeText(LoginActivity.this, "Error getting user data", Toast.LENGTH_LONG).show();
                            }
                        } else {
                            // Handle errors
                            Log.d(TAG, "getUserData onComplete: error: " + task.getException().getMessage());
                            Toast.makeText(LoginActivity.this, "Error getting user data", Toast.LENGTH_LONG).show();
                        }
                    }

                });
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Check if user is signed in (non-null) and update UI accordingly.
        if (mAuth.getCurrentUser() != null) {
            Log.i("LoginActivity", "User already signed in, navigating to FeedActivity");
            Intent intent = new Intent(LoginActivity.this, FeedActivity.class);
            startActivity(intent);
            finish();
        }
    }
}