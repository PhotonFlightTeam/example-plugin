package org.photonflight.plugin.example;

import com.google.auto.service.AutoService;
import org.photonflight.core.service.PhotonPlugin;

@AutoService(PhotonPlugin.class)
public final class ExamplePlugin implements PhotonPlugin {

    @Override
    public String getId() {
        return "example-plugin";
    }

    @Override
    public String getName() {
        return "Example Plugin";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }
}
