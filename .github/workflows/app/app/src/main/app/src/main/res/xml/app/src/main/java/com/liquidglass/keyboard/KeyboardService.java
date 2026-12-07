
package com.liquidglass.keyboard;

import android.inputmethodservice.InputMethodService;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.os.SystemClock;
import java.util.Locale;

public class KeyboardService extends InputMethodService {

    private LinearLayout keyboard;
    private boolean russian = true;
    private boolean shiftOnce = false;
    private boolean capsLock = false;
    private long lastShiftTap = 0;

    @Override
    public View onCreateInputView() {
        return createKeyboard();
    }

    private View createKeyboard() {
        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setPadding(dp(5), dp(8), dp(5), dp(8));
        keyboard.setBackground(background(0xDD202632, 25));

        TextView title = new TextView(this);
        title.setText("❄ liquid glass");
        title.setTextColor(Color.WHITE);
        title.setTextSize(15);
        title.setGravity(Gravity.CENTER);
        keyboard.addView(title);

        addRow("1234567890");

        addRow(russian
            ? "йцукенгшщзхъ"
            : "qwertyuiop");

        addRow(russian
            ? "фывапролджэ"
            : "asdfghjkl");

        LinearLayout lastRow = new LinearLayout(this);
        lastRow.setGravity(Gravity.CENTER);

        addSpecial(lastRow, "⇧", v -> shift());

        String letters = russian ? "ячсмитьбюё" : "zxcvbnm";

        for (int i = 0; i < letters.length(); i++) {
            String letter = String.valueOf(letters.charAt(i));
            Button button = createButton(letter);
            button.setOnClickListener(v -> typeLetter(letter));
            addButton(lastRow, button, 46);
        }

        addSpecial(lastRow, "⌫", v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                ic.deleteSurroundingText(1, 0);
            }
        });

        keyboard.addView(lastRow);

        LinearLayout symbols = new LinearLayout(this);
        symbols.setGravity(Gravity.CENTER);

        addSpecial(symbols, "🌐", v -> {
            russian = !russian;
            setInputView(createKeyboard());
        });

        addSpecial(symbols, "😊", v -> commit("😀😂🥰❤️✨"));

        addSpecial(symbols, ".,?!", v -> commit("."));

        addSpecial(symbols, "пробел", v -> commit(" "));

        addSpecial(symbols, "↵", v -> commit("\n"));

        keyboard.addView(symbols);

        return keyboard;
    }

    private void shift() {
        long now = SystemClock.elapsedRealtime();

        if (capsLock) {
            capsLock = false;
            shiftOnce = false;
        } else if (shiftOnce && now - lastShiftTap < 500) {
            capsLock = true;
            shiftOnce = false;
        } else {
            shiftOnce = true;
        }

        lastShiftTap = now;
        setInputView(createKeyboard());
    }

    private void typeLetter(String letter) {
        String output = letter;

        if (shiftOnce || capsLock) {
            output = letter.toUpperCase(Locale.ROOT);
        }

        commit(output);

        if (shiftOnce && !capsLock) {
            shiftOnce = false;
            setInputView(createKeyboard());
        }
    }

    private void addRow(String letters) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);

        for (int i = 0; i < letters.length(); i++) {
            String letter = String.valueOf(letters.charAt(i));
            Button button = createButton(letter);
            button.setOnClickListener(v -> typeLetter(letter));
            addButton(row, button, 46);
        }

        keyboard.addView(row);
    }

    private void addSpecial(
        LinearLayout row,
        String text,
        View.OnClickListener listener
    ) {
        Button button = createButton(text);
        button.setTextSize(13);

        if (text.equals("⇧")) {
            button.setBackground(background(
                shiftOnce || capsLock
                    ? 0xFF5279B9
                    : 0xAA65758A,
                13
            ));
        }

        addButton(row, button, 48);
        button.setOnClickListener(listener);
    }

    private void addButton(
        LinearLayout row,
        Button button,
        int height
    ) {
        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                0, dp(height), 1
            );

        params.setMargins(dp(2), dp(3), dp(2), dp(3));
        row.addView(button, params);
    }

    private Button createButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setTextSize(17);
        button.setAllCaps(false);
        button.setPadding(0, 0, 0, 0);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setBackground(background(0xAA65758A, 13));
        return button;
    }

    private void commit(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.commitText(text, 1);
        }
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        drawable.setStroke(dp(1), 0x66FFFFFF);
        return drawable;
    }

    private int dp(int value) {
        return (int) (
            value * getResources()
                .getDisplayMetrics().density + 0.5f
        );
    }
}
