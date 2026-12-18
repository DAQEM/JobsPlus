package com.daqem.jobsplus;

import com.daqem.knot.Services;
import com.daqem.knot.api.world.entity.player.FakePlayerService;
import com.daqem.knot.api.world.item.ItemTransferService;
import com.daqem.knot.networking.NetworkingService;
import com.daqem.knot.permissions.PermissionsService;
import com.daqem.knot.registry.RegistryService;

import java.lang.reflect.Proxy;

/**
 * Knot gets its services from the mod loader, which does not run in a unit test. Without any, its class can't be loaded,
 * and {@link JobsPlus#API} is needed for every id. None of these services do anything.
 */
public class TestKnotServices implements Services {

    @Override
    public NetworkingService getNetworking() {
        return null;
    }

    @Override
    public RegistryService getRegistry() {
        // Knot reads every registry from it when its class is loaded
        return (RegistryService) Proxy.newProxyInstance(
                RegistryService.class.getClassLoader(),
                new Class<?>[]{RegistryService.class},
                (proxy, method, args) -> null
        );
    }

    @Override
    public PermissionsService getPermissions() {
        return null;
    }

    @Override
    public FakePlayerService getFakePlayer() {
        return null;
    }

    @Override
    public ItemTransferService getItemTransfer() {
        return null;
    }
}
