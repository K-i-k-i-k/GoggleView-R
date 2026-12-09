package mod.goggleview;

import android.app.AlertDialog;
import android.graphics.Typeface;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

/** Small UI helpers shared by dialogs. */
public final class UiUtil {
    private UiUtil() {
    }

    /** Makes the positive button and the title of a dialog bold. */
    public static void bold(AlertDialog alertDialog) {
        Typeface typeface = Typeface.DEFAULT_BOLD;
        Button button = alertDialog.getButton(-1);
        if (button != null) {
            button.setTypeface(typeface);
        }
        int identifier = alertDialog.getContext().getResources().getIdentifier("alertTitle", "id", "android");
        if (identifier != 0) {
            View findViewById = alertDialog.findViewById(identifier);
            if (findViewById instanceof TextView) {
                ((TextView) findViewById).setTypeface(typeface);
            }
        }
    }
}
