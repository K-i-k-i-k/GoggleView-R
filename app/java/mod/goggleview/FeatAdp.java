package mod.goggleview;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import java.util.List;

/* loaded from: classes2.dex */
public class FeatAdp extends ArrayAdapter {
    public int hl;

    public FeatAdp(Context context, int i, List list) {
        super(context, i, list);
        this.hl = -1;
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        View view2 = super.getView(i, view, viewGroup);
        if (this.hl == i) {
            view2.setBackgroundColor(-285239296);
            return view2;
        }
        view2.setBackgroundColor(0);
        return view2;
    }
}
