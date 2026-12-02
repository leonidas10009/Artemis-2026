package com.limelight;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.coordinatorlayout.widget.CoordinatorLayout;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.limelight.utils.UiHelper;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, qualifiers = "sw600dp-w1066dp-h1600dp")
public class TabletBottomSheetSmokeTest {
    @Test
    public void tabletBottomSheetShowsAndHasConfiguredWidth() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        assertTrue("Test must run with tablet qualifiers", UiHelper.isTablet(activity));
        BottomSheetDialog dialog = new BottomSheetDialog(activity);
        dialog.setContentView(new TextView(activity));
        UiHelper.configureBottomSheetForTablets(activity, dialog);

        View sheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        assertNotNull(sheet);
        ViewGroup.LayoutParams params = sheet.getLayoutParams();
        assertTrue("Sheet width should be positive, was " + params.width, params.width > 0);

        int expectedGravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        if (params instanceof CoordinatorLayout.LayoutParams) {
            assertEquals(expectedGravity, ((CoordinatorLayout.LayoutParams) params).gravity);
        }
        else {
            fail("Unexpected bottom sheet layout params: " + params.getClass().getName());
        }

        dialog.show();
        assertTrue(dialog.isShowing());

        View shownSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        assertNotNull(shownSheet);
        ViewGroup.LayoutParams shownParams = shownSheet.getLayoutParams();
        assertTrue("Sheet width should survive show(), was " + shownParams.width, shownParams.width > 0);
        if (shownParams instanceof CoordinatorLayout.LayoutParams) {
            assertEquals(expectedGravity, ((CoordinatorLayout.LayoutParams) shownParams).gravity);
        }
        else {
            fail("Unexpected bottom sheet layout params after show: " + shownParams.getClass().getName());
        }
        dialog.dismiss();
    }
}
