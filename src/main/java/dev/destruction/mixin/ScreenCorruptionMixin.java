package dev.destruction.mixin;
import dev.destruction.Destruction;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.lwjgl.glfw.GLFW;
@Mixin(GameRenderer.class)
public abstract class ScreenCorruptionMixin {
 @Shadow private void loadPostProcessor(Identifier id){throw new AssertionError();}
 @Shadow public abstract void disablePostProcessor();
 @Unique private int sd$active;
 @Unique private boolean sd$enabled=true;
 @Unique private boolean sd$key;
 @Inject(method="tick",at=@At("TAIL"))
 private void sd$tick(CallbackInfo ci){
  MinecraftClient client=MinecraftClient.getInstance();
  boolean key=GLFW.glfwGetKey(client.getWindow().getHandle(),GLFW.GLFW_KEY_F7)==GLFW.GLFW_PRESS;
  if(key&&!sd$key&&client.world!=null&&client.currentScreen==null)sd$enabled=!sd$enabled;
  sd$key=key;
  int stage=Destruction.visualStage;
  int mode=0;
  if(sd$enabled&&client.world!=null&&client.getServer()!=null&&stage>=6){
   mode=stage<9?1:stage<12?3:stage<15?2:stage<18?8:stage<21?6:stage<24?7:stage<26?9:stage<28?5:4;
  }
  if(mode==sd$active)return;
  if(sd$active!=0)disablePostProcessor();
  sd$active=mode;
  if(mode!=0)loadPostProcessor(Identifier.of("minecraft","shaders/post/sd_"+mode+".json"));
 }
}
