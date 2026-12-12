package com.example.autoclicker;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.lwjgl.glfw.GLFW;

@Mod(AutoClickerMod.MOD_ID)
public final class AutoClickerMod {
    public static final String MOD_ID = "autoclicker";

    public AutoClickerMod() {
        // Mod ini hanya berjalan di client
        if (FMLEnvironment.dist == Dist.CLIENT) {
            Client.init();
        }
    }

    private static final class Client {
        private static final KeyMapping.Category CATEGORY =
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        private static final KeyMapping KEY_MASTER = key("master", GLFW.GLFW_KEY_K);
        private static final KeyMapping KEY_HOLD_LEFT = key("hold_left", GLFW.GLFW_KEY_R);
        private static final KeyMapping KEY_HOLD_RIGHT = key("hold_right", GLFW.GLFW_KEY_V);
        private static final KeyMapping KEY_SWING = key("swing", GLFW.GLFW_KEY_B);
        private static final KeyMapping KEY_SLOWER = key("slower", GLFW.GLFW_KEY_LEFT_BRACKET);
        private static final KeyMapping KEY_FASTER = key("faster", GLFW.GLFW_KEY_RIGHT_BRACKET);

        private static boolean master = true;
        private static boolean holdLeft;
        private static boolean holdRight;
        private static boolean swing;

        // Apakah tombol sedang ditahan oleh mod
        private static boolean pressingLeft;
        private static boolean pressingRight;

        // 0 = ikut cooldown senjata, selain itu jeda dalam tick (20 tick = 1 detik)
        private static int swingDelay = 0;
        private static int swingTimer = 0;

        private static KeyMapping key(String name, int code) {
            return new KeyMapping("key." + MOD_ID + "." + name, InputConstants.Type.KEYSYM, code, CATEGORY);
        }

        static void init() {
            RegisterKeyMappingsEvent.BUS.addListener(Client::registerKeys);
            TickEvent.ClientTickEvent.Pre.BUS.addListener(Client::onTick);
            ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(Client::onLogout);
        }

        private static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(KEY_MASTER);
            event.register(KEY_HOLD_LEFT);
            event.register(KEY_HOLD_RIGHT);
            event.register(KEY_SWING);
            event.register(KEY_SLOWER);
            event.register(KEY_FASTER);
        }

        private static void onTick(TickEvent.ClientTickEvent.Pre event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null || mc.gameMode == null) {
                return;
            }

            handleToggles(mc);

            // Saat inventory, chat, atau menu terbuka, auto click dijeda
            if (mc.screen != null) {
                pressingLeft = false;
                pressingRight = false;
                return;
            }

            pressingLeft = hold(mc.options.keyAttack, master && holdLeft, pressingLeft);
            pressingRight = hold(mc.options.keyUse, master && holdRight, pressingRight);

            if (master && swing) {
                autoSwing(mc);
            }
        }

        private static boolean hold(KeyMapping target, boolean wanted, boolean pressing) {
            if (wanted) {
                if (!pressing) {
                    KeyMapping.click(target.getKey()); // klik pertama, sama seperti menekan mouse
                }
                target.setDown(true);
            } else if (pressing) {
                target.setDown(false);
            }
            return wanted;
        }

        private static void autoSwing(Minecraft mc) {
            if (mc.player.isUsingItem()) {
                return; // sedang makan / pakai shield
            }
            if (swingTimer > 0) {
                swingTimer--;
                return;
            }
            if (swingDelay == 0) {
                if (mc.player.getAttackStrengthScale(0.0F) < 1.0F) {
                    return;
                }
                swingTimer = 1; // beri waktu 1 tick agar cooldown ter-reset
            } else {
                swingTimer = swingDelay - 1;
            }
            KeyMapping.click(mc.options.keyAttack.getKey());
        }

        private static void handleToggles(Minecraft mc) {
            while (KEY_MASTER.consumeClick()) {
                master = !master;
                show(mc, "Auto Clicker: " + onOff(master));
            }
            while (KEY_HOLD_LEFT.consumeClick()) {
                holdLeft = !holdLeft;
                if (holdLeft) swing = false; // keduanya memakai klik kiri
                showMode(mc, "Hold Klik Kiri", holdLeft);
            }
            while (KEY_HOLD_RIGHT.consumeClick()) {
                holdRight = !holdRight;
                showMode(mc, "Hold Klik Kanan", holdRight);
            }
            while (KEY_SWING.consumeClick()) {
                swing = !swing;
                if (swing) {
                    holdLeft = false;
                    swingTimer = 0;
                }
                showMode(mc, "Auto Swing", swing);
            }
            while (KEY_SLOWER.consumeClick()) {
                swingDelay = Math.min(100, swingDelay + 1);
                showDelay(mc);
            }
            while (KEY_FASTER.consumeClick()) {
                swingDelay = Math.max(0, swingDelay - 1);
                showDelay(mc);
            }
        }

        private static String onOff(boolean value) {
            return value ? "§aON" : "§cOFF";
        }

        private static void showMode(Minecraft mc, String name, boolean value) {
            String note = master ? "" : " §e(Auto Clicker sedang OFF)";
            show(mc, name + ": " + onOff(value) + note);
        }

        private static void showDelay(Minecraft mc) {
            swingTimer = 0;
            show(mc, swingDelay == 0
                    ? "Jeda swing: ikut cooldown senjata"
                    : "Jeda swing: " + swingDelay + " tick");
        }

        private static void show(Minecraft mc, String text) {
            mc.player.displayClientMessage(Component.literal(text), true);
        }

        private static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            if (pressingLeft) Minecraft.getInstance().options.keyAttack.setDown(false);
            if (pressingRight) Minecraft.getInstance().options.keyUse.setDown(false);
            master = true;
            holdLeft = holdRight = swing = false;
            pressingLeft = pressingRight = false;
        }
    }
}
