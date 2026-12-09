package a;

import android.content.SharedPreferences;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Field;
import mod.goggleview.MainActivity;

/* JADX WARN: Classes with same name are omitted:
  classes3.dex
 */
/* loaded from: classes.dex */
public final class y implements View.OnClickListener {
    public static View lastAnchor;
    public static PopupMenu lastPopup;
    static y lastY;

    /* renamed from: a, reason: collision with root package name */
    MainActivity f25a;
    int n;
    TextView row;

    public y(MainActivity mainActivity) {
        this.f25a = mainActivity;
    }

    public static void back() {
        View view = lastAnchor;
        if (view != null) {
            view.postDelayed(new GvBack(), 200L);
        }
    }

    private static CharSequence features() {
        return "Features";
    }

    private void install(ViewGroup viewGroup) {
        MainActivity mainActivity = this.f25a;
        TextView textView = new TextView(mainActivity);
        String string = mainActivity.getString(z.f26a);
        string.substring(string.indexOf(32) + 1);
        textView.setText("Build v0.1.8");
        textView.setTextColor(-5592406);
        textView.setTextSize(14.0f);
        textView.setPadding(0, 8, 0, 8);
        textView.setGravity(16);
        viewGroup.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
        textView.setOnClickListener(this);
        this.row = textView;
    }

    private boolean logOn() {
        return prefs().getBoolean("dev_log", false);
    }

    private void menu(View view) {
        lastAnchor = view;
        lastY = this;
        PopupMenu popupMenu = lastPopup;
        if (popupMenu != null) {
            popupMenu.dismiss();
        }
        final MainActivity mainActivity = this.f25a;
        PopupMenu popupMenu2 = new PopupMenu(mainActivity, view);
        lastPopup = popupMenu2;
        Menu menu = popupMenu2.getMenu();
        menu.addSubMenu(features());
        if (logOn()) {
            menu.add("Log (save) ");
        }
        menu.add("About");
        menu.add("Exit");
        popupMenu2.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() { // from class: a.w
            @Override // android.widget.PopupMenu.OnMenuItemClickListener
            public final boolean onMenuItemClick(MenuItem menuItem) {
                boolean a1;
                a1 = MainActivity.this.a1(menuItem);
                return a1;
            }
        });
        popupMenu2.show();
    }

    private SharedPreferences prefs() {
        return this.f25a.getSharedPreferences("goggleview_prefs", 0);
    }

    public static void reopen() {
        y yVar = lastY;
        View view = lastAnchor;
        if (yVar == null || view == null) {
            return;
        }
        yVar.menu(view);
    }

    private boolean shown() {
        Field declaredField = this.f25a.getClass().getDeclaredField("w");
        declaredField.setAccessible(true);
        Object obj = declaredField.get(this.f25a);
        if (obj != null) {
            return "CONNECTION".contentEquals(((TextView) obj).getText());
        }
        return true;
    }

    private void tap() {
        String str;
        int i = this.n + 1;
        this.n = i;
        if (i >= 10) {
            SharedPreferences prefs = prefs();
            if (prefs.getBoolean("dev_log", false)) {
                str = "Log menu is already enabled";
            } else {
                SharedPreferences.Editor edit = prefs.edit();
                edit.putBoolean("dev_log", true);
                edit.apply();
                str = "Log menu enabled";
            }
            Toast.makeText(this.f25a, str, 0).show();
        }
    }

    public static CharSequence tint(String str) {
        int indexOf = str.indexOf(9745);
        if (indexOf < 0) {
            return str;
        }
        SpannableString spannableString = new SpannableString(str);
        spannableString.setSpan(new ForegroundColorSpan(-23552), indexOf - 1, indexOf + 1, 33);
        return spannableString;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view instanceof ViewGroup) {
            install((ViewGroup) view);
        } else if (view == this.row) {
            tap();
        } else {
            menu(view);
        }
    }
}
