package com.travelog;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.travelog.utils.PostsAdapter;
import com.travelog.utils.PostsNotificationService;
import com.travelog.utils.TravelPost;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

public class FeedActivity extends AppCompatActivity {

    private String nickname;
    private int age;
    private int level;

    private RecyclerView recyclerView;
    private PostsAdapter postsAdapter;

    private List<TravelPost> posts;

    private static final String TAG = "FeedActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_feed);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button logoutButton = findViewById(R.id.btn_logout);
        logoutButton.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(FeedActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        Button myPostsButton = findViewById(R.id.btn_my_posts);
        myPostsButton.setOnClickListener(v -> {
            Intent intent = new Intent(FeedActivity.this, MyPostsActivity.class);
            startActivity(intent);
        });

        readUserData();

        TextView tvNickname = findViewById(R.id.title);
        tvNickname.setText(nickname + " (Lvl. " + level + ")");

        Button addPostBtn = findViewById(R.id.btn_add_post);
        addPostBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(FeedActivity.this, AddPostActivity.class);
                startActivity(intent);
            }
        });
        posts = new ArrayList<>();
        initRecyclerView();
        registerToNewPosts();
    }

    private void initRecyclerView()
    {
        recyclerView = findViewById(R.id.recycler_posts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        postsAdapter = new PostsAdapter(posts);
        recyclerView.setAdapter(postsAdapter);
    }


    private void readUserData(){
        Log.d(TAG, "readUserData: start");
        //about to read data from userInfo.xml
        SharedPreferences sharedPreferences = getSharedPreferences("userInfo", MODE_PRIVATE);

        // nickname - "N/A" is a default value if nickname is not found in the file
        nickname = sharedPreferences.getString("nickname", "N/A");
        Log.d(TAG, "readUserData: nickname: " + nickname);
        // age - 0 is a default value if age is not found in the file
        age = sharedPreferences.getInt("age", 0);
        Log.d(TAG, "readUserData: age: " + age);

        // level - 1 is a default value if level is not found in the file
        level = sharedPreferences.getInt("level", 1);
        Log.d(TAG, "readUserData: level: " + level);
    }

    private void registerToNewPosts() {
        Log.d(TAG, "registerToNewPosts: start");

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("posts")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot snapshots,
                                @Nullable FirebaseFirestoreException e) {
                if (e != null) {
                    Log.w(TAG, "listen:error", e);
                    return;
                }

                for (DocumentChange dc : snapshots.getDocumentChanges()) {
                    switch (dc.getType()) {
                        case ADDED:
                            Log.d(TAG, "New post: " + dc.getDocument().getData());
                            TravelPost post = dc.getDocument().toObject(TravelPost.class);
                            posts.addFirst(post);
                            break;
                        case MODIFIED:
                            Log.d(TAG, "Modified post: " + dc.getDocument().getData());
                            break;
                        case REMOVED:
                            Log.d(TAG, "Removed city: " + dc.getDocument().getData());
                            break;
                    }
                }
                postsAdapter.notifyDataSetChanged();
            }
        });
    }

    @Override
    public void onResume() {
        Log.d(TAG, "onResume: start");
        super.onResume();


        Intent serviceIntent = new Intent(this, PostsNotificationService.class);
        serviceIntent.putExtra("START_NOTIF", false);
        this.startService(serviceIntent);


        Log.d(TAG, "onResume: done");
    }


    @Override
    public void onPause() {
        Log.d(TAG, "onPause: start");
        super.onPause();


        Intent serviceIntent = new Intent(this, PostsNotificationService.class);
        serviceIntent.putExtra("START_NOTIF", true);
        this.startService(serviceIntent);


        Log.d(TAG, "onPause: done");
    }

}

