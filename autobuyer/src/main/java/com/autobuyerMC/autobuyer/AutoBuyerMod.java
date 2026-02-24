package com.autobuyerMC.autobuyer;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

public class AutoBuyerMod implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Rejestracja komendy /cena
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(
                Commands.literal("cena")
                    .then(Commands.argument("item", StringArgumentType.string())
                        .then(Commands.argument("max", IntegerArgumentType.integer())
                            .executes(ctx -> {
                                String itemName = StringArgumentType.getString(ctx, "item");
                                int maxPrice = IntegerArgumentType.getInteger(ctx, "max");

                                AutoBuyer.setTarget(itemName, maxPrice);
                                Minecraft.getInstance().player.sendSystemMessage(
                                    Component.literal("Ustawiono skup: " + itemName + " do " + maxPrice)
                                );
                                return 1;
                            })
                        )
                    )
            );
        });

        // Tick event do AutoBuyera
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                Screen screen = Minecraft.getInstance().screen;
                if (screen != null) {
                    AutoBuyer.checkScreen(screen);
                }
            }
        });
    }
}