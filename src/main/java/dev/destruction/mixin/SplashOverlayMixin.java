package dev.destruction.mixin;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.resource.ResourceReload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.Optional;
import java.util.function.Consumer;
@Mixin(SplashOverlay.class)
public interface SplashOverlayMixin {
 @Accessor("reload") ResourceReload sd$getReload();
 @Accessor("exceptionHandler") Consumer<Optional<Throwable>> sd$getHandler();
}
