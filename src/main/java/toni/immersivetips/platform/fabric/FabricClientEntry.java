package toni.immersivetips.platform.fabric;

//? fabric {
import toni.immersivetips.ImmersiveTipsClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ImmersiveTipsClient.init();
    }
}
//?}
