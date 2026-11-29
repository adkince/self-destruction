package dev.destruction;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import java.nio.file.*;
import java.util.*;
import java.io.*;
public class Destruction implements ClientModInitializer {
record Asset(String path, String description) {}
private final List<Asset> remaining = new ArrayList<>(), lost = new ArrayList<>();
private Path sandbox;
private long elapsed, lastTick;
private int completed, total;
private static final long MINUTE = 60_000_000_000L;
private boolean started, finished;
private String status = "";
private final Random random = new Random();
private static final Asset[] ASSETS = {new Asset("textures/block/grass_block_top.png","Верхняя текстура травы"),
new Asset("textures/block/stone.png","Текстура камня"),
new Asset("textures/block/dirt.png","Текстура земли"),
new Asset("textures/block/oak_planks.png","Дубовые доски"),
new Asset("textures/block/diamond_ore.png","Алмазная руда"),
new Asset("textures/block/bedrock.png","Бедрок"),
new Asset("textures/block/sand.png","Песок"),
new Asset("textures/block/glass.png","Стекло"),
new Asset("textures/block/cobblestone.png","Булыжник"),
new Asset("textures/block/gravel.png","Гравий"),
new Asset("textures/block/obsidian.png","Обсидиан"),
new Asset("textures/block/netherrack.png","Незерак"),
new Asset("textures/block/bricks.png","Кирпичи"),
new Asset("textures/block/gold_block.png","Золотой блок"),
new Asset("textures/block/iron_block.png","Железный блок"),
new Asset("textures/block/diamond_block.png","Алмазный блок"),
new Asset("textures/block/coal_ore.png","Угольная руда"),
new Asset("textures/block/iron_ore.png","Железная руда"),
new Asset("textures/block/gold_ore.png","Золотая руда"),
new Asset("textures/block/oak_log.png","Дубовое бревно"),
new Asset("textures/block/oak_leaves.png","Дубовые листья"),
new Asset("textures/block/snow.png","Снег"),
new Asset("textures/block/ice.png","Лёд"),
new Asset("textures/block/clay.png","Глина"),
new Asset("textures/block/bookshelf.png","Книжная полка"),
new Asset("textures/block/moss_block.png","Мох"),
new Asset("textures/block/sandstone.png","Песчаник"),
new Asset("textures/block/redstone_ore.png","Редстоуновая руда"),
new Asset("textures/item/diamond.png","Иконка алмаза"),
new Asset("textures/item/apple.png","Иконка яблока"),
new Asset("textures/entity/creeper/creeper.png","Текстура крипера"),
new Asset("textures/entity/zombie/zombie.png","Текстура зомби"),
new Asset("models/block/stone.json","Модель камня"),
new Asset("models/item/diamond.json","Модель алмаза"),
new Asset("textures/gui/icons.png","Старый атлас интерфейса")};
@Override public void onInitializeClient() {
 ClientTickEvents.END_CLIENT_TICK.register(this::tick);
 HudRenderCallback.EVENT.register((context,counter)->hud(context));
}
private void start(MinecraftClient client) {
 started=true;
 try {
 sandbox=Files.createTempDirectory("minecraft-destruction-");
 for(Asset a:ASSETS){
 var resource=client.getResourceManager().getResource(Identifier.of("minecraft",a.path()));
 if(resource.isEmpty()) continue;
 Path target=sandbox.resolve(a.path());
 Files.createDirectories(target.getParent());
 try(InputStream in=resource.get().getInputStream()){Files.copy(in,target);}
 remaining.add(a);
 }
 total=remaining.size();
 if(total==0){status="Нет доступных ресурсов";finished=true;}
 lastTick=System.nanoTime();
 }catch(IOException e){status="Ошибка подготовки: "+e.getMessage();finished=true;}
}
private void tick(MinecraftClient client){
 if(client.world==null||client.player==null){lastTick=0;return;}
 if(!started)start(client);
 long now=System.nanoTime();
 if(lastTick!=0&&!client.isPaused())elapsed+=Math.max(0,now-lastTick);
 lastTick=now;
 if(finished)return;
 int due=(int)Math.min(30,elapsed/MINUTE);
 while(completed<due){
 int target=(int)Math.ceil(total*(completed+1)/30.0);
 while(lost.size()<target&&!remaining.isEmpty()){
 Asset a=remaining.get(random.nextInt(remaining.size()));
 try{
 Files.deleteIfExists(sandbox.resolve(a.path()));
 remaining.remove(a);lost.add(a);
 status="Удалён: "+a.path();
 client.player.sendMessage(Text.literal(status+" — "+a.description()),false);
 }catch(IOException e){status="Ошибка удаления: "+a.path();return;}
 }
 completed++;
 }
 if(completed==30&&remaining.isEmpty()){finished=true;status="ЦЕЛОСТНОСТЬ 0% — СИСТЕМА РАЗРУШЕНА";}
}
private void hud(DrawContext c){
 MinecraftClient client=MinecraftClient.getInstance();
 if(!started||client.world==null)return;
 int w=c.getScaledWindowWidth(),h=c.getScaledWindowHeight();
 float damage=total==0?0:completed/30.0f;
 Random noise=new Random(System.currentTimeMillis()/350);
 for(int i=0;i<(int)(damage*100);i++){
 int x=noise.nextInt(Math.max(1,w)),y=noise.nextInt(Math.max(1,h));
 c.fill(x,y,Math.min(w,x+8+noise.nextInt(32)),Math.min(h,y+5+noise.nextInt(15)),i%2==0?0x99FF00FF:0xCC000000);
 }
 if(finished&&total>0&&remaining.isEmpty())c.fill(0,0,w,h,0xF0000000);
 c.fill(4,4,w-4,56,0xD0000000);
 long seconds=Math.max(0,((completed+1)*MINUTE-elapsed+999_999_999L)/1_000_000_000L);
 c.drawTextWithShadow(client.textRenderer,"SELF DESTRUCTION | "+Math.round((1-damage)*100)+"% | "+(finished?"STOP":String.format("%02d:%02d",seconds/60,seconds%60)),8,8,0xFF5555);
 c.drawTextWithShadow(client.textRenderer,client.textRenderer.trimToWidth(status,Math.max(1,w-16)),8,22,0xFFFFFF);
 if(!lost.isEmpty())c.drawTextWithShadow(client.textRenderer,lost.getLast().description(),8,36,0xFFAAAA);
 c.fill(8,49,w-8,52,0xFF444444);
 c.fill(8,49,8+(int)(Math.max(0,w-16)*(1-damage)),52,0xFFFF5555);
}
}
