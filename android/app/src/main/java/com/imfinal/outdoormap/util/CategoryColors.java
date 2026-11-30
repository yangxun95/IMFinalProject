package com.imfinal.outdoormap.util;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.imfinal.outdoormap.R;
import com.imfinal.outdoormap.model.ActivityCategory;

/**
 * 【共用】類別對應的顏色，全 App 統一從這裡拿，不要自己寫色碼。
 * [SHARED] Category colors. Always get them here; never hard-code color values.
 */
public final class CategoryColors {

    private CategoryColors() {
    }

    /** 類別顏色（去過的地點用） / Category color (for visited places) */
    public static int of(Context context, ActivityCategory category) {
        int res;
        switch (category) {
            case HIKING:  res = R.color.category_hiking;  break;
            case RUNNING: res = R.color.category_running; break;
            case WATER:   res = R.color.category_water;   break;
            default:      res = R.color.category_cycling; break;
        }
        return ContextCompat.getColor(context, res);
    }

    /** 還沒去過的灰色 / Gray for unvisited places */
    public static int unvisited(Context context) {
        return ContextCompat.getColor(context, R.color.unvisited);
    }
}
