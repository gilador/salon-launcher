package il.home.salon;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Paint;
import android.graphics.Shader;

/** One installed app: what to call it, how to open it, and its picture while the home screen is showing. */
final class App {
    final String pkg, activity, label;
    /** Where it is installed; a new version moves, so this tells an update. */
    final String source;
    Bitmap art;
    final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    /** The picture is the app's own banner, which already carries its name. */
    boolean banner;
    boolean asked;
    /** The label, cut to fit on a tile and under one. */
    String name, caption;
    // animation: how far the picture has faded in, and the place in the row it is gliding from
    float shown, slot = -1;

    App(String pkg, String activity, String label, String source) {
        this.pkg = pkg;
        this.activity = activity;
        this.label = label;
        this.source = source;
    }

    void show(Bitmap b, boolean banner) {
        art = b;
        this.banner = banner;
        shown = 0;
        paint.setShader(new BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
    }

    void drop() {
        paint.setShader(null);
        if (art != null) art.recycle();
        art = null;
        asked = false;
    }
}
