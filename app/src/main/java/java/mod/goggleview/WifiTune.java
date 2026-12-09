package mod.goggleview;

import android.content.Context;
import android.content.SharedPreferences;

/* loaded from: classes3.dex */
public final class WifiTune {
    static int ack;
    static int boost;
    static int buf;
    static int exp;
    static int fw;

    static {
        defaults();
    }

    public static long ackMs() {
        return ack;
    }

    public static boolean boostOn() {
        return boost != 0;
    }

    public static int bufBytes() {
        return buf << 20;
    }

    static void defaults() {
        exp = 250;
        ack = 10;
        buf = 8;
        boost = 1;
        fw = 60;
    }

    public static long expireMs() {
        return exp;
    }

    public static long frameWaitMs() {
        return fw;
    }

    static int get(int i) {
        return i == 4 ? fw : i == 0 ? buf : i == 1 ? exp : i == 2 ? ack : boost;
    }

    static String label(int i) {
        StringBuilder sb = new StringBuilder();
        if (i == 0) {
            sb.append("Receive buffer: ");
            sb.append(buf);
            sb.append(" MB");
        } else if (i == 1) {
            sb.append("Loss wait: ");
            sb.append(exp);
            sb.append(" ms");
        } else if (i == 2) {
            sb.append("Resend speed: ");
            int i2 = ack;
            sb.append(i2 <= 10 ? "Fast" : i2 <= 21 ? "Normal" : "Gentle");
        } else {
            sb.append("Wi-Fi performance mode: ");
            sb.append(boost != 0 ? "On" : "Off");
        }
        return sb.toString();
    }

    public static void load(Context context) {
        try {
            SharedPreferences prefs = prefs(context);
            exp = prefs.getInt("wl_exp", exp);
            ack = prefs.getInt("wl_ack", ack);
            buf = prefs.getInt("wl_buf", buf);
            boost = prefs.getInt("wl_boost", boost);
            fw = prefs.getInt("wl_fw", fw);
        } catch (Throwable unused) {
        }
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("goggleview_prefs", 0);
    }

    static void put(int i, int i2) {
        if (i == 4) {
            fw = i2;
            return;
        }
        if (i == 0) {
            buf = i2;
            return;
        }
        if (i == 1) {
            exp = i2;
        } else if (i == 2) {
            ack = i2;
        } else {
            boost = i2;
        }
    }

    public static void save(Context context) {
        try {
            prefs(context).edit().putInt("wl_exp", exp).putInt("wl_ack", ack).putInt("wl_buf", buf).putInt("wl_boost", boost).putInt("wl_fw", fw).commit();
        } catch (Throwable unused) {
        }
    }

    static void step(int i) {
        if (i == 0) {
            int i2 = buf;
            if (i2 == 2) {
                buf = 4;
                return;
            }
            if (i2 == 4) {
                buf = 8;
                return;
            }
            if (i2 == 8) {
                buf = 16;
                return;
            } else if (i2 == 16) {
                buf = 2;
                return;
            } else {
                buf = 2;
                return;
            }
        }
        if (i != 1) {
            if (i != 2) {
                boost ^= 1;
                return;
            }
            int i3 = ack;
            if (i3 == 10) {
                ack = 21;
                return;
            }
            if (i3 == 21) {
                ack = 40;
                return;
            } else if (i3 == 40) {
                ack = 10;
                return;
            } else {
                ack = 10;
                return;
            }
        }
        int i4 = exp;
        if (i4 == 100) {
            exp = 150;
            return;
        }
        if (i4 == 150) {
            exp = 250;
            return;
        }
        if (i4 == 250) {
            exp = 400;
            return;
        }
        if (i4 == 400) {
            exp = 600;
        } else if (i4 == 600) {
            exp = 100;
        } else {
            exp = 100;
        }
    }
}
