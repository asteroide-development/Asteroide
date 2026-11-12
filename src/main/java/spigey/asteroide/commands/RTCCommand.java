package spigey.asteroide.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.meteorclient.utils.misc.MeteorStarscript;
import meteordevelopment.meteorclient.utils.misc.text.MeteorClickEvent;
import meteordevelopment.starscript.Script;
import meteordevelopment.starscript.compiler.Compiler;
import meteordevelopment.starscript.compiler.Parser;
import meteordevelopment.starscript.utils.StarscriptError;
import net.minecraft.command.CommandSource;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import spigey.asteroide.AsteroideAddon;
import spigey.asteroide.modules.RTCSettingsModule;
import spigey.asteroide.utils.OnlineUsers;
import spigey.asteroide.utils.UsernameHash;
import spigey.asteroide.utils.ws;

public class RTCCommand extends Command {
    public RTCCommand() {
        super("rtc", "Asteroide RTC");
    }

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.then(argument("message", StringArgumentType.greedyString()).executes(context -> {
            ws.sendChat(compile(StringArgumentType.getString(context, "message")).split(" "));
            return SINGLE_SUCCESS;
        }));

        builder.then(literal("online").executes(ctx ->{
            info(String.format("There are currently %d users online. To check whether a specific user is online, type their name.", AsteroideAddon.users.size()));
            return SINGLE_SUCCESS;
        }));

        builder.then(literal("online").then(argument("username", StringArgumentType.string()).executes(ctx ->{
            String username = StringArgumentType.getString(ctx, "username");
            OnlineUsers.User instance = AsteroideAddon.users.stream().filter(u -> u.u.equals(UsernameHash.hash(username))).findFirst().orElse(null);
            if(instance != null) info("§f%s§7 is currently §aonline§7 and %s",
                username, instance.f ? "§f§lcan not§r§7 receive your messages." : "§f§lcan§r§7 receive your messages!"
            );
            else info(String.format("Could not find §f%s§7 online. Remember usernames are case-sensitive.", username));
            return SINGLE_SUCCESS;
        })));

        builder.then(literal("hide").executes(ctx ->{
            RTCSettingsModule rtc = Modules.get().get(RTCSettingsModule.class);
            boolean willHide = !rtc.hideMessages.get();
            rtc.hideMessages.set(willHide);
            if(!rtc.isActive()) rtc.toggle();
            info("§fRTC messages are now " + (willHide ? "§c§lHIDDEN" : "§a§lSHOWN") + "§f. Type §7.rtc hide§f again to " + (willHide ? "show" : "hide") + "§f them.");
            return SINGLE_SUCCESS;
        }));

        builder.then(literal("discord").executes(ctx ->{
            mc.player.sendMessage(getButton(Text.literal("§8§l[§c§lAsteroide§8§l]§7 Join our Discord")), false);
            return SINGLE_SUCCESS;
        }));

        builder.then(literal("reconnect").executes(ctx -> {
            info("Attempting to reconnect");
            ws.reConnect();
            return SINGLE_SUCCESS;
        }));

        builder.then(literal("settings").executes(ctx -> {
            Utils.screenToOpen = GuiThemes.get().moduleScreen(Modules.get().get(RTCSettingsModule.class));
            return SINGLE_SUCCESS;
        }));

        builder.then(literal("keep typing to send a message").executes(ctx -> SINGLE_SUCCESS));
    }

    private static MutableText getButton(MutableText message){
        MutableText Button = Text.literal("§8[ §9HERE §8]");
        Button.setStyle(Button.getStyle()
            .withClickEvent(new MeteorClickEvent(
                ClickEvent.Action.OPEN_URL,
                "https://discord.gg/QFzE3UzdpQ"
            ))
            .withHoverEvent(new HoverEvent(
                HoverEvent.Action.SHOW_TEXT,
                Text.literal("§7discord.gg/QFzE3UzdpQ")
            ))
        );
        return message.append(" ").append(Button);
    }

    public static String compile(String script) { // Partly from meteor rejects https://github.com/AntiCope/meteor-rejects/blob/master/src/main/java/anticope/rejects/modules/ChatBot.java
        if(!Modules.get().get(RTCSettingsModule.class).starscript.get()) return script;
        if(script == null) return script;
        Parser.Result result = Parser.parse(script);
        if (result.hasErrors()) { MeteorStarscript.printChatError(result.errors.get(0)); return script; }
        Script compiled = Compiler.compile(result);
        if(compiled == null){ return script; }
        String output = MeteorStarscript.ss.run(compiled).text;
        try { return output == null ? script : output; }
        catch(StarscriptError e){ MeteorStarscript.printChatError(e); return script; }
    }
}
