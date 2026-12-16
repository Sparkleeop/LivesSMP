package me.sparklee.LivesSMP.commands;

import me.sparklee.LivesSMP.LivesSMP;
import me.sparklee.LivesSMP.utils.MessageManager;
import me.sparklee.LivesSMP.utils.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.Arrays;
import java.util.Locale;

public class MainCommand implements CommandExecutor {

    private final LivesSMP plugin;

    public MainCommand(LivesSMP plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length > 0) {
            String subcommand = args[0].toLowerCase(Locale.ROOT);

            if (subcommand.equals("help")) {
                showHelp(sender);
                return true;
            }

            CommandExecutor executor = plugin.getExecutor(subcommand);
            if (executor == null) {
                sender.sendMessage(MessageManager.formatPlaceholders(
                        MessageManager.get("unknown-subcommand", "&cUnknown subcommand: &e%target%"),
                        sender.getName(), args[0], 0
                ));
                return true;
            }

            return executor.onCommand(sender, cmd, subcommand, Arrays.copyOfRange(args, 1, args.length));
        }

        showHelp(sender);
        return true;
    }

    private void showHelp(CommandSender sender) {
        sender.sendMessage(Messages.component(" "));
        sender.sendMessage(Messages.component("<gold><bold>LivesSMP</bold> <gray>v" + plugin.getPluginMeta().getVersion()));
        sender.sendMessage(Messages.component("<gray>Created by <yellow>Sparklee"));
        sender.sendMessage(Messages.component(" "));
        sender.sendMessage(Messages.component("<gold><bold>Commands:</bold>"));
        sender.sendMessage(Messages.component("<gray>----------------------------------"));
        sender.sendMessage(Messages.component("<yellow>/lives <gray>– Check your remaining lives"));
        sender.sendMessage(Messages.component("<yellow>/revive &lt;player&gt; <gray>– Revive a banned player using a Revive Crystal"));
        sender.sendMessage(Messages.component("<yellow>/addlives &lt;player&gt; &lt;amount&gt; <gray>– Add lives to a player"));
        sender.sendMessage(Messages.component("<yellow>/removelives &lt;player&gt; &lt;amount&gt; <gray>– Remove lives from a player"));
        sender.sendMessage(Messages.component("<yellow>/setlives &lt;player&gt; &lt;amount&gt; <gray>– Set a player's lives"));
        sender.sendMessage(Messages.component("<yellow>/checklives &lt;player&gt; <gray>– Check another player's lives"));
        sender.sendMessage(Messages.component("<yellow>/withdrawlife &lt;amount&gt; <gray>– Withdraw lives into Life Shards"));
        sender.sendMessage(Messages.component("<yellow>/toplives <gray>– View the leaderboard of top players"));
        sender.sendMessage(Messages.component("<yellow>/livessmpreload <gray>– Reload the plugin configuration"));
        sender.sendMessage(Messages.component(" "));
        sender.sendMessage(Messages.component("<gray>All commands also work via <yellow>/livessmp <subcommand><gray>!"));
        sender.sendMessage(Messages.component("<gray>----------------------------------"));
        sender.sendMessage(Messages.component(" "));
    }
}
