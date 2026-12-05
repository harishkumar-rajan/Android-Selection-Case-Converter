package com.danielrosehill.selectioncaseconverter;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import java.util.Locale;
import java.util.Random;

public class ConvertCaseActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        CharSequence text = getIntent().getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT);
        boolean readOnly = getIntent().getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false);

        if (text == null || readOnly) {
            finish();
            return;
        }

        final String original = text.toString();
        final String[] options = {
            "UPPERCASE",
            "lowercase",
            "Title Case",
            "Sentence case",
            "ChAoS cAsE"
        };

        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Convert Case")
            .setItems(options, (dialog, which) -> {
                String converted = original;
                switch (which) {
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

                Intent resultIntent = new Intent();
                resultIntent.putExtra(Intent.EXTRA_PROCESS_TEXT, converted);
                setResult(RESULT_OK, resultIntent);
                finish();
            })
            .setOnCancelListener(dialog -> finish())
            .show();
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