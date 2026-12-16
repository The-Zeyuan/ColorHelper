package local.colorhelper;

import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Do not install a second set of server-side formatters alongside Panda Colors. */
public final class Compatibility implements IMixinConfigPlugin {
    private static final Set<String> SHARED = Set.of("AnvilMixin", "BookMixin", "SignMixin", "SignPacketMixin");

    public static boolean usesPandaColors() {
        return FabricLoader.getInstance().isModLoaded("panda-colors");
    }

    @Override public boolean shouldApplyMixin(String target, String mixin) {
        String simple = mixin.substring(mixin.lastIndexOf('.') + 1);
        return !SHARED.contains(simple) || !usesPandaColors();
    }
    @Override public void onLoad(String packageName) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> targets, Set<String> other) {}
    @Override public List<String> getMixins() {
        // 26.4 replaced the old sign text helper with standard EditBox widgets.
        var loader = FabricLoader.getInstance();
        if (loader.getEnvironmentType() != net.fabricmc.api.EnvType.CLIENT) return List.of();
        boolean oldSign = loader.getModContainer("minecraft")
                .map(mod -> "26.3".equals(mod.getMetadata().getVersion().getFriendlyString()))
                .orElse(false);
        return oldSign ? List.of("OldSignInputMixin", "OldSignRenderMixin")
            : List.of("SignLineInputMixin", "SignLineRenderMixin");
    }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
