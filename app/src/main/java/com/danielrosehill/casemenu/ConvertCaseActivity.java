package com.danielrosehill.casemenu;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.PopupMenu;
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
            readOnly = true; // Share intents always copy to clipboard
        }

        if (text == null || text.length() == 0) {
            finish();
            return;
        }

        final String original = text.toString();
        final boolean shouldCopyToClipboard = !isProcessText || readOnly;

        // Invisible centered anchor so PopupMenu renders like a native floating context menu
        FrameLayout root = new FrameLayout(this);
        View anchor = new View(this);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(1, 1, Gravity.CENTER);
        root.addView(anchor, params);
        setContentView(root);

        anchor.post(() -> {
            PopupMenu popup = new PopupMenu(this, anchor);
            popup.getMenu().add(0, 0, 0, "UPPERCASE");
            popup.getMenu().add(0, 1, 1, "lowercase");
            popup.getMenu().add(0, 2, 2, "Title Case");
            popup.getMenu().add(0, 3, 3, "Sentence case");
            popup.getMenu().add(0, 4, 4, "ChAoS cAsE");

            popup.setOnMenuItemClickListener(item -> {
                String converted = original;
                switch (item.getItemId()) {
                    case 0:
                        converted = original.toUpperCase(Locale.getDefault());
                        break;
                    case 1:
                        converted = original.toLowerCase(Locale.getDefault());
                        break;
                    case 2:
                        converted = toTitleCase(original);
                        break;
                    case 3:
                        converted = toSentenceCase(original);
                        break;
                    case 4:
                        converted = toChaosCase(original);
                        break;
                }

                if (shouldCopyToClipboard) {
                    ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (clipboard != null) {
                        clipboard.setPrimaryClip(ClipData.newPlainText("Converted Text", converted));
                        Toast.makeText(this, "Copied: " + converted, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra(Intent.EXTRA_PROCESS_TEXT, converted);
                    setResult(RESULT_OK, resultIntent);
                }

                finish();
                return true;
            });

            popup.setOnDismissListener(menu -> finish());
            popup.show();
        });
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