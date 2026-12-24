package io.github.tr100000.researcher;

import io.github.tr100000.researcher.api.ResearchHolder;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import org.jspecify.annotations.Nullable;

public abstract class ClientDelegate {
    public static final ClientDelegate INSTANCE = create();

    private static ClientDelegate create() {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            try {
                Class<?> implClass = Class.forName("io.github.tr100000.researcher.ClientDelegateClientImpl");
                return (ClientDelegate)implClass.getConstructor().newInstance();
            }
            catch (Exception e) {
                throw new IllegalStateException("Failed to create a ClientDelegate!", e);
            }
        }
        else {
            return new ClientDelegateCommonImpl();
        }
    }

    public abstract @Nullable ResearchHolder forceGetResearchManager();
}
