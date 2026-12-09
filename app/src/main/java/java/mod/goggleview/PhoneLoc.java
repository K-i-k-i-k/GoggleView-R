package mod.goggleview;

import android.app.Activity;
import android.content.Context;
import android.hardware.GeomagneticField;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.view.WindowManager;

/* loaded from: classes3.dex */
public final class PhoneLoc implements LocationListener, SensorEventListener {
    private static float acc;
    private static boolean asked;
    private static Context ctx;
    private static float decl;
    private static float gpsBrg;
    private static long gpsBrgT;
    private static boolean hasFix;
    private static float hdg;
    private static PhoneLoc inst;
    private static long lastGps;
    private static double lat;
    private static double lon;
    private static int n;
    private static boolean started;
    private static boolean want;

    public static void clear() {
        hasFix = false;
        n = 0;
        lat = 0.0d;
        lon = 0.0d;
    }

    public static void fsChanged(Context context, boolean z) {
        if (!z) {
            want = false;
            return;
        }
        if (context == null) {
            return;
        }
        ctx = context;
        want = true;
        hdg = -1.0f;
        gpsBrg = -1.0f;
        if (hasPerm(context)) {
            register();
        } else {
            if (asked || !(context instanceof Activity)) {
                return;
            }
            asked = true;
            try {
                ((Activity) context).requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"}, 4711);
            } catch (Throwable unused) {
            }
        }
    }

    private static boolean hasPerm(Context context) {
        return context.checkSelfPermission("android.permission.ACCESS_FINE_LOCATION") == 0 || context.checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION") == 0;
    }

    private static Location lk(LocationManager locationManager, String str) {
        try {
            return locationManager.getLastKnownLocation(str);
        } catch (Throwable unused) {
            return null;
        }
    }

    public static void overlay(Context context, boolean z) {
        if (!z) {
            stop();
        } else if (context != null) {
            ctx = context;
            if (hasPerm(context)) {
                register();
            }
        }
    }

    private static void register() {
        Context context;
        if (started || (context = ctx) == null) {
            return;
        }
        PhoneLoc phoneLoc = inst;
        if (phoneLoc == null) {
            phoneLoc = new PhoneLoc();
            inst = phoneLoc;
        }
        started = true;
        Looper mainLooper = Looper.getMainLooper();
        PhoneLoc phoneLoc2 = phoneLoc;
        try {
            ((LocationManager) context.getSystemService("location")).requestLocationUpdates("gps", 1000L, 0.0f, phoneLoc2, mainLooper);
        } catch (Throwable unused) {
        }
        try {
            ((LocationManager) context.getSystemService("location")).requestLocationUpdates("network", 1000L, 0.0f, phoneLoc2, mainLooper);
        } catch (Throwable unused2) {
        }
        req(context, phoneLoc, "fused");
        req(context, phoneLoc, "passive");
        try {
            LocationManager locationManager = (LocationManager) context.getSystemService("location");
            Location lastKnownLocation = locationManager.getLastKnownLocation("gps");
            if (lastKnownLocation == null && (lastKnownLocation = locationManager.getLastKnownLocation("network")) == null && (lastKnownLocation = lk(locationManager, "fused")) == null) {
                lastKnownLocation = lk(locationManager, "passive");
            }
            if (lastKnownLocation != null) {
                take(lastKnownLocation);
            }
        } catch (Throwable unused3) {
        }
        try {
            SensorManager sensorManager = (SensorManager) context.getSystemService("sensor");
            Sensor defaultSensor = sensorManager.getDefaultSensor(11);
            if (defaultSensor != null) {
                sensorManager.registerListener(phoneLoc, defaultSensor, 2);
            }
        } catch (Throwable unused4) {
        }
    }

    private static void req(Context context, PhoneLoc phoneLoc, String str) {
        try {
            ((LocationManager) context.getSystemService("location")).requestLocationUpdates(str, 1000L, 0.0f, phoneLoc, Looper.getMainLooper());
        } catch (Throwable unused) {
        }
    }

    public static String snapshot() {
        if (!want) {
            return "";
        }
        if (!started) {
            Context context = ctx;
            if (context == null || !hasPerm(context)) {
                return "";
            }
            register();
        }
        if (!hasFix) {
            return "";
        }
        float f = hdg;
        if (f < 0.0f) {
            if (System.currentTimeMillis() - gpsBrgT <= 5000) {
                f = gpsBrg;
            }
        }
        return lat + "," + lon + "," + acc + "," + f + "," + n;
    }

    public static void stop() {
        want = false;
        started = false;
        hasFix = false;
        hdg = -1.0f;
        gpsBrg = -1.0f;
        Context context = ctx;
        PhoneLoc phoneLoc = inst;
        if (context == null || phoneLoc == null) {
            return;
        }
        try {
            ((LocationManager) context.getSystemService("location")).removeUpdates(phoneLoc);
        } catch (Throwable unused) {
        }
        try {
            ((SensorManager) context.getSystemService("sensor")).unregisterListener(phoneLoc);
        } catch (Throwable unused2) {
        }
    }

    private static void take(Location location) {
        long currentTimeMillis = System.currentTimeMillis();
        if ("gps".equals(location.getProvider())) {
            lastGps = currentTimeMillis;
        } else if (currentTimeMillis - lastGps < 10000) {
            return;
        }
        double latitude = location.getLatitude();
        lat = latitude;
        double longitude = location.getLongitude();
        lon = longitude;
        acc = location.getAccuracy();
        hasFix = true;
        n++;
        if (location.hasBearing() && location.hasSpeed() && location.getSpeed() >= 1.5f) {
            gpsBrg = location.getBearing();
            gpsBrgT = currentTimeMillis;
        }
        try {
            decl = new GeomagneticField((float) latitude, (float) longitude, (float) location.getAltitude(), currentTimeMillis).getDeclination();
        } catch (Throwable unused) {
        }
    }

    @Override // android.hardware.SensorEventListener
    public void onAccuracyChanged(Sensor sensor, int i) {
    }

    @Override // android.location.LocationListener
    public void onLocationChanged(Location location) {
        if (location != null) {
            take(location);
        }
    }

    @Override // android.location.LocationListener
    public void onProviderDisabled(String str) {
    }

    @Override // android.location.LocationListener
    public void onProviderEnabled(String str) {
    }

    @Override // android.hardware.SensorEventListener
    public void onSensorChanged(SensorEvent sensorEvent) {
        int i;
        int i2;
        try {
            float[] fArr = sensorEvent.values;
            int length = fArr.length;
            if (length > 4) {
                length = 4;
            }
            float[] fArr2 = new float[length];
            System.arraycopy(fArr, 0, fArr2, 0, length);
            float[] fArr3 = new float[9];
            SensorManager.getRotationMatrixFromVector(fArr3, fArr2);
            Context context = ctx;
            int rotation = context != null ? ((WindowManager) context.getSystemService("window")).getDefaultDisplay().getRotation() : 0;
            if (rotation == 1) {
                i = 2;
                i2 = 129;
            } else if (rotation == 2) {
                i = 129;
                i2 = 130;
            } else if (rotation == 3) {
                i = 130;
                i2 = 1;
            } else {
                i = 1;
                i2 = 2;
            }
            float[] fArr4 = new float[9];
            SensorManager.remapCoordinateSystem(fArr3, i, i2, fArr4);
            SensorManager.getOrientation(fArr4, new float[3]);
            hdg = ((((float) Math.toDegrees(r7[0])) + decl) + 360.0f) % 360.0f;
        } catch (Throwable unused) {
        }
    }

    @Override // android.location.LocationListener
    public void onStatusChanged(String str, int i, Bundle bundle) {
    }
}
