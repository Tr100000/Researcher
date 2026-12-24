package io.github.tr100000.researcher;

import io.github.tr100000.researcher.api.ResearchHolder;
import io.github.tr100000.trutils.TrUtils;
import org.jspecify.annotations.Nullable;

public class ClientDelegateCommonImpl extends ClientDelegate {
    @Override
    public @Nullable ResearchHolder forceGetResearchManager() {
        try {
            return TrUtils.getCurrentServer().researcher$getServerManager();
        }
        catch (Exception _) {
            return null;
        }
    }
}
