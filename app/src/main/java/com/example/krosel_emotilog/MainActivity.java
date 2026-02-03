package com.example.krosel_emotilog;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import android.view.View;
import android.widget.TextView;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Map;
import java.util.HashMap;

/**
 * MainActivity handles:
 * 1. Logging emoticons when a button is pressed.
 * 2. Displaying a summary of logged emoticons by launching SummaryActivity.
 */
public class MainActivity extends AppCompatActivity {

    // Stores logged emotions with timestamp as key and emotion name as value
    private Map<Long, String> emotionLog = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Sets the main layout (activity_main.xml)
        setContentView(R.layout.activity_main);

        // Adjust layout padding to account for system bars (status bar, navigation bar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Map buttons' IDs to their corresponding emotion names
        Map<Integer, String> emotions = new HashMap<>();
        emotions.put(R.id.btnHappy, "Happy");
        emotions.put(R.id.btnSad, "Sad");
        emotions.put(R.id.btnGrateful, "Grateful");
        emotions.put(R.id.btnAngry, "Angry");
        emotions.put(R.id.btnExcited, "Excited");
        emotions.put(R.id.btnDepressed, "Depressed");

        // Loop through all mapped emotions and assign click listeners
        for (Map.Entry<Integer, String> entry : emotions.entrySet()) {
            TextView tv = findViewById(entry.getKey()); // Get button/TextView by ID
            final String emotionName = entry.getValue(); // Emotion name for this button

            tv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Call method to log the emotion when pressed
                    onEmotionSelected(emotionName);
                }
            });
        }

        // Find the "Show Summary" button from the layout so we can interact with it in code
        Button btnShowSummary = findViewById(R.id.btnShowSummary);

        // Attach a click listener to the button
        btnShowSummary.setOnClickListener(v -> {
            // An Intent is Android's way of saying:
            // "I want to open another screen (Activity)"
            Intent intent = new Intent(MainActivity.this, SummaryActivity.class);
            // Add extra data to the Intent
            // We are sending the emotionLog map to the next Activity
            // We wrap it in a new HashMap because HashMap is Serializable
            intent.putExtra("emotionLog", new HashMap<>(emotionLog));
            // start the new Activity (switch to the Summary screen)
            startActivity(intent);
        });
    }

    /**
     * Logs the selected emotion with the current timestamp
     * @param emotion - name of the emotion selected
     */
    private void onEmotionSelected(String emotion) {
        // Show a short popup message confirming the selection
        Toast.makeText(this, emotion + " selected!", Toast.LENGTH_SHORT).show();

        // Record the timestamp in milliseconds
        long timestamp = System.currentTimeMillis();

        // Add entry to the emotionLog map
        emotionLog.put(timestamp, emotion);
    }
}
