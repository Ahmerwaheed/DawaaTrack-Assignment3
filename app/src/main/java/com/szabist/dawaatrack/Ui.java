package com.szabist.dawaatrack;

import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/** Small UI helpers shared by all screens. */
public final class Ui {

    private Ui() {
    }

    /** Draws the app behind the system bars (mandatory on Android 15). */
    public static void enableEdgeToEdge(AppCompatActivity activity) {
        EdgeToEdge.enable(activity);
    }

    /**
     * Pads {@code view} by the system bar / cutout / keyboard insets so that
     * content never hides behind them. Left and right are always applied.
     */
    public static void applyInsets(View view, boolean top, boolean bottom) {
        final int left = view.getPaddingLeft();
        final int topPad = view.getPaddingTop();
        final int right = view.getPaddingRight();
        final int bottomPad = view.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(left + bars.left,
                    top ? topPad + bars.top : topPad,
                    right + bars.right,
                    bottom ? bottomPad + bars.bottom : bottomPad);
            return insets;
        });
        ViewCompat.requestApplyInsets(view);
    }

    /** Trimmed text of a TextView/EditText, never null. */
    public static String text(TextView view) {
        CharSequence value = view.getText();
        return value == null ? "" : value.toString().trim();
    }

    /** Untrimmed text (used for passwords), never null. */
    public static String raw(TextView view) {
        CharSequence value = view.getText();
        return value == null ? "" : value.toString();
    }
}
