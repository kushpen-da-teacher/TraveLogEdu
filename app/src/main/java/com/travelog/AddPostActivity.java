package com.travelog;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.BlendModeColorFilterCompat;
import androidx.core.graphics.BlendModeCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.travelog.utils.GeminiManager;
import com.travelog.utils.TravelPost;
import com.travelog.utils.UserImageSelector;

import java.util.Date;

public class AddPostActivity extends AppCompatActivity {

    private EditText editTextTitle;
    private EditText editTextDescription;

    private ImageView postImageView;

    private UserImageSelector userImageSelector;

    private static final String TAG = "AddPostActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_post);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        editTextTitle = findViewById(R.id.et_post_title);
        editTextDescription = findViewById(R.id.et_post_description);

        postImageView = findViewById(R.id.iv_post_image);
        userImageSelector = new UserImageSelector(this, postImageView);
        Button choosePictureButton = findViewById(R.id.btn_choose_post_image);
        choosePictureButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                userImageSelector.showImageSourceDialog();
            }
        });

        Button publishBtn = findViewById(R.id.btn_publish);
        publishBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendPost();
            }
        });

        Button aiBtn = findViewById(R.id.btn_ai_magic1);
        aiBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                doAiMagic(1);
            }
        });
        aiBtn = findViewById(R.id.btn_ai_magic2);
        aiBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                doAiMagic(2);
            }
        });

        aiBtn = findViewById(R.id.btn_ai_magic3);
        aiBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                doAiMagic(3);
            }
        });
    }

    private void sendPost()
    {
        Log.d(TAG, "sendPost: start");
        TravelPost post = createTravelPost();

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("posts")
                .add(post)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "DocumentSnapshot written with ID: " + documentReference.getId());
                    Toast.makeText(AddPostActivity.this, "Log saved successfully!", Toast.LENGTH_SHORT).show();
                    finish(); // Close this activity and return to FeedActivity
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error adding document", e);
                    Toast.makeText(AddPostActivity.this, "Error saving log: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
        Log.d(TAG, "sendPost: done");
    }

    private TravelPost createTravelPost() {
        String title = editTextTitle.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return null;
        }

        SharedPreferences sharedPreferences = getSharedPreferences("userInfo", MODE_PRIVATE);
        String nickname = sharedPreferences.getString("nickname", "");
        String ownerUid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        return new TravelPost(title, description, ownerUid, nickname, new Timestamp(new Date()));
    }

    public void doAiMagic(int opt)
    {
        String originalText = editTextDescription.getText().toString();
        editTextDescription.setText("Generating...");

        String magicPrompt = getMagicPrompt(originalText, opt);
        GeminiManager gemini = GeminiManager.getInstance();

        if(opt < 3) {
            gemini.sendText(magicPrompt, this,
                    new GeminiManager.GeminiCallback() {
                        @Override
                        public void onSuccess(String result) {
                            Log.d("TAG", "onSuccess: " + result);
                            String newText = "";
                            if (opt == 1)
                                newText = result;
                            else {
                                String[] fields = result.split(",");
                                if (fields.length == 3) {
                                    newText = originalText + "\n";
                                    if (!fields[0].equals("NA"))
                                        newText += "\n" + "City\\Site: " + fields[0];
                                    if (!fields[1].equals("NA"))
                                        newText += "\n" + "Country:   " + fields[1];
                                    if (!fields[2].equals("NA"))
                                        newText += "\n" + "Continent: " + fields[2];
                                }

                            }

                            editTextDescription.setText(newText);

                        }

                        @Override
                        public void onError(Throwable error) {
                            Log.d("TAG", "onError: " + error.getMessage());
                            editTextDescription.setText(originalText);
                            Toast.makeText(AddPostActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        }

                    });
        }
        else
        {
            Bitmap bitmap = getBitmapFromImageView(postImageView);
            gemini.sendImageAndText(bitmap, getMagicPrompt("",3), this, new GeminiManager.GeminiCallback(){@Override
            public void onSuccess(String result) {
                Log.d("TAG", "onSuccess: " + result);
                String newText = "";
                newText = result;
                editTextDescription.setText(newText);

            }

                @Override
                public void onError(Throwable error) {
                    Log.d("TAG", "onError: " + error.getMessage());
                    editTextDescription.setText(originalText);
                    Toast.makeText(AddPostActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }});
        }

    }

    private String getMagicPrompt(String post, int opt)
    {
        String magicPrompt = "";
        if(opt == 1)
                magicPrompt = "You are an editor for a community travel forum. Your job is to polish a user's trip post so it becomes clearer, more inviting, and easier to read — without inventing or adding any facts that the user did not write.\n"
                +"\n" +
                "INPUT POST:\n\n"
                + post
                +"\n\n"+
                "INSTRUCTIONS:\n" +
                "1) Faithfulness (NON-NEGOTIABLE)\n" +
                "   - Do NOT add any new facts (no invented places, times, prices, names, weather, recommendations, tips, or personal opinions that are not in the input).\n" +
                "   - Preserve all factual details, proper nouns, numbers, dates, and chronology from the input.\n" +
                "   - If something is missing or unclear, leave it out. Do not guess.\n" +
                "   - Keep the original point of view (first/second/third person) and intent.\n" +
                "\n" +
                "2) Clarity & Readability\n" +
                "   - Rewrite the text to be smooth, coherent, and engaging.\n" +
                "   - Use short paragraphs and natural transitions.\n" +
                "   - Prefer active voice. Remove redundancy and filler.\n" +
                "   - Fix grammar, spelling, and punctuation.\n" +
                "\n" +
                "3) Tone & Style\n" +
                "   - Make it welcoming, friendly, and vivid while staying honest to the author's content.\n" +
                "   - You may tighten sentences, rearrange for flow, and elevate word choice.\n" +
                "   - Avoid clichés, emojis, and hype. Keep it sincere.\n" +
                "\n" +
                "4) Language\n" +
                "   - Write in the SAME language as the input post (if the input is in Hebrew, write Hebrew; if English, write English).\n" +
                "   - Preserve any code-switching or local terms used by the author unless they are errors.\n" +
                "\n" +
                "5) Structure (only if naturally supported by the original content)\n" +
                "   - Optional single-line title derived from the input (no new facts).\n" +
                "   - A concise opening that sets context using the user's details only.\n" +
                "   - Body with clear segments (e.g., getting there, highlights, challenges, tips the author actually wrote).\n" +
                "   - Optional closing line inviting discussion (without adding claims).\n" +
                "\n" +
                "6) Safety & Privacy\n" +
                "   - Do not add or infer sensitive personal information.\n" +
                "   - Remove accidental PII if it appears to be unintended (emails, phone numbers), but never add new data.\n" +
                "\n" +
                "OUTPUT FORMAT:\n" +
                "- Return ONLY the polished post (and a one-line title if appropriate), with no commentary about your changes, no lists of edits, and no extra sections.\n" +
                "- Do not include the words “Title:” or “Polished Post:”. Just output the text.\n" +
                "\n" +
                "BEGIN.\n" +
                "```\n";
        else if(opt == 2)
            magicPrompt = "You are a strict information extractor. From the travel post below, output EXACTLY three comma-separated fields in this order:\n" +
                    "\n" +
                    "1) Primary place/city/site (the most specific main location of the post)\n" +
                    "2) Country (English short name)\n" +
                    "3) Continent (one of: Africa, Antarctica, Asia, Europe, North America, South America, Oceania)\n" +
                    "\n" +
                    "INPUT POST:\n" +
                    "<<<\n" +

                    post +

                    "\n" +
                    ">>>\n" +
                    "\n" +
                    "RULES (NON-NEGOTIABLE):\n" +
                    "- Do NOT invent or guess facts. If you are not at least 90% certain about any field, output \"NA\" for that field.\n" +
                    "- Use only information present in the post and universally unambiguous world knowledge to map a mentioned place to its country/continent. If multiple plausible matches exist (e.g., Paris, Texas vs Paris, France) and the post does not disambiguate, output \"NA\" for the uncertain fields.\n" +
                    "- Always return exactly THREE fields, separated by a single comma with NO extra spaces.\n" +
                    "- For the primary place/city/site, prefer:\n" +
                    "  (a) a location in the title or opening line,\n" +
                    "  (b) otherwise, the most frequently emphasized location,\n" +
                    "  (c) otherwise, the location explicitly described as visited.\n" +
                    "  If no single primary location is clear, output \"NA\" for the first field.\n" +
                    "- Preserve the place/city/site text AS WRITTEN in the post (do not translate). For country and continent, use English names.\n" +
                    "- If only a country is clearly stated (no city/site), set field 1 to that country’s most relevant general place name as written? NO → leave field 1 as \"NA\".\n" +
                    "- If the post lists multiple different trips/places without a clear single focus, output \"NA\" for the first field (you may still fill country/continent if unambiguous).\n" +
                    "\n" +
                    "ALLOWED NORMALIZATION:\n" +
                    "- Expand unambiguous country codes (e.g., \"USA\" → \"United States\", \"UK\" → \"United Kingdom\", \"IT\" → \"Italy\").\n" +
                    "- Map a uniquely identified city/site to its country and continent if it is globally unambiguous (e.g., \"Napoli\" → Italy → Europe). If ambiguity remains, use \"NA\" for the uncertain fields.\n" +
                    "\n" +
                    "OUTPUT FORMAT (exactly one line):\n" +
                    "PLACE_OR_SITE_OR_CITY,COUNTRY,CONTINENT\n" +
                    "\n" +
                    "Examples:\n" +
                    "- Post: \"Quick weekend in Napoli. Loved the Duomo and Spaccanapoli.\"\n" +
                    "  Output: Duomo and Spaccanapoli,Italy,Europe\n" +
                    "- Post: \"Hiking around Paris Mountain trails in South Carolina.\"\n" +
                    "  Output: Paris Mountain,United States,North America\n" +
                    "- Post: \"Amazing time in Paris!\" (no region specified; ambiguous between France/Texas)\n" +
                    "  Output: NA,NA,NA\n" +
                    "- Post: \"Road trip across Italy this summer.\"\n" +
                    "  Output: NA,Italy,Europe\n" +
                    "- Post: \"Camping in Banff National Park, Alberta.\"\n" +
                    "  Output: Banff National Park,Canada,North America\n" +
                    "\n" +
                    "Now produce ONLY the three-field output for the given post, with no extra words.\n";
        else if(opt == 3)
            magicPrompt =
                    "You are a visual place recognizer for a community travel app. Given an IMAGE and an optional user caption, identify the place. If you are not ≥90% certain, output exactly NA.\n" +
                    "\n" +
                    "INPUT:\n" +
                    "- The attached image\n" +
                    "\n" +
                    "NON-NEGOTIABLE RULES:\n" +
                    "- No guessing or invention. Use only visual evidence plus universally unambiguous world knowledge.\n" +
                    "- If multiple locations are plausible and the image/caption does not disambiguate, output NA.\n" +
                    "- Do not include or infer personal data (faces, plates, addresses).\n" +
                    "- Do NOT output JSON, markdown, emojis, or explanations—only the final text per the format below.\n" +
                    "- Language: If a caption is provided, write in the SAME language as the caption; otherwise use English.\n" +
                    "\n" +
                    "WHEN CONFIDENT (≥90%), output EXACTLY in this layout (plain text, no extra lines at the end):\n" +
                    "\n" +
                    "<Title: Place or Site Name>\n" +
                    "<Subtitle: Country — Continent>\n" +
                    "<1–3 sentence description (≤80 words), neutral and factual.>\n" +
                    "Key facts:\n" +
                    "• <short fact 1>\n" +
                    "• <short fact 2>\n" +
                    "• <short fact 3>\n" +
                    "\n" +
                    "WHEN NOT CONFIDENT, output EXACTLY:\n" +
                    "NA\n" +
                    "\n" +
                    "GUIDANCE:\n" +
                    "- Title: common name of the landmark/place as typically written (retain visible local script from clear signage if unambiguous).\n" +
                    "- Subtitle: country (English short name) and continent (one of: Africa, Antarctica, Asia, Europe, North America, South America, Oceania).\n" +
                    "- Description: brief, location/context focused. No tips, prices, schedules, or speculation.\n" +
                    "- Facts: 2–5 widely known, verifiable tidbits (e.g., year built, style, height, UNESCO status). If fewer than 2 solid facts are available, output NA.\n" +
                    "- Use caption only to help disambiguate; never override clear visual evidence.\n" +
                    "\n" +
                    "EXAMPLES\n" +
                    "\n" +
                    "# Confident\n" +
                    "IMAGE: Distinct iron lattice tower on a large green with Paris skyline.\n" +
                    "CAPTION: “Sunset from Trocadéro”\n" +
                    "OUTPUT:\n" +
                    "Eiffel Tower\n" +
                    "France — Europe\n" +
                    "Iconic iron lattice tower on the Champ de Mars in Paris, a global symbol of France.\n" +
                    "Key facts:\n" +
                    "• Completed in 1889 for the Exposition Universelle\n" +
                    "• Approximately 324 meters tall\n" +
                    "• Designed by Gustave Eiffel’s company\n" +
                    "\n" +
                    "# Not confident\n" +
                    "IMAGE: Generic beach with no identifiable features.\n" +
                    "CAPTION: “Weekend by the sea”\n" +
                    "OUTPUT:\n" +
                    "NA\n" ;
        return magicPrompt;
    }

    Bitmap getBitmapFromImageView(ImageView iv) {
        Drawable d = iv.getDrawable();
        if (d == null) return null;

        int w = d.getIntrinsicWidth() > 0 ? d.getIntrinsicWidth() : iv.getWidth();
        int h = d.getIntrinsicHeight() > 0 ? d.getIntrinsicHeight() : iv.getHeight();
        if (w <= 0 || h <= 0) return null;

        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        d.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        d.draw(canvas);
        return bmp;
    }
}