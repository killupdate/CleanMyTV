package com.gathin.tvhome;

/**
 * Free display-independent scene transform shared by 720p, 1080p and 4K TV profiles.
 *
 * The scene is always 1920x1080 design units. Apply sceneScale once to both
 * positioning and focus geometry. Android density is not part of this transform.
 *
 * Android View hosts must use their actual measured size and system insets, NOT
 * the physical panel resolution. This math has no Android API dependencies.
 */
public final class UniversalScreenProfile {
    public static final float DESIGN_WIDTH = 1920f;
    public static final float DESIGN_HEIGHT = 1080f;
    public static final int SCALE_FULL = 100;
    public static final int SCALE_MEDIUM = 85;
    public static final int SCALE_SMALL = 70;

    private UniversalScreenProfile() {}

    public static int normalizedScale(int selected) {
        return selected == SCALE_MEDIUM || selected == SCALE_SMALL ? selected : SCALE_FULL;
    }

    public static final class Layout {
        public final float scale;
        public final float offsetX;
        public final float offsetY;
        public final float safeWidth;
        public final float safeHeight;

        private Layout(float scale, float offsetX, float offsetY, float safeWidth, float safeHeight) {
            this.scale = scale;
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            this.safeWidth = safeWidth;
            this.safeHeight = safeHeight;
        }

        public float pxX(float sceneX) { return offsetX + sceneX * scale; }
        public float pxY(float sceneY) { return offsetY + sceneY * scale; }
        public float pxSize(float sceneSize) { return sceneSize * scale; }
        public float sceneX(float pixelX) { return (pixelX - offsetX) / scale; }
        public float sceneY(float pixelY) { return (pixelY - offsetY) / scale; }

        /** Slot is larger than the tile so its glass glow is not clipped. */
        public float focusSlotWidth(float tileSceneWidth, float glowScenePadding) {
            return (tileSceneWidth + 2f * Math.max(0, glowScenePadding)) * scale;
        }

        public float focusSlotHeight(float tileSceneHeight, float glowScenePadding) {
            return (tileSceneHeight + 2f * Math.max(0, glowScenePadding)) * scale;
        }
    }

    public static Layout forWindow(int widthPx, int heightPx,
                                   int insetLeft, int insetTop, int insetRight, int insetBottom,
                                   int selectedScale) {
        if (widthPx <= 0 || heightPx <= 0 ||
                insetLeft < 0 || insetTop < 0 || insetRight < 0 || insetBottom < 0) {
            throw new IllegalArgumentException("Invalid window dimensions or insets");
        }
        float safeW = widthPx - (float) insetLeft - insetRight;
        float safeH = heightPx - (float) insetTop - insetBottom;
        if (safeW <= 0 || safeH <= 0) {
            throw new IllegalArgumentException("Insets consume entire content area");
        }
        float base = Math.min(safeW / DESIGN_WIDTH, safeH / DESIGN_HEIGHT);
        float scale = base * normalizedScale(selectedScale) / 100f;
        float x = insetLeft + (safeW - DESIGN_WIDTH * scale) / 2f;
        float y = insetTop + (safeH - DESIGN_HEIGHT * scale) / 2f;
        return new Layout(scale, x, y, safeW, safeH);
    }
}
