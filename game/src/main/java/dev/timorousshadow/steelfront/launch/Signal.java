package dev.timorousshadow.steelfront.launch;

import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

@AutoRegisterCapability
public interface Signal {
    Capability<Signal> PORT = CapabilityManager.get(new CapabilityToken<>() {
    });
}
