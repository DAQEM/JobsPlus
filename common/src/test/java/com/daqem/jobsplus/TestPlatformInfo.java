package com.daqem.jobsplus;

import java.io.InputStream;
import com.daqem.knot.api.platform.KnotEnvironment;
import com.daqem.knot.api.platform.KnotPlatform;
import com.daqem.knot.api.platform.ModInfo;
import com.daqem.knot.api.platform.PlatformInfo;

import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Models a server with Jobs+ installed and no optional integrations.
 */
public class TestPlatformInfo implements PlatformInfo {

    @Override
    public Optional<InputStream> openResource(String modId, String resourcePath) {
        return Optional.empty();
    }

    @Override
    public KnotPlatform getPlatform() {
        return KnotPlatform.FABRIC;
    }

    @Override
    public boolean isModLoaded(String modId) {
        return JobsPlus.MOD_ID.equals(modId);
    }

    @Override
    public Optional<ModInfo> getMod(String modId) {
        return Optional.empty();
    }

    @Override
    public Collection<ModInfo> getAllMods() {
        return List.of();
    }

    @Override
    public KnotEnvironment getEnvironment() {
        return KnotEnvironment.DEDICATED_SERVER;
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return true;
    }

    @Override
    public Path getConfigFolder() {
        return getGameFolder().resolve("config");
    }

    @Override
    public Path getGameFolder() {
        return Path.of("").toAbsolutePath();
    }

    @Override
    public Path getModsFolder() {
        return getGameFolder().resolve("mods");
    }
}
