package com.example.markdowndesk;

import static org.junit.Assert.assertFalse;

import com.example.markdowndesk.workspace.MarkdownDeskApplication;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * Launch check, added 2026-12-15 on Pat's yes. The only question it answers:
 * does the app start and show its first screen without crashing?
 * Run: bash verification/launch_check/run.sh
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, application = MarkdownDeskApplication.class)
public class LaunchCheckTest {
    @Test
    public void appOpensWithoutCrashing() {
        MainActivity activity = Robolectric.buildActivity(MainActivity.class).setup().get();
        assertFalse(activity.isFinishing());
    }
}
