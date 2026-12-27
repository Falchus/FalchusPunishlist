package com.falchus.punishlist.velocity.listeners;

import java.util.UUID;

import com.falchus.lib.minecraft.utils.AdventureUtils;
import com.falchus.punishlist.FalchusPunishlist;
import com.falchus.punishlist.velocity.Main;
import com.velocitypowered.api.event.EventTask;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.command.CommandExecuteEvent;
import com.velocitypowered.api.event.command.CommandExecuteEvent.CommandResult;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent.ChatResult;
import com.velocitypowered.api.proxy.Player;

public class ChatCommandListener {

    private static final Main plugin = Main.getInstance();
    
    public ChatCommandListener() {
    	plugin.getProxy().getEventManager().register(plugin, this);
    }
    
    @SuppressWarnings("deprecation")
	@Subscribe(priority = 100)
    public EventTask onChat(PlayerChatEvent event) {
        if (!FalchusPunishlist.isMute(event.getMessage())) return null;
    	Player player = event.getPlayer();
    	UUID uuid = player.getUniqueId();
    	String ip = player.getRemoteAddress().getAddress().getHostAddress();
        
        return EventTask.resumeWhenComplete(
	    	FalchusPunishlist.mute(uuid, ip).thenAccept(string -> {
	    		if (string == null) return;
	    		player.sendMessage(AdventureUtils.legacy(string));
	    		event.setResult(ChatResult.denied());
	    	})
	    );
    }
    
    @Subscribe(priority = 100)
    public EventTask onCommandExecute(CommandExecuteEvent event) {
    	if (!(event.getCommandSource() instanceof Player player)) return null;
    	if (!FalchusPunishlist.isMute("/" + event.getCommand())) return null;
    	UUID uuid = player.getUniqueId();
    	String ip = player.getRemoteAddress().getAddress().getHostAddress();
    	
    	return EventTask.resumeWhenComplete(
    		FalchusPunishlist.mute(uuid, ip).thenAccept(string -> {
    			if (string == null) return;
    			player.sendMessage(AdventureUtils.legacy(string));
    			event.setResult(CommandResult.denied());
    		})
    	);
    }
}
