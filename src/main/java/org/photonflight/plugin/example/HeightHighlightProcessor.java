package org.photonflight.plugin.example;

import com.google.auto.service.AutoService;
import org.photonflight.core.dataset.DatasetEditor;
import org.photonflight.core.processing.PointProcessor;
import org.photonflight.core.processing.ProcessorContext;

/**
 * Reference processor for the mutation API: colors the highest points red and everything else
 * gray, then pins an annotation on the highest point.
 * <p>
 * Parameters:
 * <ul>
 *   <li>{@code fraction}: share of the elevation range, from the top, to highlight (default 0.25)</li>
 * </ul>
 */
@AutoService(PointProcessor.class)
public final class HeightHighlightProcessor implements PointProcessor {

    @Override
    public String getId() {
        return "example.height-highlight";
    }

    @Override
    public String getName() {
        return "Highlight High Points";
    }

    @Override
    public String getDescription() {
        return "Colors the top part of the elevation range red and everything else grey.";
    }

    @Override
    public void process(DatasetEditor editor, ProcessorContext context) {
        double fraction = context.doubleParameter("fraction", 0.25);
        if (fraction <= 0 || fraction > 1) throw new IllegalArgumentException("fraction must be in (0, 1]");
        if (editor.size() == 0) return;

        var bounds = editor.metadata().getBounds();
        double minZ = bounds.getMinimum().getZ(), maxZ = bounds.getMaximum().getZ();
        double threshold = maxZ - (maxZ - minZ) * fraction;

        // pass 1: color, tracking the highest point as we go
        long[] highest = {0};
        long[] matched = {0};
        editor.ensureRgb(128, 128, 128);
        editor.forEach(index -> {
            double z = editor.z(index);
            if (z >= threshold) {
                editor.setColor(index, 255, 40, 40);
                matched[0]++;
            } else {
                editor.setColor(index, 128, 128, 128);
            }
            if (z > editor.z(highest[0])) highest[0] = index;
            if (index % 1_000_000 == 0) context.progress((double) index / editor.size(), "Coloring points");
        });

        long top = highest[0];
        editor.addAnnotation(editor.x(top), editor.y(top), editor.z(top),
                String.format("Highest point (%.2f m); %d points at or above %.2f m", editor.z(top), matched[0], threshold));
    }
}
