package de.dmonski.the_three_legacies.entity;

import java.util.*;
import de.dmonski.the_three_legacies.item.ModItems;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.*;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.dialog.*;
import net.minecraft.server.dialog.action.StaticAction;
import net.minecraft.server.dialog.body.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class JourneyMenu {
    private static Component tr(String key,Object...args) { return Component.translatable("path."+key,args); }

    static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher,registry,selection) -> {
            var root=Commands.literal("legacy").executes(c -> { status(c.getSource().getPlayerOrException()); return 1; });
            for (String action:List.of("submit","fight"))
                root.then(Commands.literal(action).executes(c ->
                        ThroneFinale.vote(c.getSource().getPlayerOrException(),action.equals("submit")) ? 1 : 0));
            for (var option:Legacy.values()) {
                if (option==Legacy.UNDECIDED) continue;
                root.then(Commands.literal("choose_"+option.id).executes(c -> {
                    confirm(c.getSource().getPlayerOrException(),option);
                    return 1;
                }));
                root.then(Commands.literal("confirm_"+option.id).executes(c -> {
                    var p=c.getSource().getPlayerOrException();
                    var pending=p.getAttached(PENDING);
                    p.removeAttached(PENDING);
                    if (pending==option && Campaign.change(p,option)) { status(p); return 1; }
                    return 0;
                }));
            }
            for (var e:Element.GUARDIANS) {
                root.then(Commands.literal("restore_"+e.id)
                        .executes(c -> { Campaign.recover(c.getSource().getPlayerOrException(),e); return 1; }));
            }
            root.then(Commands.literal("cancel").executes(c -> {
                c.getSource().getPlayerOrException().removeAttached(PENDING);
                return 1;
            }));
            root.then(Commands.literal("switch").executes(c -> {
                var p=c.getSource().getPlayerOrException();
                if (Campaign.nearGuide(p)) choose(p);
                return 1;
            }));
            root.then(Commands.literal("power").executes(c -> { Powers.activate(c.getSource().getPlayerOrException()); return 1; }));
            for (var action:List.of("gate","return","rule","resist","lore","balance")) {
                root.then(Commands.literal(action).executes(c -> {
                    var p=c.getSource().getPlayerOrException();
                    if (action.equals("lore")) lore(p);
                    else Trials.action(p,action);
                    return 1;
                }));
            }
            dispatcher.register(root);
        });
    }

    private static final net.fabricmc.fabric.api.attachment.v1.AttachmentType<Legacy> PENDING =
            net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry.create(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("the_three_legacies","confirm_path"));

    private static ActionButton button(Component name,String command) {
        return new ActionButton(new CommonButtonData(name,155),
                Optional.of(new StaticAction(new ClickEvent.RunCommand("/legacy"+(command.isEmpty() ? "" : " "+command)))));
    }

    private static void open(ServerPlayer p,Component title,List<Component> lines,List<ActionButton> actions) {
        var body=new ArrayList<DialogBody>();
        for (var line:lines) body.add(new PlainMessage(line,320));
        var common=new CommonDialogData(title,Optional.empty(),true,false,DialogAction.CLOSE,body,List.of());
        p.openDialog(Holder.direct(new MultiActionDialog(common,actions,
                Optional.of(button(tr("close"),"cancel")),2)));
    }

    static void throne(ServerPlayer p) {
        var lines=new ArrayList<Component>();
        lines.add(tr("throne.prompt"));
        if (Campaign.path(p)==Legacy.FREE) lines.add(tr("throne.blessing"));
        open(p,tr("throne.title"),lines,List.of(
                button(tr("throne.submit"),"submit"),button(tr("throne.fight"),"fight")));
    }

    static void dream(ServerPlayer p,int phase) {
        if (phase==3) { choose(p); return; }
        var path=Legacy.HOUSES[phase];
        var color=switch(path) {
            case SOUL -> ChatFormatting.LIGHT_PURPLE;
            case BLOOD -> ChatFormatting.RED;
            default -> ChatFormatting.GOLD;
        };
        p.connection.send(new ClientboundSetTitlesAnimationPacket(5,28,7));
        p.connection.send(new ClientboundSetSubtitleTextPacket(tr("voice."+path.id)));
        p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("path.speaker."+path.id).withStyle(color)));
        p.level().playSound(null,p.blockPosition(),SoundEvents.SOUL_ESCAPE,SoundSource.PLAYERS,.6f,.6f+phase*.3f);
    }

    static void choose(ServerPlayer p) {
        if (Campaign.path(p)==Legacy.UNDECIDED && !Campaign.state(p).getBooleanOr("dream",false)) {
            Campaign.say(p,"sleep");
            return;
        }
        var actions=new ArrayList<ActionButton>();
        var text=new ArrayList<Component>();
        for (var option:Legacy.values()) {
            if (option==Legacy.UNDECIDED) continue;
            text.add(tr("voice."+option.id));
            if (option!=Campaign.path(p)) actions.add(button(option.title(),"choose_"+option.id));
        }
        open(p,tr("dream"),text,actions);
    }

    static void confirm(ServerPlayer p,Legacy option) {
        var old=Campaign.path(p);
        if (option==old) return;
        if (old!=Legacy.UNDECIDED && !Campaign.nearGuide(p)) { Campaign.say(p,"shard"); return; }
        var lines=new ArrayList<Component>();
        lines.add(tr("confirm",option.title()));
        if (old!=Legacy.UNDECIDED) {
            lines.add(tr("cost"));
            if (old.required>0) {
                lines.add(tr("loses",old.title()));
                lines.add(new ItemStack(old.weapon()).getHoverName());
                for (int i=0;i<4;i++) lines.add(new ItemStack(old.piece(i)).getHoverName());
            }
        }
        p.setAttached(PENDING,option);
        open(p,option.title(),lines,List.of(button(tr("accept"),"confirm_"+option.id),button(tr("cancel"),"cancel")));
    }

    private static void lore(ServerPlayer p) {
        var path=Campaign.path(p);
        var lines=new ArrayList<Component>();
        if (path==Legacy.SOUL) {
            for (int i=1;i<=5;i++) lines.add(Component.translatable("legend.page."+i));
        } else {
            lines.add(tr("story."+path.id));
            for (var e:Element.GUARDIANS) if (e.path()==path)
                lines.add(Component.translatable("legend.verse."+e.id));
        }
        open(p,tr("lore"),lines,List.of(button(tr("race"),"")));
    }

    public static void status(ServerPlayer p) {
        var path=Campaign.path(p);
        if (path==Legacy.UNDECIDED) { choose(p); return; }
        var world=p.level().getServer().overworld();
        var global=Legend.data(world);
        var state=Campaign.state(p);
        var lines=new ArrayList<Component>();
        var actions=new ArrayList<ActionButton>();
        if (path.required>0) {
            int count=state.getIntOr(path.id+"_count",0);
            if (!state.getBooleanOr(path.id+"_claimed",false)) {
                if (count<path.required) lines.add(tr("hunt."+path.id,count,path.required));
                else if (state.getBooleanOr(path.id+"_won",false)) lines.add(tr("claim"));
                else {
                    lines.add(tr("ritual."+path.id));
                    if (path!=Legacy.BLOOD) lines.add(tr("runes",Integer.bitCount(state.getIntOr(path.id+"_runes",0))));
                }
                lines.add(tr("tablet_hint"));
            } else lines.add(tr("mission_done"));
            lines.add(tr("requirements",tr(path.armed(p) ? "yes":"no"),path.worn(p),path.essence(p)));
            lines.add(tr("set."+path.id));
            if (path!=Legacy.SOUL) actions.add(button(tr("power"),"power"));
        } else if (state.getBooleanOr("balance",false)) {
            lines.add(tr("balance_task",Integer.bitCount(state.getIntOr("pillars",0))));
            actions.add(button(tr("listen"),"balance"));
        } else lines.add(tr("freedom"));
        var next=Trials.target(p,0);
        if (next!=null) {
            var pos=Legend.site(world,next);
            if (pos!=null) lines.add(tr("target",Component.translatable("legend.place."+next.id),
                    pos.getX(),pos.getY(),pos.getZ()));
            else lines.add(Component.translatable("legend.search"));
        }
        lines.add(tr("race"));
        for (var house:Legacy.HOUSES) lines.add(tr("score",house.title(),Legend.fallen(world,house),
                tr(global.getBooleanOr("finish_"+house.id,false) ? "done" : "running")));
        if (global.contains("winner")) lines.add(tr("winner",global.getStringOr("winner",""),
                tr(global.getStringOr("winner_path",global.getStringOr("era","soul")))));
        else if (global.getBooleanOr("age",false)) lines.add(tr("old_world"));
        actions.add(button(tr("lore"),"lore"));
        if (Campaign.nearGuide(p)) actions.add(button(tr("switch"),"switch"));
        if (global.contains("throne_decided")) {
            lines.add(tr("ruler",global.getStringOr("ruler_name","")));
        } else if (Trials.open(world) && !global.contains(ThroneFinale.PENDING)) {
            String ending=global.getStringOr("ending","open");
            lines.add(global.contains("ruler_name") ? tr("ruler",global.getStringOr("ruler_name","")) : tr("ending."+ending));
            if (Trials.atThrone(p)) {
                if (ending.equals("open") || ending.equals("duel")) actions.add(button(tr("rule"),"rule"));
                if (ending.equals("open") || ending.equals("war")) actions.add(button(tr("resist"),"resist"));
            } else actions.add(button(tr("gate"),"gate"));
            if (state.contains("return")) actions.add(button(tr("return"),"return"));
        }
        open(p,path.title(),lines,actions);
    }
}
