package dev.destruction.mixin;
import dev.destruction.Destruction;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
 @Redirect(method="getRenderLayer",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/entity/LivingEntityRenderer;getTexture(Lnet/minecraft/entity/Entity;)Lnet/minecraft/util/Identifier;"),require=0)
 private Identifier destruction$texture(LivingEntityRenderer renderer,net.minecraft.entity.Entity entity){
  if(Destruction.visualStage>=17 && entity instanceof MobEntity && (entity.getId()&1)==0)
   return Identifier.of("minecraft","textures/entity/warden/warden.png");
  return renderer.getTexture(entity);
 }
}
