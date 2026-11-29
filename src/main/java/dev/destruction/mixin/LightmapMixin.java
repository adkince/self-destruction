package dev.destruction.mixin;
import dev.destruction.Destruction;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(LightmapTextureManager.class)
public abstract class LightmapMixin {
 @Inject(method="pack",at=@At("HEAD"),cancellable=true,require=0)
 private static void destruction$light(int block,int sky,CallbackInfoReturnable<Integer> cir){
  if(Destruction.visualStage>=23)cir.setReturnValue(15728880);
 }
}
