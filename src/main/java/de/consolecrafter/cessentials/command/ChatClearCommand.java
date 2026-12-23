package de.consolecrafter.cessentials.command;

import de.consolecrafter.cessentials.CEssentials;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ChatClearCommand implements CommandExecutor {

    private final CEssentials pl;

    public ChatClearCommand(CEssentials pl) {
        this.pl = pl;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("ce.chatclear.use")) {
            pl.messages().send(sender, "no-permission");
            return true;
        }

        for (Player p : pl.getServer().getOnlinePlayers()) {
            for (int i = 0; i < 100; i++) {
                p.sendMessage(Component.empty());
            }
        }

        pl.getServer().broadcast(pl.messages().get("chatclear", "player", sender.getName()));
        return true;
    }
}
