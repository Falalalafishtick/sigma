package com.rankedsmp.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class RankedSMPPlugin extends JavaPlugin implements Listener, TabCompleter {
    private NamespacedKey swordTypeKey;
    private final Map<UUID, Long> dashCooldowns = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        swordTypeKey = new NamespacedKey(this, "sword_type");
        Bukkit.getPluginManager().registerEvents(this, this);
        if (getCommand("rankedsmp") != null) {
            getCommand("rankedsmp").setExecutor(this);
            getCommand("rankedsmp").setTabCompleter(this);
        }
        getLogger().info("RankedSMP enabled. Use /rankedsmp give <player> <type>.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("rankedsmp.admin")) {
            sender.sendMessage(Component.text("You don't have permission to use this command.", NamedTextColor.RED));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            sender.sendMessage(Component.text("RankedSMP config reloaded.", NamedTextColor.GREEN));
            return true;
        }
        if (args.length != 3 || !args[0].equalsIgnoreCase("give")) {
            sender.sendMessage(Component.text("Usage: /rankedsmp give <player> <dash|strike|lifestealer>", NamedTextColor.YELLOW));
            sender.sendMessage(Component.text("       /rankedsmp reload", NamedTextColor.YELLOW));
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(Component.text("That player must be online.", NamedTextColor.RED));
            return true;
        }
        String type = args[2].toLowerCase();
        if (!type.equals("dash") && !type.equals("strike") && !type.equals("lifestealer")) {
            sender.sendMessage(Component.text("Unknown sword. Choose dash, strike, or lifestealer.", NamedTextColor.RED));
            return true;
        }
        target.getInventory().addItem(createSword(type)).values().forEach(item ->
                target.getWorld().dropItemNaturally(target.getLocation(), item));
        sender.sendMessage(Component.text("Gave " + type + " sword to " + target.getName() + ".", NamedTextColor.GREEN));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("rankedsmp.admin")) return List.of();

        if (args.length == 1) {
            return matching(List.of("give", "reload"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            List<String> onlinePlayers = Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .toList();
            return matching(onlinePlayers, args[1]);
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            return matching(List.of("dash", "strike", "lifestealer"), args[2]);
        }
        return List.of();
    }

    private List<String> matching(List<String> choices, String input) {
        String prefix = input.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String choice : choices) {
            if (choice.toLowerCase(Locale.ROOT).startsWith(prefix)) matches.add(choice);
        }
        return matches;
    }

    private ItemStack createSword(String type) {
        ItemStack item = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(swordTypeKey, PersistentDataType.STRING, type);

        switch (type) {
            case "dash" -> {
                meta.displayName(Component.text("DASH SWORD", NamedTextColor.AQUA));
                meta.lore(java.util.List.of(
                        Component.text("RANKEDSMP • LEGENDARY ARMORY", NamedTextColor.DARK_GRAY),
                        Component.empty(),
                        Component.text("SURGE IN THE DIRECTION YOU FACE", NamedTextColor.WHITE),
                        Component.text("SNEAK + RIGHT-CLICK", NamedTextColor.AQUA),
                        Component.text("45s COOLDOWN", NamedTextColor.GRAY),
                        Component.empty(),
                        Component.text("ACTIVE ABILITY", NamedTextColor.DARK_GRAY)
                ));
                meta.setItemModel(new NamespacedKey("rankedsmp", "dash_sword"));
            }
            case "strike" -> {
                meta.displayName(Component.text("STRIKE SWORD", NamedTextColor.GOLD));
                meta.lore(java.util.List.of(
                        Component.text("RANKEDSMP • LEGENDARY ARMORY", NamedTextColor.DARK_GRAY),
                        Component.empty(),
                        Component.text("15% CHANCE TO STRIKE LIGHTNING", NamedTextColor.WHITE),
                        Component.text("+3 DAMAGE • ON HIT", NamedTextColor.GOLD),
                        Component.empty(),
                        Component.text("PASSIVE ABILITY", NamedTextColor.DARK_GRAY)
                ));
                meta.setItemModel(new NamespacedKey("rankedsmp", "strike_sword"));
            }
            default -> {
                meta.displayName(Component.text("LIFESTEALER", NamedTextColor.LIGHT_PURPLE));
                meta.lore(java.util.List.of(
                        Component.text("RANKEDSMP • LEGENDARY ARMORY", NamedTextColor.DARK_GRAY),
                        Component.empty(),
                        Component.text("20% CHANCE TO RESTORE 2 HEARTS", NamedTextColor.WHITE),
                        Component.text("ON HIT", NamedTextColor.LIGHT_PURPLE),
                        Component.empty(),
                        Component.text("PASSIVE ABILITY", NamedTextColor.DARK_GRAY)
                ));
                meta.setItemModel(new NamespacedKey("rankedsmp", "lifestealer"));
            }
        }
        item.setItemMeta(meta);
        return item;
    }

    private String getSwordType(ItemStack item) {
        if (item == null || item.getType() != Material.NETHERITE_SWORD || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(swordTypeKey, PersistentDataType.STRING);
    }

    @EventHandler
    public void onDash(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Player player = event.getPlayer();
        if (!player.isSneaking() || !"dash".equals(getSwordType(event.getItem()))) return;

        long now = System.currentTimeMillis();
        long cooldownMs = getConfig().getLong("dash.cooldown-seconds", 45) * 1000L;
        long readyAt = dashCooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (now < readyAt) {
            long remaining = (readyAt - now + 999) / 1000;
            player.sendActionBar(Component.text("Dash ready in " + remaining + "s", NamedTextColor.RED));
            return;
        }

        Vector direction = player.getLocation().getDirection().normalize();
        double horizontal = getConfig().getDouble("dash.horizontal-power", 1.65);
        double vertical = getConfig().getDouble("dash.vertical-power", 0.25);
        Vector velocity = direction.multiply(horizontal).setY(direction.getY() * horizontal + vertical);
        player.setVelocity(velocity);
        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 18, 0.35, 0.25, 0.35, 0.04);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 0.7f, 1.7f);
        dashCooldowns.put(player.getUniqueId(), now + cooldownMs);
        player.sendActionBar(Component.text("DASH!", NamedTextColor.AQUA));
    }

    @EventHandler
    public void onSwordHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;
        String type = getSwordType(attacker.getInventory().getItemInMainHand());
        if (type == null) return;

        if (type.equals("strike")) {
            event.setDamage(event.getDamage() + getConfig().getDouble("strike.bonus-damage", 3.0));
            if (event.getEntity() instanceof Player target && roll(getConfig().getDouble("strike.lightning-chance", 15))) {
                target.getWorld().strikeLightning(target.getLocation());
                attacker.sendActionBar(Component.text("LIGHTNING STRIKE!", NamedTextColor.GOLD));
            }
        } else if (type.equals("lifestealer") && roll(getConfig().getDouble("lifestealer.heal-chance", 20))) {
            double amount = getConfig().getDouble("lifestealer.heal-amount", 4.0);
            double maxHealth = attacker.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue();
            attacker.setHealth(Math.min(maxHealth, attacker.getHealth() + amount));
            attacker.getWorld().spawnParticle(Particle.HEART, attacker.getLocation().add(0, 1, 0), 5, 0.35, 0.35, 0.35, 0.02);
            attacker.getWorld().playSound(attacker.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.45f, 1.8f);
            attacker.sendActionBar(Component.text("LIFESTEAL +" + (amount / 2.0) + " hearts", NamedTextColor.LIGHT_PURPLE));
        }
    }

    private boolean roll(double percentage) {
        return ThreadLocalRandom.current().nextDouble(100.0) < Math.max(0.0, Math.min(100.0, percentage));
    }
}
