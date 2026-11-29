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
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
public class Destruction implements ClientModInitializer {
record Asset(String path, String description) {}
private final List<Asset> remaining = new ArrayList<>(), lost = new ArrayList<>();
private Path sandbox;
private long elapsed, lastTick;
private int completed, total;
private static final long MINUTE = 60_000_000_000L;
private boolean started, finished;
 public static final Set<Identifier> MISSING = java.util.concurrent.ConcurrentHashMap.newKeySet();
 private int hazardTicks;
 private int speed=1;
 private String fault="";
 private int faultTicks;
 private volatile boolean reloading;
 private final Set<Identifier> appliedMissing=new HashSet<>();
 private boolean armed;
 private boolean keyUp,keyDown;
 private net.minecraft.server.MinecraftServer activeServer;
 private int events;
 private int soundTicks;
 private record ChunkJob(net.minecraft.server.world.ServerWorld world,String command){}
 private final java.util.concurrent.ConcurrentLinkedQueue<ChunkJob> chunkJobs=new java.util.concurrent.ConcurrentLinkedQueue<>();
 private int chunkStage;
 private final Set<String> erasedChunks=new HashSet<>();
 public static volatile int visualStage;
 private boolean oldShadows=true;
 private boolean shadowsCaptured;
 private int queuedReloadStage;
 private int lastAnnouncedStage;
 private final int[] speeds={1,2,5,10,30,60};
 private int speedIndex;
 private static final Block[] ERODIBLE = {Blocks.STONE,Blocks.DIRT,Blocks.GRASS_BLOCK,Blocks.COBBLESTONE,Blocks.OAK_PLANKS,Blocks.OAK_LOG,Blocks.SAND,Blocks.GRAVEL,Blocks.NETHERRACK,Blocks.END_STONE,Blocks.IRON_ORE,Blocks.DEEPSLATE};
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
 if(client.world==null||client.player==null||client.getServer()==null){
 lastTick=0;visualStage=0;
 if(shadowsCaptured){client.options.getEntityShadows().setValue(oldShadows);shadowsCaptured=false;}
 return;
 }
 if(activeServer!=client.getServer()){
 activeServer=client.getServer();chunkStage=0;chunkJobs.clear();erasedChunks.clear();soundTicks=0;visualStage=0;lastAnnouncedStage=0;appliedMissing.clear();queuedReloadStage=0;started=false;finished=false;armed=false;elapsed=0;completed=0;total=0;events=0;remaining.clear();lost.clear();MISSING.clear();status="F8: начать эксперимент в тестовом мире";fault="";lastTick=0;client.reloadResources();
 }
 long window=client.getWindow().getHandle();
 boolean up=org.lwjgl.glfw.GLFW.glfwGetKey(window,org.lwjgl.glfw.GLFW.GLFW_KEY_F9)==1;
 boolean down=org.lwjgl.glfw.GLFW.glfwGetKey(window,org.lwjgl.glfw.GLFW.GLFW_KEY_F10)==1;
 if(client.currentScreen==null){
 if(up&&!keyUp)speedIndex=Math.min(speeds.length-1,speedIndex+1);
 if(down&&!keyDown)speedIndex=Math.max(0,speedIndex-1);
 if(org.lwjgl.glfw.GLFW.glfwGetKey(window,org.lwjgl.glfw.GLFW.GLFW_KEY_F8)==1)armed=true;
 }
 keyUp=up;keyDown=down;speed=speeds[speedIndex];
 if(!armed)return;
 if(!shadowsCaptured){oldShadows=client.options.getEntityShadows().getValue();shadowsCaptured=true;}
 if(!started)start(client);
 long now=System.nanoTime();
 if(lastTick!=0&&!client.isPaused())elapsed+=Math.max(0,now-lastTick)*speed;
 lastTick=now;
 if(!client.isPaused()&&!chunkJobs.isEmpty()){
 var job=chunkJobs.poll();
 if(job!=null&&job.world().getServer()==client.getServer()){
 var srv=client.getServer();
 srv.execute(()->srv.getCommandManager().executeWithPrefix(srv.getCommandSource().withWorld(job.world()).withSilent(),job.command()));
 }
 }
 if(!client.isPaused() && completed>0 && ++hazardTicks>=20){hazardTicks=0;hazards(client,completed);}
 if(faultTicks>0)faultTicks--;
 visualStage=completed;
 if(completed>=7)client.options.getEntityShadows().setValue(false);
 if(completed>=3&&!client.isPaused()&&++soundTicks>=Math.max(35,180-completed*4)){
 soundTicks=0;
 client.getMusicTracker().stop();
 var sound=completed>=18?net.minecraft.sound.SoundEvents.ENTITY_WARDEN_AMBIENT:net.minecraft.sound.SoundEvents.AMBIENT_CAVE.value();
 client.player.playSound(sound,0.65f,0.45f+random.nextFloat()*0.35f);
 }
 if(!reloading&&!MISSING.equals(appliedMissing)){
 appliedMissing.clear();appliedMissing.addAll(MISSING);reloading=true;
 client.reloadResources().whenComplete((v,e)->{reloading=false;});
 }
 if(finished){return;}
 int due=(int)Math.min(30,elapsed/MINUTE);
 int before=completed;
 while(completed<due){
 int target=(int)Math.ceil(total*(completed+1)/30.0);
 while(lost.size()<target&&!remaining.isEmpty()){
 Asset a=remaining.get(random.nextInt(remaining.size()));
 try{
 Files.deleteIfExists(sandbox.resolve(a.path()));
 remaining.remove(a);lost.add(a);
 if(a.path().startsWith("textures/block/")||a.path().startsWith("textures/item/")) MISSING.add(Identifier.of("minecraft",a.path().substring(9,a.path().length()-4)));
 status="Удалён: "+a.path();
 client.player.sendMessage(Text.literal(status+" — "+a.description()),false);
 }catch(IOException e){status="Ошибка удаления: "+a.path();return;}
 }
 completed++;
 }
 if(completed!=before){
 faultTicks=100;
 visualStage=completed;
 if(completed>=7&&before<7)notice(client,"RENDERER: тени сущностей отключены");
 if(completed>=3&&before<3)notice(client,"AUDIO: музыка заменяется тревожными звуками");
 }
 
 if(completed==30&&remaining.isEmpty()){finished=true;status="ЦЕЛОСТНОСТЬ 0% — СИСТЕМА РАЗРУШЕНА";}
}
private void hazards(MinecraftClient client,int stage){
 var server=client.getServer();
 if(server==null||client.player==null)return;
 var uuid=client.player.getUuid();
 server.execute(()->{
 ServerPlayerEntity player=server.getPlayerManager().getPlayer(uuid);
 if(player==null||player.isCreative()||player.isSpectator())return;
 var world=player.getServerWorld();
 var center=player.getBlockPos();
 var rng=world.getRandom();
 int attempts=stage*2;
 int event= rng.nextInt(12);
 if(stage>=9 && event==8){
 var mobs=world.getEntitiesByClass(net.minecraft.entity.mob.MobEntity.class,player.getBoundingBox().expand(24),mob->mob.isAlive()&&!mob.hasCustomName());
 if(!mobs.isEmpty()){
 var mob=mobs.get(rng.nextInt(mobs.size()));
 mob.discard();
 notice(client,"ENTITY ENGINE: моб исчез");
 }
 }
 if(stage>=11 && event==9){
 var mobs=world.getEntitiesByClass(net.minecraft.entity.mob.MobEntity.class,player.getBoundingBox().expand(24),mob->mob.isAlive());
 if(!mobs.isEmpty()){
 var mob=mobs.get(rng.nextInt(mobs.size()));
 mob.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING,200,0));
 mob.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED,200,1));
 notice(client,"ENTITY ENGINE: аномальное поведение мобов");
 }
 }
 if(stage>=13 && event==10){
 player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION,220,0));
 notice(client,"LIGHT ENGINE: неестественная яркость");
 }
 if(stage>=16 && event==11){
 var stack=player.getMainHandStack();
 if(stack.isDamageable()&&stack.getDamage()<stack.getMaxDamage()-1){
 stack.setDamage(Math.min(stack.getMaxDamage()-1,stack.getDamage()+Math.max(1,stack.getMaxDamage()/12)));
 notice(client,"ITEM ENGINE: инструмент повреждён");
 }
 }
 if(stage>=8 && stage>chunkStage && (stage%3==2||stage==30)){
 chunkStage=stage;
 int cx=(center.getX()>>4)+(rng.nextBoolean()?2:-2);
 int cz=(center.getZ()>>4)+rng.nextInt(5)-2;
 String key=world.getRegistryKey().getValue()+":"+cx+":"+cz;
 if(!erasedChunks.contains(key)&&world.isChunkLoaded(new BlockPos(cx*16,center.getY(),cz*16))){
 erasedChunks.add(key);
 int low=world.getBottomY(),high=world.getTopY();
 // Clear in bounded 16-high slices across server ticks, no region-file writes.
 for(int y=low;y<high;y+=16){
 final int from=y,to=Math.min(y+15,high-1);
 final String command="fill "+(cx*16)+" "+from+" "+(cz*16)+" "+(cx*16+15)+" "+to+" "+(cz*16+15)+" minecraft:air replace";
 // Queue slices for later ticks rather than one giant synchronous edit.
 chunkJobs.add(new ChunkJob(world,command));
 }
 notice(client,"CHUNK ENGINE: стирание чанка "+cx+", "+cz);
 }
 }
 if(stage>=3 && event==0){world.setWeather(0,600,true,stage>=12);notice(client,"WEATHER ENGINE: отказ погодного цикла");}
 if(stage>=6 && event==1){world.setTimeOfDay(world.getTimeOfDay()+1200);notice(client,"WORLD CLOCK: скачок времени");}
 if(stage>=8 && event==2){player.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA,100,0));notice(client,"CAMERA: нарушение ориентации");}
 if(stage>=10 && event==3){player.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS,45,0));notice(client,"LIGHT ENGINE: кратковременный отказ");}
 if(stage>=12 && event==4){player.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION,25,0));notice(client,"GRAVITY: сбой");}
 if(stage>=15 && event==5){player.getHungerManager().addExhaustion(3.0f);notice(client,"METABOLISM: потеря энергии");}
 if(stage>=18 && event==6){player.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER,40,0));notice(client,"HEALTH SYSTEM: повреждение");}
 if(stage>=22 && event==7){player.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON,80,0));notice(client,"STATUS ENGINE: повреждение");}
 for(int i=0;i<attempts;i++){
 BlockPos pos=center.add(rng.nextInt(13)-6,rng.nextInt(9)-4,rng.nextInt(13)-6);
 if(!world.isChunkLoaded(pos))continue;
 var state=world.getBlockState(pos);
 if(state.hasBlockEntity())continue;
 boolean eligible=false;
 for(Block block:ERODIBLE)if(state.isOf(block)){eligible=true;break;}
 if(eligible){
 if(stage>=12 && rng.nextInt(4)==0)world.setBlockState(pos,Blocks.COBWEB.getDefaultState(),3);
 else world.setBlockState(pos,Blocks.AIR.getDefaultState(),3);
 }
 }
 if(stage>=5)player.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE,60,Math.min(3,stage/10),false,false));
 if(stage>=10)player.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER,60,stage/10,false,false));
 if(stage>=15)player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS,60,stage/15,false,false));
 if(stage>=20)player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS,60,stage/15,false,false));
 if(stage>=25)player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS,60,0,false,false));
 });
}
private void notice(MinecraftClient client,String message){
 client.execute(()->{fault=message;faultTicks=100;events++;});
}
private void hud(DrawContext c){
 MinecraftClient client=MinecraftClient.getInstance();
 if(client.world==null||client.getServer()==null)return;
 if(!armed){c.drawTextWithShadow(client.textRenderer,"F8: начать разрушение (изменяет мир!)",8,8,0xFFAA55);return;}
 if(!started)return;
 int w=c.getScaledWindowWidth(),h=c.getScaledWindowHeight();
 float damage=total==0?0:completed/30.0f;
 int panel=Math.min(w-4,310);
 c.fill(4,4,panel,70,0xB0101010);
 long seconds=Math.max(0,((completed+1)*MINUTE-elapsed+999_999_999L)/1_000_000_000L);
 c.drawTextWithShadow(client.textRenderer,"SELF DESTRUCTION | "+Math.round((1-damage)*100)+"% | x"+speed+" | "+(finished?"STOP":String.format("%02d:%02d",(seconds/speed)/60,(seconds/speed)%60)),8,8,0xFF5555);
 c.drawTextWithShadow(client.textRenderer,client.textRenderer.trimToWidth(status,Math.max(1,w-16)),8,22,0xFFFFFF);
 if(!lost.isEmpty())c.drawTextWithShadow(client.textRenderer,lost.getLast().description(),8,36,0xFFAAAA);
 c.drawTextWithShadow(client.textRenderer,"F9 + / F10 - | сбои: "+events,8,47,0xAAAAAA);
 if(faultTicks>0)c.drawTextWithShadow(client.textRenderer,client.textRenderer.trimToWidth(fault,Math.max(1,w-16)),8,76,0xFF5555);
 c.fill(8,62,panel-4,65,0xFF444444);
 c.fill(8,62,8+(int)(Math.max(0,panel-12)*(1-damage)),65,0xFFFF5555);
}
}
