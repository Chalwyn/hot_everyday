package com.hoteveryday.app;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertEquals;

import android.widget.TextView;

import com.hoteveryday.app.ui.MainActivity;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.android.controller.ActivityController;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class MainActivityLaunchTest {
    @Test
    public void launchesMainActivityWithAppTheme() {
        ActivityController<MainActivity> controller = Robolectric.buildActivity(MainActivity.class);
        MainActivity activity = controller.create().start().resume().get();
        assertNotNull(activity);
        assertEquals("今日热点", activity.getString(R.string.app_name));
        TextView brandName = activity.findViewById(R.id.brandName);
        assertEquals("今日热点", brandName.getText().toString());
        controller.pause().stop().destroy();
    }
}
