package dev.destruction.mixin;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.resource.ResourceReload;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(SplashOverlay.class)
public abstract class SplashOverlayMixin {
 @Shadow @Final private ResourceReload reload;
 @Inject(method="render",at=@At("RETURN"))
 private void sd$neutral(DrawContext context,int mouseX,int mouseY,float delta,CallbackInfo ci){
  if(reload.isComplete())return;
  int w=context.getScaledWindowWidth(),h=context.getScaledWindowHeight();
  context.fill(0,0,w,h,0xFF101010);
  int width=Math.min(160,w-16),x=(w-width)/2,y=h/2;
  context.fill(x,y,x+width,y+2,0xFF333333);
  context.fill(x,y,x+(int)(width*Math.max(0,Math.min(1,reload.getProgress()))),y+2,0xFFAAAAAA);
 }
}
