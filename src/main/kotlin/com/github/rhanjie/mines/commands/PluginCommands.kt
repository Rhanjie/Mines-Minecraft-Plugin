package com.github.rhanjie.mines.commands

import org.bukkit.ChatColor
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import java.lang.StringBuilder

class PluginCommands : CommandExecutor {
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (args.size == 0)
            return helpCommand(sender)

        when (args[0].toLowerCase()) {
            "h", "help" -> return helpCommand(sender)
            "i", "info" -> return infoCommand(sender)
            //...

            else -> sender.sendMessage("${ChatColor.RED}Nieznana komenda!")
        }


        return false
    }

    private fun helpCommand(sender: CommandSender): Boolean {
        val help = StringBuilder().apply {
            append("--- [LISTA KOMEND] ---\n")
            append("${ChatColor.GREEN}/mines help\n")
            append("${ChatColor.GREEN}/mines info\n")
        }

        sender.sendMessage(help.toString())
        return true
    }

    private fun infoCommand(sender: CommandSender): Boolean {
        val help = StringBuilder().apply {
            append("${ChatColor.GREEN}Mines 1.0-SNAPSHOT\n")
            append("Author: ${ChatColor.GOLD}Marcin 'RhAnjiE' Dyla\n")
        }

        sender.sendMessage(help.toString())
        return true
    }
}