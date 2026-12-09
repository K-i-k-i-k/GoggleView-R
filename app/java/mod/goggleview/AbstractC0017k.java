package mod.goggleview;

import android.hardware.usb.UsbAccessory;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import mod.goggleview.AbstractC0017k;

/* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
/* renamed from: mod.goggleview.k, reason: case insensitive filesystem */
/* loaded from: classes3.dex */
public abstract class AbstractC0017k {

    /* compiled from: r8-map-id-d55b1c523506791779b83b9eebc1349d0cd5ef53a30d6fbe66068e4bfd687877 */
    /* renamed from: mod.goggleview.k$a */
    public static final class a {

        /* renamed from: a, reason: collision with root package name */
        public final UsbInterface f75a;
        public final UsbEndpoint b;
        public final int c;

        a(UsbInterface usbInterface, UsbEndpoint usbEndpoint, int i) {
            this.f75a = usbInterface;
            this.b = usbEndpoint;
            this.c = i;
        }
    }

    public static /* synthetic */ boolean a(UsbDevice usbDevice) {
        return (p(usbDevice) && j(usbDevice)) ? false : true;
    }

    public static String c(UsbAccessory usbAccessory) {
        if (usbAccessory == null) {
            return null;
        }
        return d(usbAccessory.getManufacturer(), usbAccessory.getModel(), usbAccessory.getDescription(), usbAccessory.getVersion(), usbAccessory.getUri());
    }

    static String d(String str, String str2, String str3, String str4, String str5) {
        return r(str) + (char) 31 + r(str2) + (char) 31 + r(str3) + (char) 31 + r(str4) + (char) 31 + r(str5);
    }

    public static String e(UsbAccessory usbAccessory) {
        if (usbAccessory == null) {
            return "no USB accessory";
        }
        return "manufacturer=" + r(usbAccessory.getManufacturer()) + " model=" + r(usbAccessory.getModel()) + " version=" + r(usbAccessory.getVersion());
    }

    public static String f(UsbDevice usbDevice) {
        if (usbDevice == null) {
            return "no USB device";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("vid=0x");
        sb.append(l(usbDevice.getVendorId()));
        sb.append(" pid=0x");
        sb.append(l(usbDevice.getProductId()));
        sb.append(" name=");
        sb.append(usbDevice.getDeviceName());
        sb.append(" product=");
        sb.append(r(usbDevice.getProductName()));
        sb.append(" interfaces=");
        sb.append(usbDevice.getInterfaceCount());
        sb.append(p(usbDevice) ? " DJI" : "");
        return sb.toString();
    }

    public static String g(a aVar) {
        if (aVar == null) {
            return "no bulk-in endpoint";
        }
        UsbEndpoint usbEndpoint = aVar.b;
        return "if=" + aVar.f75a.getId() + " class=0x" + k(aVar.f75a.getInterfaceClass()) + " ep=0x" + k(usbEndpoint.getAddress()) + " maxPacket=" + usbEndpoint.getMaxPacketSize();
    }

    public static UsbAccessory h(UsbManager usbManager) {
        UsbAccessory[] accessoryList;
        if (usbManager == null || (accessoryList = usbManager.getAccessoryList()) == null) {
            return null;
        }
        for (UsbAccessory usbAccessory : accessoryList) {
            if (n(usbAccessory)) {
                return usbAccessory;
            }
        }
        return null;
    }

    public static List i(UsbManager usbManager) {
        ArrayList arrayList = new ArrayList(usbManager.getDeviceList().values());
        arrayList.removeIf(new Predicate() { // from class: a.h
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return AbstractC0017k.a((UsbDevice) obj);
            }
        });
        arrayList.sort(new Comparator() { // from class: a.i
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                int compare;
                compare = Integer.compare(AbstractC0017k.t((UsbDevice) obj2), AbstractC0017k.t((UsbDevice) obj));
                return compare;
            }
        });
        return arrayList;
    }

    public static boolean j(UsbDevice usbDevice) {
        return u(usbDevice, a.F.OSD) != null;
    }

    private static String k(int i) {
        return String.format("%02X", Integer.valueOf(i & 255));
    }

    private static String l(int i) {
        return String.format("%04X", Integer.valueOf(i & 65535));
    }

    private static boolean m(String str) {
        return "C5".equals(r(str).trim().toUpperCase(Locale.ROOT));
    }

    public static boolean n(UsbAccessory usbAccessory) {
        return usbAccessory != null && o(usbAccessory.getManufacturer(), usbAccessory.getModel(), usbAccessory.getDescription());
    }

    static boolean o(String str, String str2, String str3) {
        String upperCase = (r(str) + " " + r(str2) + " " + r(str3)).toUpperCase(Locale.ROOT);
        if (upperCase.contains("VIRTUAL JOYSTICK")) {
            return false;
        }
        return upperCase.contains("DJI") || upperCase.contains("COM.DJI.");
    }

    public static boolean p(UsbDevice usbDevice) {
        return usbDevice != null && q(usbDevice.getVendorId(), usbDevice.getProductName());
    }

    static boolean q(int i, String str) {
        return i == 11427 && !m(str);
    }

    private static String r(String str) {
        return str == null ? "" : str;
    }

    public static boolean s(UsbAccessory usbAccessory, UsbAccessory usbAccessory2) {
        return usbAccessory == usbAccessory2 ? usbAccessory != null : (usbAccessory == null || usbAccessory2 == null || !c(usbAccessory).equals(c(usbAccessory2))) ? false : true;
    }

    private static int t(UsbDevice usbDevice) {
        int i = p(usbDevice) ? 1000 : 0;
        if (j(usbDevice)) {
            i += 100;
        }
        return i + usbDevice.getInterfaceCount();
    }

    public static a u(UsbDevice usbDevice, a.F f) {
        if (usbDevice == null) {
            return null;
        }
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < usbDevice.getInterfaceCount(); i++) {
            UsbInterface usbInterface = usbDevice.getInterface(i);
            for (int i2 = 0; i2 < usbInterface.getEndpointCount(); i2++) {
                UsbEndpoint endpoint = usbInterface.getEndpoint(i2);
                if (endpoint.getDirection() == 128 && endpoint.getType() == 2) {
                    arrayList.add(new a(usbInterface, endpoint, i2));
                }
            }
        }
        if (arrayList.isEmpty()) {
            return null;
        }
        return (a) arrayList.get(Math.min(f.b(), arrayList.size() - 1));
    }
}
