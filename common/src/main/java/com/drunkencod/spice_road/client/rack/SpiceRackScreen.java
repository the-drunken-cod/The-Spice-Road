package com.drunkencod.spice_road.client.rack;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import com.drunkencod.spice_road.Constants;
import com.drunkencod.spice_road.client.GuiBackground;
import com.drunkencod.spice_road.client.GuiHelpLabel;
import com.drunkencod.spice_road.client.GuiSlot;
import com.drunkencod.spice_road.client.GuiTheme;
import com.drunkencod.spice_road.rack.SpiceRackMenu;

/**
 * The Spice Rack GUI: the rack's two tiers of four slots above the player's
 * inventory, drawn with the mod's shared background and slot texture, and a
 * button to restock the rack from the player's inventory.
 */
public class SpiceRackScreen extends AbstractContainerScreen<SpiceRackMenu> {

    private static final String KEY_PREFIX = Constants.MOD_ID + ".gui.rack.";
    /** Gap between the help label and the GUI's right edge. */
    private static final int HELP_MARGIN = 8;
    /** Left edge of the Restock button, right of the rack's slots. */
    private static final int RESTOCK_X = 154;
    /** Top edge of the Restock button, centered on the rack's two rows. */
    private static final int RESTOCK_Y = 49;
    /** Width and height of the Restock button. */
    private static final int RESTOCK_SIZE = 12;
    /** Width and height of the Restock button's icon. */
    private static final int RESTOCK_ICON_SIZE = 8;
    /**
     * How much of its brightness the Restock button keeps while it is held down.
     */
    private static final float PRESSED_SHADE = 0.7F;
    private static final ResourceLocation RESTOCK_ICON = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID,
            "textures/gui/spice_rack/restock.png");
    /** The vanilla button's frame, so the button looks like any other. */
    private static final WidgetSprites RESTOCK_FRAME = new WidgetSprites(
            ResourceLocation.withDefaultNamespace("widget/button"),
            ResourceLocation.withDefaultNamespace("widget/button_disabled"),
            ResourceLocation.withDefaultNamespace("widget/button_highlighted"));

    /**
     * @param menu      The rack's menu.
     * @param inventory The player's inventory.
     * @param title     The rack's name.
     */
    public SpiceRackScreen(SpiceRackMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = SpiceRackMenu.WIDTH;
        imageHeight = SpiceRackMenu.HEIGHT;
        inventoryLabelY = SpiceRackMenu.INVENTORY_LABEL_Y;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new RestockButton(leftPos + RESTOCK_X, topPos + RESTOCK_Y, this::restock));
    }

    /** Asks the server to move the spices, all of them if Shift is held. */
    private void restock() {
        if (minecraft != null && minecraft.gameMode != null)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,
                    Screen.hasShiftDown() ? SpiceRackMenu.BUTTON_RESTOCK_ALL : SpiceRackMenu.BUTTON_RESTOCK_MATCHING);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        GuiHelpLabel.render(graphics, font, leftPos + imageWidth - HELP_MARGIN, topPos + titleLabelY, mouseX, mouseY,
                Component.translatable(KEY_PREFIX + "help.tooltip"));
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        GuiBackground.draw(graphics, leftPos, topPos, imageWidth, imageHeight);
        for (Slot slot : menu.slots)
            GuiSlot.draw(graphics, leftPos + slot.x, topPos + slot.y);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int color = GuiTheme.current().getTextColor();
        graphics.drawString(font, title, titleLabelX, titleLabelY, color, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, color, false);
    }

    // #region Restock button

    /**
     * A small button that behaves like a vanilla one, with an icon on top.
     */
    private static final class RestockButton extends Button {

        private boolean pressed;

        private RestockButton(int x, int y, Runnable action) {
            super(x, y, RESTOCK_SIZE, RESTOCK_SIZE, Component.translatable(KEY_PREFIX + "restock"),
                    button -> action.run(), DEFAULT_NARRATION);
            setTooltip(Tooltip.create(getMessage().copy().append(CommonComponents.NEW_LINE)
                    .append(Component.translatable(KEY_PREFIX + "restock.shift").withStyle(ChatFormatting.DARK_GRAY))));
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            pressed = true;
            super.onClick(mouseX, mouseY);
        }

        /**
         * Only takes focus (and so the white outline) when navigating by keyboard, so
         * clicking the button with the mouse doesn't leave it outlined.
         */
        @Override
        public void setFocused(boolean focused) {
            super.setFocused(focused && Minecraft.getInstance().getLastInputType().isKeyboard());
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            // Releasing the mouse away from the button doesn't reach it, so check the mouse
            // itself
            if (!Minecraft.getInstance().mouseHandler.isLeftPressed())
                pressed = false;
            float shade = pressed && isHovered() ? PRESSED_SHADE : 1F;
            graphics.setColor(shade, shade, shade, alpha);
            RenderSystem.enableBlend();
            graphics.blitSprite(RESTOCK_FRAME.get(active, isHoveredOrFocused()), getX(), getY(), width, height);
            int offset = (RESTOCK_SIZE - RESTOCK_ICON_SIZE) / 2;
            graphics.blit(RESTOCK_ICON, getX() + offset, getY() + offset, 0, 0, RESTOCK_ICON_SIZE, RESTOCK_ICON_SIZE,
                    RESTOCK_ICON_SIZE, RESTOCK_ICON_SIZE);
            graphics.setColor(1F, 1F, 1F, 1F);
        }
    }
}
