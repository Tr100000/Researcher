package io.github.tr100000.researcher;

import io.github.tr100000.researcher.api.ResearchHolder;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;

public class ClientDelegateClientImpl extends ClientDelegate {
    @Override
    public @Nullable ResearchHolder forceGetResearchManager() {
        try {
            return Minecraft.getInstance().getConnection().researcher$getClientTracker();
        }
        catch (Exception _) {
            return null;
        }
    }
}
