package com.drunkencod.spice_road.rack;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import com.drunkencod.spice_road.advancement.ModCriteriaTriggers;
import com.drunkencod.spice_road.registry.ModMenus;

/**
 * The menu of a Spice Rack: its slots in two rows of four, the upper tier's
 * slots on top, then the player's inventory.
 */
public class SpiceRackMenu extends AbstractContainerMenu {

    /** Width of the GUI. */
    public static final int WIDTH = 176;
    /** Height of the GUI. */
    public static final int HEIGHT = 150;
    /** Left edge of the first slot of a row. */
    public static final int SLOT_X = 53;
    /** Top edge of the upper tier's row. */
    public static final int UPPER_ROW_Y = 18;
    /** Top edge of the lower tier's row. */
    public static final int LOWER_ROW_Y = 36;
    /** Top edge of the inventory's first row. */
    public static final int INVENTORY_Y = 67;
    /** Top edge of the hotbar. */
    public static final int HOTBAR_Y = 125;
    /** Where the inventory's label goes. */
    public static final int INVENTORY_LABEL_Y = 56;

    /** Button ID of the Restock button: moves the spices the rack already holds. */
    public static final int BUTTON_RESTOCK_MATCHING = 0;
    /** Button ID of the Restock button with Shift held: moves every spice. */
    public static final int BUTTON_RESTOCK_ALL = 1;

    private final Container rack;
    private final Player viewer;

    /**
     * Client-side constructor, as created from the menu type.
     *
     * @param containerId The menu ID.
     * @param inventory   The player's inventory.
     */
    public SpiceRackMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(SpiceRackBlockEntity.SLOT_COUNT) {
            @Override
            public boolean canPlaceItem(int slot, ItemStack stack) {
                return SpiceRackBlockEntity.accepts(stack);
            }
        });
    }

    /**
     * @param containerId The menu ID.
     * @param inventory   The player's inventory.
     * @param rack        The rack's contents.
     */
    public SpiceRackMenu(int containerId, Inventory inventory, Container rack) {
        super(ModMenus.SPICE_RACK.get(), containerId);
        checkContainerSize(rack, SpiceRackBlockEntity.SLOT_COUNT);
        this.rack = rack;
        this.viewer = inventory.player;
        rack.startOpen(inventory.player);
        // Menu slots are added in the order the GUI shows them (upper row first), so shift-clicking fills them top to bottom
        for (int tier = SpiceRackBlockEntity.TIERS - 1; tier >= 0; tier--) {
            for (int index = 0; index < SpiceRackBlockEntity.TIER_SIZE; index++) {
                addSlot(new RackSlot(rack, tier * SpiceRackBlockEntity.TIER_SIZE + index, SLOT_X + index * 18,
                        tier == SpiceRackBlockEntity.TIERS - 1 ? UPPER_ROW_Y : LOWER_ROW_Y));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, INVENTORY_Y + row * 18));
        }
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col, 8 + col * 18, HOTBAR_Y));
    }

    /** Syncs as usual, and rewards the viewer once the rack is full. */
    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (viewer instanceof ServerPlayer serverPlayer && SpiceRackBlockEntity.isFull(rack))
            ModCriteriaTriggers.SPICE_RACK_FILLED.get().trigger(serverPlayer);
    }

    @Override
    public boolean stillValid(Player player) {
        return rack.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem())
            return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved = index < SpiceRackBlockEntity.SLOT_COUNT
                ? moveItemStackTo(stack, SpiceRackBlockEntity.SLOT_COUNT, slots.size(), true)
                : moveItemStackTo(stack, 0, SpiceRackBlockEntity.SLOT_COUNT, false);
        if (!moved)
            return ItemStack.EMPTY;
        if (stack.isEmpty())
            slot.setByPlayer(ItemStack.EMPTY);
        else
            slot.setChanged();
        return original;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        rack.stopOpen(player);
    }

    // #region restock

    /**
     * Handles the Restock button: moves the player's matching spices into the rack.
     *
     * @param player The player who clicked.
     * @param id     {@link #BUTTON_RESTOCK_MATCHING} or {@link #BUTTON_RESTOCK_ALL}.
     * @return Whether {@code id} is a button of this menu.
     */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != BUTTON_RESTOCK_MATCHING && id != BUTTON_RESTOCK_ALL)
            return false;
        restock(player, id == BUTTON_RESTOCK_ALL);
        return true;
    }

    /**
     * Moves items from the player's inventory into the rack until the rack is full
     * or nothing is left to move. The main inventory goes first, top-left to
     * bottom-right, then the hotbar, then the off-hand.
     *
     * @param player The player to take from.
     * @param all    Whether to move everything the rack accepts, instead of only
     *               what is already in the rack.
     */
    private void restock(Player player, boolean all) {
        List<ItemStack> present = new ArrayList<>();
        for (int slot = 0; slot < SpiceRackBlockEntity.SLOT_COUNT; slot++) {
            ItemStack stack = rack.getItem(slot);
            if (!stack.isEmpty())
                present.add(stack.copy());
        }
        if (!all && present.isEmpty())
            return;
        for (int index = SpiceRackBlockEntity.SLOT_COUNT; index < slots.size(); index++) {
            if (SpiceRackBlockEntity.isFull(rack))
                return;
            Slot slot = slots.get(index);
            if (restockStack(slot.getItem(), all, present)) {
                if (slot.getItem().isEmpty())
                    slot.setByPlayer(ItemStack.EMPTY);
                else
                    slot.setChanged();
            }
        }
        if (SpiceRackBlockEntity.isFull(rack))
            return;
        ItemStack offhand = player.getInventory().offhand.get(0);
        if (restockStack(offhand, all, present)) {
            if (offhand.isEmpty())
                player.getInventory().offhand.set(0, ItemStack.EMPTY);
            // The off-hand isn't a slot of this menu, so it needs syncing by hand
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(-2, 0, Inventory.SLOT_OFFHAND,
                        player.getInventory().offhand.get(0)));
            }
        }
    }

    /**
     * Moves as much of a stack into the rack as fits, shrinking it.
     *
     * @param stack   The stack to move from.
     * @param all     Whether any stack the rack accepts qualifies.
     * @param present What the rack held when restocking began, which a stack has
     *                to match unless {@code all} is set.
     * @return Whether anything was moved.
     */
    private boolean restockStack(ItemStack stack, boolean all, List<ItemStack> present) {
        if (!SpiceRackBlockEntity.accepts(stack))
            return false;
        if (!all && present.stream().noneMatch(other -> ItemStack.isSameItemSameComponents(other, stack)))
            return false;
        int before = stack.getCount();
        moveItemStackTo(stack, 0, SpiceRackBlockEntity.SLOT_COUNT, false);
        return stack.getCount() != before;
    }

    // #region rack slot

    /** A slot of the rack, which only takes what the rack accepts. */
    private static final class RackSlot extends Slot {

        RackSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return container.canPlaceItem(getContainerSlot(), stack);
        }
    }
}
