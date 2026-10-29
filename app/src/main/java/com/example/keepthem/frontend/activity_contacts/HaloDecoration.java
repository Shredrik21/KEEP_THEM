package com.example.keepthem.frontend.activity_contacts;

import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Paints the halos of the contact cards under every row of the list (bug 29.10 #2). Drawn by a row
 * itself, a halo was cut by the row's bounds into a straight line, most visible above the first
 * card under a section label; drawn here, it spreads freely and never covers a neighbouring card.
 */
final class HaloDecoration extends RecyclerView.ItemDecoration {
    @Override
    public void onDraw(
            @NonNull Canvas canvas,
            @NonNull RecyclerView parent,
            @NonNull RecyclerView.State state) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View row = parent.getChildAt(i);
            Drawable background = row.getBackground();
            if (!(background instanceof GlowCardDrawable)) continue;
            canvas.save();
            canvas.translate(
                    row.getLeft() + row.getTranslationX(), row.getTop() + row.getTranslationY());
            ((GlowCardDrawable) background).drawHalo(canvas, row.getAlpha());
            canvas.restore();
        }
    }
}
