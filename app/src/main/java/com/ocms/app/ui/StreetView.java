package com.ocms.app.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.ocms.app.R;

/** The street picture on the home screen, with one tappable label for each kind of problem. */
public class StreetView extends ViewGroup {
    public interface OnPick {
        void pick(String category);
    }

    // The picture is 400 x 330. These are the label centres in the picture's own units.
    private static final String[] NAMES = {"Electricity", "Internet", "Water", "Sanitation", "Roads"};
    private static final float[][] CENTRES = {{50, 66}, {233, 32}, {152, 170}, {338, 172}, {190, 268}};

    private OnPick listener;

    public StreetView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setBackgroundResource(R.drawable.street);
        int side = Math.round(10 * getResources().getDisplayMetrics().density);
        for (String name : NAMES) {
            Button label = new Button(context);
            label.setText(name);
            label.setContentDescription("Report a problem: " + name);
            label.setAllCaps(false);
            label.setTextSize(14);
            label.setTypeface(Typeface.DEFAULT_BOLD);
            label.setTextColor(context.getColor(R.color.ink));
            label.setBackgroundResource(R.drawable.street_label);
            label.setStateListAnimator(null);
            label.setMinWidth(0);
            label.setMinimumWidth(0);
            label.setPadding(side, 0, side, 0);
            label.setOnClickListener(v -> {
                if (listener != null) listener.pick(name);
            });
            addView(label);
        }
    }

    public void setOnPick(OnPick listener) {
        this.listener = listener;
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        int touch = Math.round(48 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < getChildCount(); i++) {
            getChildAt(i).measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(touch, MeasureSpec.EXACTLY));
        }
        setMeasuredDimension(width, width * 330 / 400);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        float scale = (r - l) / 400f;
        for (int i = 0; i < getChildCount(); i++) {
            View label = getChildAt(i);
            int w = label.getMeasuredWidth(), h = label.getMeasuredHeight();
            int x = Math.max(0, Math.min(r - l - w, Math.round(CENTRES[i][0] * scale - w / 2f)));
            int y = Math.max(0, Math.min(b - t - h, Math.round(CENTRES[i][1] * scale - h / 2f)));
            label.layout(x, y, x + w, y + h);
        }
    }
}
