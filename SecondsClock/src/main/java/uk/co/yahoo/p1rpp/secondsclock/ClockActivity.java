
/*
 * Copyright © 2022. Richard P. Parkins, M. A.
 * Released under GPL V3 or later
 *
 * This is the activity which runs the fullscreen clock.
 */

package uk.co.yahoo.p1rpp.secondsclock;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.Toast;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;


import androidx.annotation.Nullable;

public class ClockActivity extends Activity_common
    implements View.OnLongClickListener
{
    private static final String STATE_IMMERSIVE_MODE = "immersiveMode";
    private static final String STATE_SYSTEM_BARS_HINT_SHOWN =
        "systemBarsHintShown";
    static final String PREF_SYSTEM_BARS_HINT_DISABLED =
        "ClockSystemBarsHintDisabled";

    private ClockView m_clockView;
    private boolean m_immersiveModeEnabled = true;
    private boolean m_systemBarsHintShown;
    private float m_touchStartX;
    private float m_touchStartY;
    private boolean m_touchStartedInTopQuarter;
    private boolean m_pullDownDetected;

    private void applySystemBarsMode() {
        WindowInsetsControllerCompat controller =
            WindowCompat.getInsetsController(
                getWindow(),
                getWindow().getDecorView()
            );

        controller.setSystemBarsBehavior(
            WindowInsetsControllerCompat
                .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        );
        if (m_immersiveModeEnabled) {
            controller.hide(WindowInsetsCompat.Type.systemBars());
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars());
        }
    }

    private void toggleSystemBarsMode() {
        m_immersiveModeEnabled = !m_immersiveModeEnabled;
        applySystemBarsMode();
    }

    private void resetTouchTracking() {
        m_touchStartedInTopQuarter = false;
        m_pullDownDetected = false;
    }

    // doesn't do anything for now
    @Override
    public boolean onLongClick(View v) {
        return false;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            m_immersiveModeEnabled = savedInstanceState.getBoolean(
                STATE_IMMERSIVE_MODE, true
            );
            m_systemBarsHintShown = savedInstanceState.getBoolean(
                STATE_SYSTEM_BARS_HINT_SHOWN, false
            );
        }
        setContentView(R.layout.generic_layout);
        m_topLayout = findViewById(R.id.genericlayout);
        m_topLayout.setBackgroundColor(0xFF000000);
        m_clockView = new ClockView(this);
    }

    @Override
    protected void onResume() {
        m_key = "C";
        super.onResume();

        applySystemBarsMode();

        m_topLayout.removeAllViews();
        m_topLayout.addView(m_clockView);
        m_clockView.setHeight(
            getResources().getDisplayMetrics().heightPixels
        );

        if (!m_systemBarsHintShown
            && !m_prefs.getBoolean(PREF_SYSTEM_BARS_HINT_DISABLED, false)) {
            Toast.makeText(
                this,
                R.string.clock_system_bars_hint,
                Toast.LENGTH_SHORT
            ).show();
        }
        m_systemBarsHintShown = true;
    }

    /* A tap makes the clock go away. A pull-down beginning in the top
     * quarter toggles immersive mode.
     */
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                m_touchStartX = ev.getX();
                m_touchStartY = ev.getY();
                int decorHeight = getWindow().getDecorView().getHeight();
                if (decorHeight == 0) {
                    decorHeight = getResources()
                        .getDisplayMetrics().heightPixels;
                }
                m_touchStartedInTopQuarter =
                    m_touchStartY <= decorHeight / 4f;
                m_pullDownDetected = false;
                break;
            case MotionEvent.ACTION_MOVE:
                if (m_touchStartedInTopQuarter) {
                    float deltaY = ev.getY() - m_touchStartY;
                    float deltaX = ev.getX() - m_touchStartX;
                    int minimumPull = Math.max(
                        ViewConfiguration.get(this).getScaledTouchSlop() * 4,
                        (int) (48 * getResources()
                            .getDisplayMetrics().density)
                    );
                    if (deltaY >= minimumPull
                        && deltaY > Math.abs(deltaX)) {
                        m_pullDownDetected = true;
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
                if (m_pullDownDetected) {
                    toggleSystemBarsMode();
                    resetTouchTracking();
                    return true;
                }
                resetTouchTracking();
                finish();
                break;
            case MotionEvent.ACTION_CANCEL:
                resetTouchTracking();
                break;
        }
        return super.dispatchTouchEvent(ev);
    }

    @Override
    protected void onPause() {
        super.onPause();
        m_topLayout.removeAllViews();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_IMMERSIVE_MODE, m_immersiveModeEnabled);
        outState.putBoolean(STATE_SYSTEM_BARS_HINT_SHOWN, m_systemBarsHintShown);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (hasFocus) {
            applySystemBarsMode();
        }
    }
}
