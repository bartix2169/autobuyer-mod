package com.autobuyerMC.autobuyer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;

public class AutoBuyer {

    private static String targetItem = "";
    private static int maxPrice = 0;

    public static void setTarget(String item, int price) {
        targetItem = item.toLowerCase();
        maxPrice = price;
    }

    public static void checkScreen(Screen screen) {
        if (!(screen instanceof AbstractContainerScreen<?> container)) return;

        for (Slot slot : container.getMenu().slots) {
            ItemStack stack = slot.getItem();
            if (stack.isEmpty()) continue;

            String hoverName = stack.getHoverName().getString().toLowerCase();

            if (hoverName.contains(targetItem)) {
                int price = extractPrice(stack);
                if (price <= maxPrice) {
                    clickSlot(container, slot.index);
                }
            }
        }
    }

    private static int extractPrice(ItemStack stack) {
        for (Component line : stack.getTooltipLines(null, TooltipFlag.Default.NORMAL)) {
            String text = line.getString().replaceAll("[^0-9]", "");
            if (!text.isEmpty()) {
                return Integer.parseInt(text);
            }
        }
        return Integer.MAX_VALUE;
    }

    private static void clickSlot(AbstractContainerScreen<?> screen, int slot) {
        Minecraft mc = Minecraft.getInstance();
        mc.gameMode.handleInventoryMouseClick(
            screen.getMenu().containerId,
            slot,
            0,
            ClickType.PICKUP,
            mc.player
        );
    }
}