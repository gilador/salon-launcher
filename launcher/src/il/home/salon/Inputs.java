package il.home.salon;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.media.tv.TvContract;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.net.Uri;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/** The HDMI sockets, and the ways of asking the TV to show one. */
final class Inputs {
    private static final String TAG = "Salon", TV = "com.mediatek.wwtv.tvcenter";

    private Inputs() {}

    /** Slow: reads other apps' labels. Empty when the TV reports none. */
    static List<Ports.Port> query(Context context) {
        ArrayList<String> ids = new ArrayList<String>(), labels = new ArrayList<String>();
        try {
            TvInputManager tv = (TvInputManager) context.getSystemService(Context.TV_INPUT_SERVICE);
            List<TvInputInfo> all = tv == null ? new ArrayList<TvInputInfo>() : tv.getTvInputList();
            HashMap<String, String> devices = new HashMap<String, String>();
            for (TvInputInfo i : all) if (i.getParentId() != null) devices.put(i.getParentId(), label(context, i)); // a device that named itself over HDMI
            for (TvInputInfo i : all) {
                if (i.getParentId() != null || !i.isPassthroughInput() || i.getType() != TvInputInfo.TYPE_HDMI) continue;
                String device = devices.get(i.getId());
                ids.add(i.getId());
                labels.add(device == null ? label(context, i) : device);
                Log.i(TAG, "input " + i.getId() + " \"" + label(context, i) + "\" device " + device);
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "inputs: " + e);
        }
        return Ports.list(ids.toArray(new String[0]), labels.toArray(new String[0]));
    }

    private static String label(Context context, TvInputInfo i) {
        try {
            CharSequence s = i.loadCustomLabel(context);
            if (s == null || s.length() == 0) s = i.loadLabel(context);
            return s == null ? null : s.toString();
        } catch (RuntimeException e) {
            return null;
        }
    }

    /**
     * Tries, in order: whoever handles the input's address, the TV app given that address directly, and
     * the TV app alone. False when none of them would start. id is null to go straight to the last.
     */
    static boolean open(Activity from, String id) {
        PackageManager pm = from.getPackageManager();
        ComponentName tv = tvApp(pm);
        if (id != null) {
            Uri uri = TvContract.buildChannelUriForPassthroughInput(id);
            Intent view = new Intent(Intent.ACTION_VIEW, uri);
            ComponentName handler = null;
            try {
                for (ResolveInfo r : pm.queryIntentActivities(view, PackageManager.MATCH_DEFAULT_ONLY)) {
                    if (!r.activityInfo.exported) continue;
                    boolean own = r.activityInfo.packageName.equals(TV);
                    if (handler == null || own) handler = new ComponentName(r.activityInfo.packageName, r.activityInfo.name);
                    if (own) break;
                }
            } catch (RuntimeException e) {
                Log.w(TAG, "hdmi: asking who handles " + uri + ": " + e);
            }
            if (start(from, view, handler, "1 handler of the address")) return true;
            if (start(from, new Intent(Intent.ACTION_VIEW, uri), tv, "2 TV app with the address")) return true;
        }
        return start(from, new Intent(Intent.ACTION_MAIN), tv, "3 TV app alone");
    }

    private static ComponentName tvApp(PackageManager pm) {
        try {
            Intent i = pm.getLeanbackLaunchIntentForPackage(TV);
            if (i == null) i = pm.getLaunchIntentForPackage(TV);
            if (i != null && i.getComponent() != null) return i.getComponent();
            for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).setPackage(TV), 0)) {
                if (r.activityInfo.exported) return new ComponentName(TV, r.activityInfo.name);
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "hdmi: looking for the TV app: " + e);
        }
        return null;
    }

    private static boolean start(Activity from, Intent intent, ComponentName to, String path) {
        if (to == null) {
            Log.i(TAG, "hdmi path " + path + ": nobody there");
            return false;
        }
        try {
            from.startActivity(intent.setComponent(to).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            Log.i(TAG, "hdmi path " + path + ": started " + to.flattenToShortString() + " " + intent.getDataString());
            return true;
        } catch (RuntimeException e) { // missing, not exported, or guarded by a permission
            Log.w(TAG, "hdmi path " + path + ": " + e);
            return false;
        }
    }
}
