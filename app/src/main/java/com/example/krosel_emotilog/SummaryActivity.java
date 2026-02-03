package com.example.krosel_emotilog;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

import android.graphics.Color;
import android.widget.LinearLayout;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

/**
 * SummaryActivity
 *
 * Purpose:
 * This screen displays a summary of all emotions the user logged,
 * grouped by date. Each date has its own section with the emotions
 * and the times they occurred.
 */
public class SummaryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        LinearLayout container = findViewById(R.id.detailsContainer);
        HashMap<Long, String> emotionLog = (HashMap<Long, String>) getIntent().getSerializableExtra("emotionLog");

        if (emotionLog != null && !emotionLog.isEmpty()) {

            // Formatter for time (hours:minutes:seconds AM/PM)
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm:ss a");

            // Formatter for date (to group logs)
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");

            // Map to group logs by date
            Map<String, Map<String, List<Long>>> dailyLogs = new HashMap<>();

            // Organize the logs by date and then by emotion
            for (Map.Entry<Long, String> entry : emotionLog.entrySet()) {
                long timestamp = entry.getKey();
                String emotion = entry.getValue();

                // Get date string for this timestamp
                String dateStr = Instant.ofEpochMilli(timestamp)
                        .atZone(ZoneId.systemDefault())
                        .format(dateFormatter);

                // Create map for this date if it doesn't exist
                dailyLogs.putIfAbsent(dateStr, new HashMap<>());

                // Add timestamp under the correct emotion
                Map<String, List<Long>> emotionTimes = dailyLogs.get(dateStr);
                emotionTimes.putIfAbsent(emotion, new ArrayList<>());
                emotionTimes.get(emotion).add(timestamp);
            }

            // Build UI: one section per date
            for (Map.Entry<String, Map<String, List<Long>>> dateEntry : dailyLogs.entrySet()) {
                String dateStr = dateEntry.getKey();

                // Add a date header
                TextView dateHeader = new TextView(this);
                dateHeader.setText(dateStr);
                dateHeader.setTextSize(22);
                dateHeader.setTypeface(null, android.graphics.Typeface.BOLD);
                dateHeader.setTextColor(Color.parseColor("#0A74DA"));
                dateHeader.setPadding(0, 24, 0, 12); // spacing
                container.addView(dateHeader);

                // Add emotion rows for this date
                Map<String, List<Long>> emotionTimes = dateEntry.getValue();
                for (Map.Entry<String, List<Long>> emotionEntry : emotionTimes.entrySet()) {
                    addEmotionRow(container, emotionEntry.getKey(), emotionEntry.getValue(), timeFormatter);
                }
            }
        }

        // Return button
        findViewById(R.id.btnReturn).setOnClickListener(v -> finish());
    }

    private void addEmotionRow(LinearLayout container, String emotion, List<Long> times, DateTimeFormatter formatter) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 0, 0, 48);

        TextView header = new TextView(this);
        header.setText(emotion + " (" + times.size() + ")");
        header.setTextSize(18);
        header.setTypeface(null, android.graphics.Typeface.BOLD);
        header.setTextColor(Color.parseColor("#1A1C1E"));
        row.addView(header);

        ChipGroup chipGroup = new ChipGroup(this);
        chipGroup.setPadding(0, 8, 0, 0);

        for (Long ts : times) {
            String timeStr = Instant.ofEpochMilli(ts).atZone(ZoneId.systemDefault()).format(formatter);
            Chip chip = new Chip(this);
            chip.setText(timeStr);
            chip.setChipMinHeight(80f);
            chip.setCheckable(false);
            chip.setClickable(false);
            chipGroup.addView(chip);
        }

        row.addView(chipGroup);
        container.addView(row);
    }
}