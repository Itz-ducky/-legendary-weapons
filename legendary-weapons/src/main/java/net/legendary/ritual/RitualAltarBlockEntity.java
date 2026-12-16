package net.legendary.ritual;

import net.legendary.LegendaryWeapons;
import net.legendary.ModBlocks;
import net.legendary.ModItems;
import net.legendary.Weapon;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.LinkedHashMap;
import java.util.Map;

public class RitualAltarBlockEntity extends BlockEntity {
    public static final int RITUAL_TICKS = 10 * 60 * 20;   // 10 minutes
    public static final int REVEAL_Y = 3 * 60 * 20;         // minute 3  -> Y
    public static final int REVEAL_X = 6 * 60 * 20;         // minute 6  -> X
    public static final int REVEAL_Z = 9 * 60 * 20;         // minute 9  -> Z

    private Weapon weapon = null;                            // the weapon chosen on this altar
    private final Map<Item, Integer> deposited = new LinkedHashMap<>();
    private int ticks = -1;                                  // -1 = not running

    public RitualAltarBlockEntity(BlockPos pos, BlockState state) { super(ModBlocks.ALTAR_BE, pos, state); }

    public boolean running() { return ticks >= 0; }

    // ---------- interaction ----------
    public void interact(ServerWorld world, PlayerEntity player) {
        if (running()) {
            int left = (RITUAL_TICKS - ticks) / 20;
            player.sendMessage(Text.literal("§5The ritual for " + weapon.display + " is running: " + (left / 60) + "m " + (left % 60) + "s left."), true);
            return;
        }
        ItemStack held = player.getMainHandStack();
        if (held.isEmpty()) {
            if (player.isSneaking()) chooseNextWeapon(world, player);
            else showStatus(player);
            return;
        }
        if (weapon == null) { player.sendMessage(Text.literal("§eSneak + right click with an empty hand to choose a weapon."), true); return; }
        if (LegendaryWeapons.isTaken(world, weapon)) { player.sendMessage(Text.literal("§c" + weapon.display + " already exists or is being crafted."), true); return; }
        int need = weapon.recipe().getOrDefault(held.getItem(), 0) - deposited.getOrDefault(held.getItem(), 0);
        if (need <= 0) { player.sendMessage(Text.literal("§7The altar doesn't need that (more of it)."), true); return; }
        int give = Math.min(need, held.getCount());
        held.decrement(give);
        deposited.merge(held.getItem(), give, Integer::sum);
        markDirty();
        if (isComplete()) start(world);
        else showStatus(player);
    }

    private void chooseNextWeapon(ServerWorld world, PlayerEntity player) {
        if (!deposited.isEmpty()) { player.sendMessage(Text.literal("§cThe altar already holds materials. Break it to get them back."), true); return; }
        Weapon[] all = Weapon.values();
        int start = weapon == null ? -1 : weapon.ordinal();
        for (int i = 1; i <= all.length; i++) {
            Weapon c = all[(start + i) % all.length];
            if (!LegendaryWeapons.isTaken(world, c)) { weapon = c; markDirty(); showStatus(player); return; }
        }
        player.sendMessage(Text.literal("§cAll legendary weapons already exist."), true);
    }

    private void showStatus(PlayerEntity player) {
        if (weapon == null) { player.sendMessage(Text.literal("§eSneak + right click with an empty hand to choose a weapon."), true); return; }
        StringBuilder sb = new StringBuilder("§d" + weapon.display + " needs: ");
        weapon.recipe().forEach((item, n) -> {
            int have = deposited.getOrDefault(item, 0);
            sb.append(have >= n ? "§a" : "§f").append(have).append("/").append(n).append(" ")
              .append(item.getName().getString()).append("§7, ");
        });
        player.sendMessage(Text.literal(sb.toString()), false);
    }

    private boolean isComplete() {
        for (Map.Entry<Item, Integer> e : weapon.recipe().entrySet())
            if (deposited.getOrDefault(e.getKey(), 0) < e.getValue()) return false;
        return true;
    }

    // ---------- ritual ----------
    private void start(ServerWorld world) {
        LegendaryWeapons.setTaken(world, weapon, true);
        ticks = 0;
        world.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, true); // keeps the timer running on a sleepy server
        broadcast(world, "§5§lA ritual for " + weapon.display + " has begun! It completes in 10 minutes.");
        markDirty();
    }

    public static void tick(World w, BlockPos p, BlockState s, RitualAltarBlockEntity be) {
        if (!(w instanceof ServerWorld world) || !be.running()) return;
        be.ticks++;
        if (be.ticks == REVEAL_Y) be.broadcast(world, "§5The ritual for " + be.weapon.display + " reveals: §fY = " + p.getY());
        if (be.ticks == REVEAL_X) be.broadcast(world, "§5The ritual for " + be.weapon.display + " reveals: §fX = " + p.getX());
        if (be.ticks == REVEAL_Z) be.broadcast(world, "§5The ritual for " + be.weapon.display + " reveals: §fZ = " + p.getZ());
        if (be.ticks >= RITUAL_TICKS) be.finish(world, p);
        if (be.ticks % 200 == 0) be.markDirty();
    }

    private void finish(ServerWorld world, BlockPos p) {
        ItemEntity drop = new ItemEntity(world, p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, ModItems.create(weapon, world));
        drop.setNeverDespawn();
        drop.setInvulnerable(true);
        drop.setGlowing(true);
        world.spawnEntity(drop);
        broadcast(world, "§6§l" + weapon.display + " has been forged!");
        world.setChunkForced(p.getX() >> 4, p.getZ() >> 4, false);
        deposited.clear();
        ticks = -1;
        weapon = null; // weapon stays "taken" until /legendary reset
        markDirty();
    }

    /** Called when the altar is broken. Gives back materials, and frees the weapon if the ritual was running. */
    public void cancelAndRefund(ServerWorld world, BlockPos p) {
        if (running()) {
            LegendaryWeapons.setTaken(world, weapon, false);
            world.setChunkForced(p.getX() >> 4, p.getZ() >> 4, false);
            broadcast(world, "§cThe ritual for " + weapon.display + " was broken!");
        }
        for (Map.Entry<Item, Integer> e : deposited.entrySet()) {
            int left = e.getValue();
            while (left > 0) {
                int n = Math.min(left, e.getKey().getMaxCount());
                world.spawnEntity(new ItemEntity(world, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, new ItemStack(e.getKey(), n)));
                left -= n;
            }
        }
        deposited.clear();
        ticks = -1;
    }

    private void broadcast(ServerWorld world, String msg) {
        world.getServer().getPlayerManager().broadcast(Text.literal(msg), false);
    }

    // ---------- saving ----------
    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        view.putString("weapon", weapon == null ? "" : weapon.name());
        view.putInt("ticks", ticks);
        StringBuilder sb = new StringBuilder();
        deposited.forEach((i, n) -> sb.append(Registries.ITEM.getId(i)).append('=').append(n).append(';'));
        view.putString("deposited", sb.toString());
    }

    @Override
    protected void readData(ReadView view) {
        super.readData(view);
        weapon = Weapon.byName(view.getString("weapon", ""));
        ticks = view.getInt("ticks", -1);
        deposited.clear();
        for (String part : view.getString("deposited", "").split(";")) {
            String[] kv = part.split("=");
            if (kv.length == 2) deposited.put(Registries.ITEM.get(Identifier.of(kv[0])), Integer.parseInt(kv[1]));
        }
    }
}
