package dev.destruction.mixin;
import dev.destruction.Destruction;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(HandledScreen.class)
public abstract class InventoryCorruptionMixin {
 @Inject(method="render",at=@At("RETURN"),require=0)
 private void destruction$inventory(DrawContext context,int mouseX,int mouseY,float delta,CallbackInfo ci){
  if(!((Object)this instanceof InventoryScreen))return;
  int stage=Destruction.visualStage;
  if(stage<26)return;
  int w=context.getScaledWindowWidth(),h=context.getScaledWindowHeight();
  if(stage>=29){context.fill(0,0,w,h,0xFF090909);return;}
  int left=Math.max(0,w/2-88),top=Math.max(0,h/2-83);
  int bottom=Math.min(h,top+166);
  int width=(stage-25)*44;
  context.fill(left,top,Math.min(w,left+width),bottom,0xFF090909);
 }
}
