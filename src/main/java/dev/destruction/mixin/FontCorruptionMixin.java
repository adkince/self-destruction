package dev.destruction.mixin;
import dev.destruction.Destruction;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.OrderedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
@Mixin(TextRenderer.class)
public abstract class FontCorruptionMixin {
 private static int corrupt(int cp){
  int stage=Destruction.visualStage;
  if(stage<18||Character.isWhitespace(cp))return cp;
  int threshold=Math.min(100,(stage-17)*8);
  return Math.floorMod(cp*37,100)<threshold?0x25A1:cp;
 }
 @ModifyVariable(method="draw(Lnet/minecraft/text/OrderedText;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/font/TextRenderer$TextLayerType;II)I",at=@At("HEAD"),argsOnly=true,require=0)
 private OrderedText destruction$ordered(OrderedText text){
  return visitor->text.accept((index,style,cp)->visitor.accept(index,style,corrupt(cp)));
 }
 @ModifyVariable(method="draw(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/font/TextRenderer$TextLayerType;II)I",at=@At("HEAD"),argsOnly=true,require=0)
 private String destruction$string(String text){
  if(text==null||Destruction.visualStage<18)return text;
  StringBuilder out=new StringBuilder();
  text.codePoints().forEach(cp->out.appendCodePoint(corrupt(cp)));
  return out.toString();
 }
}
