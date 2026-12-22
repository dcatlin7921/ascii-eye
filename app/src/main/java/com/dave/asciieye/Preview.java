package com.dave.asciieye;

import android.content.Context;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.os.Build;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.WindowInsets;

import java.util.function.Consumer;

/** The same renderer and lifecycle as the service, including layout changes. */
final class Preview extends SurfaceView implements SurfaceHolder.Callback2 {
    private EyeLoop loop;
    private int profile = -1;
    private boolean frozen, visible;
    Consumer<Boolean> error;

    Preview(Context c) {
        super(c);
        setContentDescription("ASCII Eye live wallpaper");
        getHolder().setFormat(PixelFormat.RGBA_8888);
        getHolder().addCallback(this);
    }

    static Rect padding(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= 30) {
            var i = insets.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout());
            return new Rect(i.left, i.top, i.right, i.bottom);
        }
        return new Rect(insets.getStableInsetLeft(), insets.getStableInsetTop(),
                insets.getStableInsetRight(), insets.getStableInsetBottom());
    }

    @Override public WindowInsets onApplyWindowInsets(WindowInsets insets) {
        if (loop != null && profile == -1) loop.insets(padding(insets));
        return insets;
    }

    @Override public void onVisibilityAggregated(boolean shown) {
        super.onVisibilityAggregated(shown);
        visible = shown;
        if (loop != null) loop.visible(shown);
    }

    void profile(int which) {
        profile = which;
        if (loop != null) loop.profile(which);
    }

    void freeze(boolean value) {
        frozen = value;
        if (loop != null) loop.freeze(value);
    }

    void retry() { if (loop != null) loop.refresh(); }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if (loop != null) loop.input(e);
        if (e.getActionMasked() == MotionEvent.ACTION_UP) performClick();
        return true;
    }

    @Override public boolean performClick() {
        super.performClick();
        return true;
    }

    @Override public void surfaceCreated(SurfaceHolder holder) {
        loop = new EyeLoop(getContext(), getDisplay(), false,
                failed -> post(() -> { if (error != null) error.accept(failed); }));
        loop.profile(profile);
        loop.freeze(frozen);
        loop.visible(visible && isShown());
        requestApplyInsets();
    }

    @Override public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        loop.attach(holder.getSurface(), width, height);
    }

    @Override public void surfaceRedrawNeeded(SurfaceHolder holder) { loop.redraw(); }
    @Override public void surfaceRedrawNeededAsync(SurfaceHolder holder, Runnable drawingFinished) {
        if (loop == null) drawingFinished.run();
        else loop.redrawAsync(drawingFinished);
    }

    @Override public void surfaceDestroyed(SurfaceHolder holder) {
        loop.close();
        loop = null;
    }
}
