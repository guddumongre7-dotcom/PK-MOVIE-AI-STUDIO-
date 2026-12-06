package com.pk.movieaistudio;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private TextView status;
    private Uri audioUri;
    private Uri videoUri;
    private static final int PICK_AUDIO = 101;
    private static final int PICK_VIDEO = 102;

    private int gold = Color.rgb(218, 178, 92);
    private LinearLayout root;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 32, 24, 32);
        root.setBackgroundColor(Color.rgb(13, 13, 17));
        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("PK MOVIE AI STUDIO");
        title.setTextColor(gold);
        title.setTextSize(27);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 18, 0, 8);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("CINEMATIC VIDEO CREATOR");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(12);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 28);
        root.addView(subtitle);

        addButton("SELECT MUSIC / AUDIO", v -> pick(PICK_AUDIO));
        addButton("SELECT VIDEO CLIP", v -> pick(PICK_VIDEO));

        TextView planTitle = new TextView(this);
        planTitle.setText("ROMANTIC VIDEO STORYBOARD");
        planTitle.setTextColor(gold);
        planTitle.setTextSize(18);
        planTitle.setPadding(0, 28, 0, 12);
        root.addView(planTitle);

        String[] scenes = {
            "01  Opening — cinematic wide shot",
            "02  Couple meeting — warm sunset",
            "03  Romantic walk — slow motion",
            "04  Close-up — emotional expression",
            "05  Beautiful location — establishing shot",
            "06  Together — dreamy atmosphere",
            "07  Music highlight — visual transition",
            "08  Emotional climax — cinematic shot",
            "09  Ending — fade out with title"
        };

        for (String scene : scenes) {
            TextView item = new TextView(this);
            item.setText(scene);
            item.setTextColor(Color.WHITE);
            item.setTextSize(14);
            item.setPadding(14, 13, 10, 13);
            root.addView(item);
        }

        addButton("CHECK SELECTED FILES", v -> showFiles());

        status = new TextView(this);
        status.setText("Welcome! Select your music and video.");
        status.setTextColor(gold);
        status.setTextSize(14);
        status.setPadding(4, 22, 4, 20);
        root.addView(status);

        TextView note = new TextView(this);
        note.setText("Version 1.0 • AI generation and final video export are not connected yet.");
        note.setTextColor(Color.GRAY);
        note.setTextSize(11);
        note.setPadding(4, 20, 4, 12);
        root.addView(note);
    }

    private void addButton(String text, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.BLACK);
        button.setTextSize(13);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(gold)
        );
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            -1, -2
        );
        params.setMargins(0, 9, 0, 9);
        root.addView(button, params);
        button.setOnClickListener(listener);
    }

    private void pick(int type) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(type == PICK_AUDIO ? "audio/*" : "video/*");
        try {
            startActivityForResult(intent, type);
        } catch (Exception e) {
            status.setText("File picker could not open: " + e.getMessage());
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }

        Uri uri = data.getData();
        try {
            getContentResolver().takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
            );
        } catch (Exception ignored) {
            // Some document providers do not offer persistent permission.
        }

        if (requestCode == PICK_AUDIO) {
            audioUri = uri;
            status.setText("Audio selected successfully.");
        } else if (requestCode == PICK_VIDEO) {
            videoUri = uri;
            status.setText("Video selected successfully.");
        }
    }

    private void showFiles() {
        String audio = audioUri == null ? "Not selected" : "Selected";
        String video = videoUri == null ? "Not selected" : "Selected";
        new AlertDialog.Builder(this)
            .setTitle("Selected Files")
            .setMessage("Audio: " + audio + "\nVideo: " + video)
            .setPositiveButton("OK", null)
            .show();
    }
}
