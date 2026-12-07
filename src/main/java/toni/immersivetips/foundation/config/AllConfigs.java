package toni.immersivetips.foundation.config;

import toni.immersivetips.ImmersiveTips;
import toni.lib.config.ConfigBase;
import toni.lib.config.ConfigType;

/** config/immersivetips-client.toml, read and written by TxniLib's ConfigBase. */
public class AllConfigs {
    private static CClient client;

    /** null until the client is set up. */
    public static CClient client() {
        return client;
    }

    public static void register() {
        if (client == null) client = ConfigBase.register(ImmersiveTips.MOD_ID, ConfigType.CLIENT, CClient::new);
    }
}
