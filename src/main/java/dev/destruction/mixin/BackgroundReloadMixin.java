package dev.destruction.mixin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.gui.screen.SplashOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.Optional;
@Mixin(MinecraftClient.class)
public abstract class BackgroundReloadMixin {
 @Unique private SplashOverlayMixin sd$pending;
 @Inject(method="setOverlay",at=@At("HEAD"),cancellable=true)
 private void sd$detach(Overlay overlay,CallbackInfo ci){
  MinecraftClient client=(MinecraftClient)(Object)this;
  if(client.world!=null && client.getOverlay()==null && sd$pending==null && overlay instanceof SplashOverlay){
   sd$pending=(SplashOverlayMixin)(Object)overlay;
   ci.cancel();
  }
 }
 @Inject(method="tick",at=@At("HEAD"))
 private void sd$finish(CallbackInfo ci){
  if(sd$pending==null||!sd$pending.sd$getReload().isComplete())return;
  SplashOverlayMixin done=sd$pending;
  sd$pending=null;
  Optional<Throwable> error=Optional.empty();
  try{done.sd$getReload().throwException();}catch(Throwable t){error=Optional.of(t);}
  done.sd$getHandler().accept(error);
 }
}
