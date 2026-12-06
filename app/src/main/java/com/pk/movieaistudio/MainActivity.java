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
import android.media.MediaPlayer;
import java.io.*;
import android.provider.OpenableColumns;
import com.arthenica.ffmpegkit.FFmpegKit;
import com.arthenica.ffmpegkit.ReturnCode;

public class MainActivity extends Activity {

    private TextView status;
    private Uri audioUri, videoUri;
    private File convertedFile;
    private MediaPlayer player;

    private static final int PICK_AUDIO = 101;
    private static final int PICK_VIDEO = 102;
    private static final int SAVE_AUDIO = 103;

    private int gold = Color.rgb(218,178,92);
    private LinearLayout root;
    private boolean processing = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
    }


    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(10, 10, 13));

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 25, 22, 30);
        root.setBackgroundColor(Color.rgb(10, 10, 13));
        scroll.addView(root);
        setContentView(scroll);

        // PREMIUM BRAND HEADER
        TextView brand = makeText("PK", 34, gold);
        brand.setGravity(Gravity.CENTER);
        brand.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(brand);

        TextView title = makeText("MOVIE AI STUDIO", 23, Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title);

        TextView subtitle = makeText(
            "YOUR PERSONAL CINEMATIC CREATION STUDIO",
            10, Color.LTGRAY
        );
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 5, 0, 22);
        root.addView(subtitle);

        // HERO PANEL
        LinearLayout hero = createPanel();

        TextView tag = makeText("PREMIUM CREATOR EDITION", 10, gold);
        hero.addView(tag);

        TextView heroTitle = makeText(
            "CREATE. DESIGN. INSPIRE.", 22, Color.WHITE
        );
        heroTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        heroTitle.setPadding(0, 12, 0, 5);
        hero.addView(heroTitle);

        TextView heroDesc = makeText(
            "Music and cinematic video creation,\nall in one creative workspace.",
            13, Color.LTGRAY
        );
        hero.addView(heroDesc);

        // VIDEO CREATOR
        LinearLayout videoPanel = createPanel();
        videoPanel.setTag("video_panel");

        addPanelTitle(videoPanel, "01  VIDEO CREATOR",
            "Choose your music and video clips");

        addButtonTo(videoPanel, "SELECT MUSIC / AUDIO",
            v -> pick(PICK_AUDIO));

        addButtonTo(videoPanel, "SELECT VIDEO CLIP",
            v -> pick(PICK_VIDEO));

        addButtonTo(videoPanel, "CHECK SELECTED FILES",
            v -> showFiles());

        // MUSIC STUDIO
        LinearLayout musicPanel = createPanel();
        musicPanel.setTag("music_panel");

        addPanelTitle(musicPanel, "02  MUSIC STUDIO",
            "Transform your audio with creative effects");

        addButtonTo(musicPanel, "SLOWED + REVERB",
            v -> convert("slowed"));

        addButtonTo(musicPanel, "LO-FI VERSION",
            v -> convert("lofi"));

        addButtonTo(musicPanel, "NIGHTCORE VERSION",
            v -> convert("nightcore"));

        addButtonTo(musicPanel, "CINEMATIC AUDIO",
            v -> convert("cinematic"));

        addButtonTo(musicPanel, "ORIGINAL MP3",
            v -> convert("original"));

        addButtonTo(musicPanel, "PREVIEW CONVERTED AUDIO",
            v -> preview());

        addButtonTo(musicPanel, "SAVE CONVERTED MP3",
            v -> saveAudio());

        // STATUS PANEL
        LinearLayout statusPanel = createPanel();

        addPanelTitle(statusPanel, "STUDIO STATUS",
            "Your current creation activity");

        status = makeText(
            "Welcome to PK Movie AI Studio.\nSelect music to get started.",
            13, gold
        );
        status.setPadding(0, 12, 0, 8);
        statusPanel.addView(status);

        // NAVIGATION
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(0, 16, 0, 10);
        root.addView(nav);

        addNavButton(nav, "HOME",
            v -> scroll.smoothScrollTo(0, 0));

        addNavButton(nav, "VIDEO",
            v -> scroll.post(() -> scroll.smoothScrollTo(
                0, videoPanel.getTop())));

        addNavButton(nav, "STUDIO",
            v -> scroll.post(() -> scroll.smoothScrollTo(
                0, musicPanel.getTop())));

        TextView footer = makeText(
            "PK MOVIE AI STUDIO  |  VERSION 1.1",
            10, Color.GRAY
        );
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 15, 0, 5);
        root.addView(footer);
    }

    private TextView makeText(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private LinearLayout createPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(18, 18, 18, 18);

        android.graphics.drawable.GradientDrawable bg =
            new android.graphics.drawable.GradientDrawable();

        bg.setColor(Color.rgb(23, 23, 29));
        bg.setCornerRadius(22);
        bg.setStroke(1, Color.rgb(105, 83, 43));

        panel.setBackground(bg);
        panel.setElevation(5);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 10, 0, 12);
        root.addView(panel, params);

        return panel;
    }

    private void addPanelTitle(
        LinearLayout panel, String title, String description
    ) {
        TextView heading = makeText(title, 17, gold);
        heading.setTypeface(null, android.graphics.Typeface.BOLD);
        panel.addView(heading);

        TextView desc = makeText(description, 11, Color.LTGRAY);
        desc.setPadding(0, 5, 0, 12);
        panel.addView(desc);
    }

    private void addButtonTo(
        LinearLayout parent, String text,
        View.OnClickListener listener
    ) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.BLACK);
        b.setTextSize(12);
        b.setTypeface(null, android.graphics.Typeface.BOLD);
        b.setAllCaps(false);

        android.graphics.drawable.GradientDrawable bg =
            new android.graphics.drawable.GradientDrawable();

        bg.setColor(gold);
        bg.setCornerRadius(14);
        b.setBackground(bg);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 6, 0, 6);

        parent.addView(b, params);
        b.setOnClickListener(listener);
    }

    private void addNavButton(
        LinearLayout parent, String text,
        View.OnClickListener listener
    ) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(10);
        b.setTextColor(gold);
        b.setAllCaps(false);

        android.graphics.drawable.GradientDrawable bg =
            new android.graphics.drawable.GradientDrawable();

        bg.setColor(Color.rgb(30, 28, 25));
        bg.setCornerRadius(12);
        bg.setStroke(1, gold);
        b.setBackground(bg);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(0, -2, 1);
        params.setMargins(3, 0, 3, 0);

        parent.addView(b, params);
        b.setOnClickListener(listener);
    }

    private void heading(String text) {
        TextView t = makeText(text, 18, gold);
        t.setPadding(0, 25, 0, 10);
        root.addView(t);
    }

    private void addButton(
        String text, View.OnClickListener listener
    ) {
        addButtonTo(root, text, listener);
    }

    private void pick(int type) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType(type == PICK_AUDIO ? "audio/*" : "video/*");
        try {
            startActivityForResult(intent,type);
        } catch(Exception e) {
            status.setText("Picker error: " + e.getMessage());
        }
    }

    @Override
    protected void onActivityResult(
        int requestCode,int resultCode,Intent data
    ) {
        super.onActivityResult(requestCode,resultCode,data);

        if(resultCode != RESULT_OK || data == null ||
           data.getData() == null) return;

        Uri uri = data.getData();

        if(requestCode == SAVE_AUDIO) {
            saveFile(uri);
            return;
        }

        try {
            getContentResolver().takePersistableUriPermission(
                uri,Intent.FLAG_GRANT_READ_URI_PERMISSION
            );
        } catch(Exception ignored) {}

        if(requestCode == PICK_AUDIO) {
            audioUri = uri;
            status.setText("Audio selected successfully.");
        } else if(requestCode == PICK_VIDEO) {
            videoUri = uri;
            status.setText("Video selected successfully.");
        }
    }

    private void convert(String mode) {
        if(audioUri == null) {
            status.setText("Please select an audio file first.");
            return;
        }

        if(processing) {
            status.setText("Another conversion is running.");
            return;
        }

        processing = true;
        status.setText("Preparing " + mode + " conversion...");

        new Thread(() -> {
            try {
                File input = new File(getCacheDir(),"music_input");
                File output = new File(
                    getCacheDir(),"converted_" + mode + ".mp3"
                );

                try(InputStream in =
                    getContentResolver().openInputStream(audioUri);
                    FileOutputStream out = new FileOutputStream(input)) {

                    if(in == null) throw new Exception("Cannot read audio");

                    byte[] buffer = new byte[65536];
                    int n;
                    while((n = in.read(buffer)) != -1) {
                        out.write(buffer,0,n);
                    }
                }

                output.delete();

                String filter;
                String sampleRate = "44100";

                switch(mode) {
                    case "slowed":
                        filter = "atempo=0.82,aecho=0.8:0.88:80:0.35";
                        break;

                    case "lofi":
                        filter = "highpass=f=120,lowpass=f=6500," +
                            "aecho=0.8:0.7:35:0.15";
                        sampleRate = "32000";
                        break;

                    case "nightcore":
                        filter = "aresample=44100," +
                            "asetrate=50715,aresample=44100";
                        break;

                    case "cinematic":
                        filter = "acompressor=threshold=0.125:ratio=2," +
                            "aecho=0.8:0.88:650:0.25";
                        break;

                    default:
                        filter = "anull";
                        break;
                }

                String command =
                    "-y -i " + quote(input.getAbsolutePath()) +
                    " -vn -af " + quote(filter) +
                    " -ar " + sampleRate +
                    " -c:a libmp3lame -b:a 192k " +
                    quote(output.getAbsolutePath());

                runOnUiThread(() ->
                    status.setText("Converting audio: " + mode)
                );

                FFmpegKit.executeAsync(command,session -> {
                    runOnUiThread(() -> {
                        processing = false;

                        if(ReturnCode.isSuccess(
                            session.getReturnCode()
                        ) && output.exists() && output.length() > 0) {

                            convertedFile = output;
                            status.setText(
                                "Conversion successful!\n" +
                                "Mode: " + mode +
                                "\nSize: " + output.length()/1024 +
                                " KB\nNow Preview or Save MP3."
                            );
                        } else {
                            status.setText(
                                "Conversion failed. Check audio format " +
                                "or FFmpeg logs."
                            );
                            new AlertDialog.Builder(this)
                                .setTitle("Conversion Error")
                                .setMessage(
                                    session.getFailStackTrace() == null
                                    ? "FFmpeg could not process this file."
                                    : session.getFailStackTrace()
                                )
                                .setPositiveButton("OK",null)
                                .show();
                        }
                    });
                });

            } catch(Exception e) {
                runOnUiThread(() -> {
                    processing = false;
                    status.setText("Error: " + e.getMessage());
                });
            }
        }).start();
    }

    private String quote(String path) {
        return "\"" + path.replace("\"","\\\"") + "\"";
    }

    private void preview() {
        if(convertedFile == null || !convertedFile.exists()) {
            status.setText("Convert audio first.");
            return;
        }

        try {
            if(player != null) {
                player.release();
                player = null;
            }

            player = new MediaPlayer();
            player.setDataSource(convertedFile.getAbsolutePath());

            player.setOnPreparedListener(mp -> {
                mp.start();
                status.setText("Playing converted audio...");
            });

            player.setOnCompletionListener(mp ->
                status.setText("Preview completed.")
            );

            player.prepareAsync();

        } catch(Exception e) {
            status.setText("Preview error: " + e.getMessage());
        }
    }

    private void saveAudio() {
        if(convertedFile == null || !convertedFile.exists()) {
            status.setText("Convert audio first.");
            return;
        }

        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("audio/mpeg");
        intent.putExtra(
            Intent.EXTRA_TITLE,
            "PK_Music_Converted.mp3"
        );

        startActivityForResult(intent,SAVE_AUDIO);
    }

    private void saveFile(Uri destination) {
        if(convertedFile == null || !convertedFile.exists()) return;

        new Thread(() -> {
            try(InputStream in = new FileInputStream(convertedFile);
                OutputStream out =
                    getContentResolver().openOutputStream(destination)) {

                if(out == null) throw new Exception("Cannot save file");

                byte[] buffer = new byte[65536];
                int n;
                while((n = in.read(buffer)) != -1) {
                    out.write(buffer,0,n);
                }

                runOnUiThread(() ->
                    status.setText("MP3 saved successfully!")
                );

            } catch(Exception e) {
                runOnUiThread(() ->
                    status.setText("Save error: " + e.getMessage())
                );
            }
        }).start();
    }

    private void showFiles() {
        String audio = audioUri == null ? "Not selected" : "Selected";
        String video = videoUri == null ? "Not selected" : "Selected";

        new AlertDialog.Builder(this)
            .setTitle("Selected Files")
            .setMessage(
                "Audio: " + audio + "\nVideo: " + video
            )
            .setPositiveButton("OK",null)
            .show();
    }

    @Override
    protected void onDestroy() {
        if(player != null) {
            player.release();
            player = null;
        }
        super.onDestroy();
    }
}
