package dev.destruction.mixin;
import dev.destruction.Destruction;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(InGameHud.class)
public abstract class HudCorruptionMixin {
 @Inject(method="renderStatusEffectOverlay",at=@At("HEAD"),cancellable=true,require=0)
 private void destruction$effects(CallbackInfo ci){if(Destruction.visualStage>=14)ci.cancel();}
 @Inject(method="renderExperienceBar",at=@At("HEAD"),cancellable=true,require=0)
 private void destruction$xp(CallbackInfo ci){if(Destruction.visualStage>=17)ci.cancel();}
 @Inject(method="renderHealthBar",at=@At("HEAD"),cancellable=true,require=0)
 private void destruction$hearts(CallbackInfo ci){if(Destruction.visualStage>=20)ci.cancel();}
 @Inject(method="renderStatusBars",at=@At("HEAD"),cancellable=true,require=0)
 private void destruction$status(CallbackInfo ci){if(Destruction.visualStage>=23)ci.cancel();}
 @Inject(method="renderCrosshair",at=@At("HEAD"),cancellable=true,require=0)
 private void destruction$crosshair(CallbackInfo ci){if(Destruction.visualStage>=25)ci.cancel();}
 @Inject(method="renderHotbar",at=@At("HEAD"),cancellable=true,require=0)
 private void destruction$hotbar(CallbackInfo ci){if(Destruction.visualStage>=27)ci.cancel();}
 @Inject(method="render",at=@At("HEAD"),cancellable=true)
 private void destruction$all(CallbackInfo ci){if(Destruction.visualStage>=30)ci.cancel();}
}
