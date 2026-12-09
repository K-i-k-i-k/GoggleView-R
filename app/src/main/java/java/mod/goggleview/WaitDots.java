package mod.goggleview;

import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.widget.TextView;

/* loaded from: classes3.dex */
final class WaitDots implements Runnable {

    /* renamed from: a, reason: collision with root package name */
    private final TextView f56a;
    private int b;

    public WaitDots(TextView textView) {
        this.f56a = textView;
    }

    @Override // java.lang.Runnable
    public void run() {
        TextView textView = this.f56a;
        if (textView.getText().toString().startsWith("Waiting for Video Feed")) {
            int i = (this.b + 1) & 3;
            this.b = i;
            SpannableString spannableString = new SpannableString("Waiting for Video Feed...");
            if (i < 3) {
                spannableString.setSpan(new ForegroundColorSpan(0), i + 22, 25, 33);
            }
            textView.setText(spannableString);
        }
        textView.postDelayed(this, 400L);
    }
}
