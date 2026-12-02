package com.limelight;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.widget.NestedScrollView;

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
    public void tabletActionSheetWrapsContentAndCapsItsWidth() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        assertTrue("Test must run with tablet qualifiers", UiHelper.isTablet(activity));

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.addView(new TextView(activity));

        BottomSheetDialog dialog = new BottomSheetDialog(activity);
        UiHelper.setActionSheetContent(activity, dialog, content);

        // The dialog must still own the Material sheet. We deliberately do not
        // change the sheet's own layout params: doing that in 1.0.6 made the
        // sheet zero-height and the content never became visible.
        View sheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        assertNotNull(sheet);
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, sheet.getLayoutParams().width);

        // The action list is scrollable and fills the sheet. The sheet itself
        // is capped by BottomSheetBehavior, so its background, shadow and
        // content share the same side edges (no double panel on tablets).
        assertTrue(content.getParent() instanceof NestedScrollView);
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, content.getLayoutParams().width);

        dialog.show();
        assertTrue(dialog.isShowing());
        org.robolectric.Shadows.shadowOf(Looper.getMainLooper()).idle();

        int expectedWidth = (int) activity.getResources().getDimension(R.dimen.artemis_sheet_max_width);
        ViewGroup.LayoutParams sheetParams = sheet.getLayoutParams();
        assertEquals("Tablet sheet should use the shared max width", expectedWidth, sheetParams.width);
        assertTrue(sheetParams instanceof CoordinatorLayout.LayoutParams);
        assertEquals(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL,
                ((CoordinatorLayout.LayoutParams) sheetParams).gravity);

        dialog.dismiss();
    }

    @Test
    @Config(sdk = 33, qualifiers = "w393dp-h851dp")
    public void phoneActionSheetKeepsFullWidthContent() {
        Activity activity = Robolectric.buildActivity(Activity.class).create().get();
        assertTrue("Test must run with phone qualifiers", !UiHelper.isTablet(activity));

        LinearLayout content = new LinearLayout(activity);
        BottomSheetDialog dialog = new BottomSheetDialog(activity);
        UiHelper.setActionSheetContent(activity, dialog, content);

        assertTrue(content.getParent() instanceof NestedScrollView);
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, content.getLayoutParams().width);
    }
}
