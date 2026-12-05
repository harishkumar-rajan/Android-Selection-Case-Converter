package com.danielrosehill.casemenu;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import java.util.Locale;
import java.util.Random;

public class ConvertCaseActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = getIntent();
        String action = intent.getAction();
        CharSequence text = null;
        boolean isProcessText = Intent.ACTION_PROCESS_TEXT.equals(action);
        boolean readOnly = false;

        if (isProcessText) {
            text = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT);
            readOnly = intent.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false);
        } else if (Intent.ACTION_SEND.equals(action)) {
            text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            readOnly = true;
        }

        if (text == null || text.length() == 0) {
            finish();
            return;
        }

        final String original = text.toString();
        final boolean shouldCopyToClipboard = !isProcessText || readOnly;

        final String[] convertedOptions = {
            original.toUpperCase(Locale.getDefault()),
            original.toLowerCase(Locale.getDefault()),
            toTitleCase(original),
            toSentenceCase(original),
            toChaosCase(original)
        };

        // Show a short preview of each converted option (max 32 chars)
        final String[] displayLabels = new String[5];
        String[] caseNames = {"UPPERCASE", "lowercase", "Title Case", "Sentence case", "ChAoS cAsE"};
        for (int i = 0; i < 5; i++) {
            String preview = convertedOptions[i].replace("\n", " ");
            if (preview.length() > 28) {
                preview = preview.substring(0, 28) + "…";
            }
            displayLabels[i] = caseNames[i] + "   (" + preview + ")";
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            android.R.layout.simple_list_item_1,
            displayLabels
        );

        AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Convert Case")
            .setAdapter(adapter, (d, which) -> {
                String chosen = convertedOptions[which];

                if (shouldCopyToClipboard) {
                    ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (clipboard != null) {
                        clipboard.setPrimaryClip(ClipData.newPlainText("Converted Text", chosen));
                        Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra(Intent.EXTRA_PROCESS_TEXT, chosen);
                    setResult(RESULT_OK, resultIntent);
                }
                finish();
            })
            .setOnCancelListener(d -> finish())
            .create();

        // Anchor the dialog neatly at the bottom like a native Android bottom sheet
        Window window = dialog.getWindow();
        if (window != null) {
            WindowManager.LayoutParams params = window.getAttributes();
            params.gravity = Gravity.BOTTOM;
            params.y = 48; // slight margin above the bottom navigation bar
            window.setAttributes(params);
        }

        dialog.show();
    }

    private String toTitleCase(String input) {
        String lower = input.toLowerCase(Locale.getDefault());
        StringBuilder result = new StringBuilder(lower.length());
        boolean capitalizeNext = true;

        for (char c : lower.toCharArray()) {
            if (Character.isWhitespace(c) || c == '-' || c == '/') {
                capitalizeNext = true;
                result.append(c);
            } else if (capitalizeNext && Character.isLetter(c)) {
                result.append(Character.toTitleCase(c));
                capitalizeNext = false;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private String toSentenceCase(String input) {
        String lower = input.toLowerCase(Locale.getDefault());
        StringBuilder result = new StringBuilder(lower.length());
        boolean capitalizeNext = true;

        for (char c : lower.toCharArray()) {
            if (c == '.' || c == '!' || c == '?') {
                capitalizeNext = true;
                result.append(c);
            } else if (capitalizeNext && Character.isLetter(c)) {
                result.append(Character.toUpperCase(c));
                capitalizeNext = false;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private String toChaosCase(String input) {
        Random random = new Random();
        StringBuilder result = new StringBuilder(input.length());
        for (char c : input.toCharArray()) {
            if (Character.isLetter(c)) {
                result.append(random.nextBoolean()
                    ? Character.toUpperCase(c)
                    : Character.toLowerCase(c));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
}