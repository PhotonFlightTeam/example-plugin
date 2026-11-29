package org.photonflight.plugin.example;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.photonflight.core.PhotonCore;
import org.photonflight.core.dataset.PointCloudData;
import com.google.auto.service.AutoService;
import org.photonflight.core.service.PhotonService;

@Singleton
@AutoService(PhotonService.class)
public final class ExampleService implements PhotonService {

    private final PhotonCore core;
    private final Runnable listener = this::onDatasetChanged;

    @Inject
    ExampleService(PhotonCore core) {
        this.core = core;
    }

    @Override
    public void onStartup() {
        core.addDatasetListener(listener);
        System.out.println("[ExamplePlugin] Plugin active; listening for dataset changes");
    }

    @Override
    public void onShutdown() {
        core.removeDatasetListener(listener);
        System.out.println("[ExamplePlugin] Plugin stopped");
    }

    private void onDatasetChanged() {
        PointCloudData dataset = core.getActiveDataset();
        if (dataset == null) {
            System.out.println("[ExamplePlugin] Dataset unloaded");
            return;
        }

        var metadata = dataset.metadata();
        long totalPoints = metadata.getPointCount();
        System.out.println("[ExamplePlugin] Dataset changed: " + totalPoints + " total points.");
    }

}
