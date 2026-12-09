package mod.goggleview;

import android.R;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListPopupWindow;
import android.widget.ListView;
import android.widget.PopupMenu;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/* loaded from: classes2.dex */
public class FeatMenu implements Runnable, AdapterView.OnItemClickListener, AdapterView.OnItemLongClickListener, View.OnTouchListener {
    private MainActivity act;
    private FeatAdp adp;
    private int drag = -1;
    private ArrayList keys;
    private ArrayList labels;
    private ListView lv;
    private ListPopupWindow pop;

    public FeatMenu(MainActivity mainActivity) {
        this.act = mainActivity;
    }

    private void commit() {
        ArrayList order = order();
        ArrayList arrayList = this.keys;
        int size = order.size();
        int i = 0;
        for (int i2 = 0; i2 < size; i2++) {
            if (visible((String) order.get(i2)) && i < arrayList.size()) {
                order.set(i2, arrayList.get(i));
                i++;
            }
        }
        save(order);
    }

    private void go(String str) {
        MainActivity mainActivity = this.act;
        if ("WebRTC".equals(str)) {
            WebRtcPanel.show(mainActivity);
            return;
        }
        if ("Map Overlay".equals(str)) {
            GvMap.toggle(mainActivity);
            return;
        }
        if ("Replay Before Loss".equals(str)) {
            GvRec.toggleRbl(mainActivity);
            return;
        }
        if ("RTMP Scanner".equals(str)) {
            RtmpCli.showPanel(mainActivity);
        } else if ("Waiting Feed".equals(str)) {
            WaitFeed.show(mainActivity);
        } else {
            WifiSet.show(mainActivity);
        }
    }

    private CharSequence label(String str) {
        MainActivity mainActivity = this.act;
        if ("WebRTC".equals(str)) {
            return WebRtcGlue.label();
        }
        if ("Map Overlay".equals(str)) {
            return a.y.tint(GvMap.labelOverlay(mainActivity));
        }
        if ("Replay Before Loss".equals(str)) {
            return a.y.tint(GvRec.labelRbl(mainActivity));
        }
        if ("RTMP Scanner".equals(str)) {
            return a.y.tint(RtmpCli.label(mainActivity));
        }
        if ("Waiting Feed".equals(str)) {
            return a.y.tint(WaitFeed.mode(mainActivity) != 0 ? "Waiting Feed ☑" : "Waiting Feed");
        }
        return a.y.tint("Wi-Fi Liveview ☑");
    }

    private void open() {
        View view = a.y.lastAnchor;
        if (view == null) {
            return;
        }
        MainActivity mainActivity = this.act;
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        arrayList2.add("◂  Back");
        ArrayList order = order();
        int size = order.size();
        for (int i = 0; i < size; i++) {
            String str = (String) order.get(i);
            if (visible(str)) {
                arrayList.add(str);
                arrayList2.add(label(str));
            }
        }
        this.keys = arrayList;
        this.labels = arrayList2;
        ListPopupWindow listPopupWindow = new ListPopupWindow(mainActivity, null, R.attr.popupMenuStyle);
        this.pop = listPopupWindow;
        FeatAdp featAdp = new FeatAdp(mainActivity, R.layout.simple_list_item_1, arrayList2);
        this.adp = featAdp;
        listPopupWindow.setAdapter(featAdp);
        listPopupWindow.setAnchorView(view);
        listPopupWindow.setContentWidth((int) (mainActivity.getResources().getDisplayMetrics().density * 240.0f));
        listPopupWindow.setModal(true);
        listPopupWindow.setOnItemClickListener(this);
        listPopupWindow.show();
        listPopupWindow.clearListSelection();
        ListView listView = listPopupWindow.getListView();
        if (listView != null) {
            this.lv = listView;
            StateListDrawable stateListDrawable = new StateListDrawable();
            stateListDrawable.addState(new int[]{R.attr.state_pressed}, new ColorDrawable(587202559));
            listView.setSelector(stateListDrawable);
            listView.setOnItemLongClickListener(this);
            listView.setOnTouchListener(this);
        }
    }

    private ArrayList order() {
        ArrayList arrayList = new ArrayList();
        List asList = Arrays.asList("WebRTC", "Map Overlay", "Replay Before Loss", "Wi-Fi Liveview");
        for (String str : this.act.getSharedPreferences("goggleview_prefs", 0).getString("feat_order", "").split(",")) {
            if (asList.contains(str) && !arrayList.contains(str)) {
                arrayList.add(str);
            }
        }
        int size = asList.size();
        for (int i = 0; i < size; i++) {
            Object obj = asList.get(i);
            if (!arrayList.contains(obj)) {
                arrayList.add(obj);
            }
        }
        return arrayList;
    }

    private void save(ArrayList arrayList) {
        SharedPreferences.Editor edit = this.act.getSharedPreferences("goggleview_prefs", 0).edit();
        if (arrayList == null) {
            edit.remove("feat_order");
        } else {
            edit.putString("feat_order", TextUtils.join(",", arrayList));
        }
        edit.apply();
    }

    public static void show(MainActivity mainActivity) {
        View view = a.y.lastAnchor;
        if (view != null) {
            PopupMenu popupMenu = a.y.lastPopup;
            if (popupMenu != null) {
                popupMenu.dismiss();
            }
            view.postDelayed(new FeatMenu(mainActivity), 120L);
        }
    }

    private boolean visible(String str) {
        if ("Wi-Fi Liveview".equals(str)) {
            return this.act.wifiLive();
        }
        return true;
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView adapterView, View view, int i, long j) {
        this.pop.dismiss();
        if (i == 0) {
            a.y.back();
            return;
        }
        int i2 = i - 1;
        if (i2 < this.keys.size()) {
            go((String) this.keys.get(i2));
        }
    }

    @Override // android.widget.AdapterView.OnItemLongClickListener
    public boolean onItemLongClick(AdapterView adapterView, View view, int i, long j) {
        if (i == 0) {
            return true;
        }
        this.drag = i;
        this.lv.requestDisallowInterceptTouchEvent(true);
        FeatAdp featAdp = this.adp;
        featAdp.hl = i;
        featAdp.notifyDataSetChanged();
        view.performHapticFeedback(0);
        return true;
    }

    @Override // android.view.View.OnTouchListener
    public boolean onTouch(View view, MotionEvent motionEvent) {
        int i = this.drag;
        if (i < 1) {
            return false;
        }
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked != 2) {
            if (actionMasked == 1 || actionMasked == 3) {
                this.drag = -1;
                FeatAdp featAdp = this.adp;
                featAdp.hl = -1;
                featAdp.notifyDataSetChanged();
                MotionEvent obtain = MotionEvent.obtain(motionEvent);
                obtain.setAction(3);
                this.lv.onTouchEvent(obtain);
                obtain.recycle();
                commit();
            }
            return true;
        }
        int pointToPosition = this.lv.pointToPosition((int) motionEvent.getX(), (int) motionEvent.getY());
        if (pointToPosition >= 1 && pointToPosition != i && pointToPosition < this.labels.size()) {
            Collections.swap(this.labels, i, pointToPosition);
            Collections.swap(this.keys, i - 1, pointToPosition - 1);
            FeatAdp featAdp2 = this.adp;
            featAdp2.hl = pointToPosition;
            featAdp2.notifyDataSetChanged();
            this.drag = pointToPosition;
        }
        return true;
    }

    @Override // java.lang.Runnable
    public void run() {
        open();
    }
}
