package il.home.salon;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;

/**
 * The plain screen shown when the ordinary one keeps failing. Shares only the words with it, on purpose: standard
 * buttons only, no pictures, no network, no saved settings.
 */
public final class SafeActivity extends Activity {
    private static final String GOOGLE = "com.google.android.tvlauncher";
    private static final int COLS = 4;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        Words.use("", Collections.singletonList(getResources().getConfiguration().getLocales().get(0)));
        Words words = Words.now;
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(words.rtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        page.setPadding(dp(48), dp(32), dp(48), dp(32));

        page.addView(text(words.safeTitle, 30));
        page.addView(text(words.safeText, 17));

        LinearLayout tools = line(page);
        Button again = add(tools, words.safeRetry, new View.OnClickListener() {
            @Override public void onClick(View v) {
                Safety.of(SafeActivity.this).retry();
                startActivity(new Intent(SafeActivity.this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                finish();
            }
        });
        add(tools, words.safeGoogle, new View.OnClickListener() {
            @Override public void onClick(View v) {
                // its page in the TV's settings, which has the button that enables it
                if (!open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", GOOGLE, null)))) open(new Intent(Settings.ACTION_SETTINGS));
            }
        });
        add(tools, words.settings[Ui.SET_TV], new View.OnClickListener() {
            @Override public void onClick(View v) {
                open(new Intent(Settings.ACTION_SETTINGS));
            }
        });

        page.addView(text(words.safeApps, 20));
        try {
            apps(page);
        } catch (RuntimeException e) { // the buttons above matter more
            Log.w("Salon", "safe screen, apps: " + e);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xff16273a);
        scroll.addView(page);
        setContentView(scroll);
        again.requestFocus();
        Log.i("Salon", "safe screen");
    }

    private void apps(LinearLayout page) {
        PackageManager pm = getPackageManager();
        List<ResolveInfo> found = pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER), 0);
        Collections.sort(found, new ResolveInfo.DisplayNameComparator(pm));
        HashSet<String> seen = new HashSet<String>();
        seen.add(getPackageName());
        LinearLayout line = null;
        int n = 0;
        for (ResolveInfo r : found) {
            if (!seen.add(r.activityInfo.packageName)) continue;
            if (n++ % COLS == 0) line = line(page);
            final Intent go = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
                    .setClassName(r.activityInfo.packageName, r.activityInfo.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            add(line, String.valueOf(r.loadLabel(pm)), new View.OnClickListener() {
                @Override public void onClick(View v) {
                    open(go);
                }
            });
        }
        for (; line != null && n % COLS != 0; n++) line.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1)); // keeps the last line's buttons the same width
    }

    private boolean open(Intent i) {
        try {
            startActivity(i);
            return true;
        } catch (ActivityNotFoundException | SecurityException e) {
            Log.w("Salon", "safe screen: " + e);
            return false;
        }
    }

    @Override public void onBackPressed() {
        // this is standing in for the home screen: there is nowhere to go back to
    }

    private LinearLayout line(LinearLayout page) {
        LinearLayout l = new LinearLayout(this);
        page.addView(l, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return l;
    }

    private TextView text(String s, int sp) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(0xffffffff);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setPadding(dp(6), dp(8), dp(6), dp(8));
        return t;
    }

    private Button add(LinearLayout line, String label, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setMaxLines(2);
        b.setGravity(Gravity.CENTER);
        b.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG_LTR); // "13+" has no letters to go by
        b.setTextColor(0xffffffff);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        StateListDrawable back = new StateListDrawable();
        back.addState(new int[] {android.R.attr.state_focused}, box(0xff3d6f9e, 0xffffffff));
        back.addState(new int[0], box(0xff2a4058, 0x00000000));
        b.setBackground(back);
        b.setStateListAnimator(null);
        b.setOnClickListener(action);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(58), 1);
        p.setMargins(dp(6), dp(6), dp(6), dp(6));
        line.addView(b, p);
        return b;
    }

    private GradientDrawable box(int fill, int edge) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(8));
        d.setStroke(dp(3), edge);
        return d;
    }

    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }
}
