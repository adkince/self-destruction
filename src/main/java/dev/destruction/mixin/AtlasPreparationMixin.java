package dev.destruction.mixin;
import dev.destruction.Destruction;
import net.minecraft.client.render.model.SpriteAtlasManager;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(targets="net.minecraft.client.render.model.SpriteAtlasManager$AtlasPreparation")
public abstract class AtlasPreparationMixin {
 @Shadow public abstract Sprite getMissingSprite();
 @Inject(method="getSprite",at=@At("HEAD"),cancellable=true)
 private void destruction$missing(Identifier id,CallbackInfoReturnable<Sprite> cir){
  if(Destruction.MISSING.contains(id))cir.setReturnValue(getMissingSprite());
 }
}
