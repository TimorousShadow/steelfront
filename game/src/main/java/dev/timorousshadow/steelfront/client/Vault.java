package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.lock.Seal;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.SealPackets;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.PublicKey;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.CLIENT)
public final class Vault {
    private static final int PATIENCE = 1300;
    private static final boolean PACKED = Vault.class.getResource("/steelfront/vault.bin") != null;
    private static final Map<String, byte[]> MESHES = new HashMap<>();
    private static byte[] challenge, nonce;
    private static KeyPair pair;
    private static boolean trusted;
    private static boolean opened;
    private static int age;

    private Vault() {
    }

    public static void listen() {
        SealPackets.Challenge.listener = Vault::challenge;
        SealPackets.Answer.listener = Vault::answer;
    }

    public static boolean sealed() {
        return PACKED && !opened;
    }

    public static boolean trusted() {
        return trusted || !Seal.on();
    }

    public static InputStream mesh(String id) {
        byte[] data = MESHES.get(id);
        return data == null ? null : new ByteArrayInputStream(data);
    }

    private static UUID me(Minecraft mc) {
        UUID own = FMLEnvironment.production ? mc.getUser().getProfileId() : mc.player.getUUID();
        return own == null ? new UUID(0, 0) : own;
    }

    private static void challenge(SealPackets.Challenge packet) {
        if (!Seal.on() || pair != null) {
            return;
        }
        try {
            challenge = packet.nonce();
            nonce = Seal.random(32);
            pair = Seal.pair();
            Net.toServer(new SealPackets.Open(nonce, pair.getPublic().getEncoded(), dev.timorousshadow.steelfront.Steelfront.RELEASE));
        } catch (GeneralSecurityException e) {
            leave("This Java version can't open a secure connection.");
        }
    }

    private static void answer(SealPackets.Answer packet) {
        if (!Seal.on() || pair == null || trusted) {
            return;
        }
        try {
            byte[] text = Seal.transcript(challenge, nonce, pair.getPublic().getEncoded(), packet.key(), me(Minecraft.getInstance()));
            PublicKey pin = Seal.pinned();
            if (pin == null || !Seal.verify(pin, text, packet.signature())) {
                leave("This is not the official Steelfront server.");
                return;
            }
            byte[] secret = Seal.shared(pair.getPrivate(), packet.key(), text);
            byte[] key = Seal.decrypt(Seal.derive(secret, "content"), packet.content());
            if (sealed()) {
                unpack(key);
            }
            Arrays.fill(key, (byte) 0);
            Net.toServer(new SealPackets.Proof(Seal.mac(Seal.derive(secret, "proof"), text)));
            trusted = true;
            LogUtils.getLogger().info("Steelfront server verified");
        } catch (GeneralSecurityException | IllegalArgumentException | IOException e) {
            LogUtils.getLogger().warn("Steelfront handshake failed", e);
            leave("Your Steelfront files are out of date. Open the launcher to update.");
        }
    }

    private static void unpack(byte[] key) throws IOException, GeneralSecurityException {
        byte[] plain;
        try (InputStream in = Vault.class.getResourceAsStream("/steelfront/vault.bin")) {
            plain = Seal.decrypt(key, in.readAllBytes());
        }
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(plain))) {
            for (ZipEntry entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
                byte[] data = zip.readAllBytes();
                String name = entry.getName();
                if (name.endsWith(".json")) {
                    MESHES.put(name.substring(0, name.length() - 5), data);
                } else {
                    Minecraft.getInstance().getTextureManager().register(Steelfront.id("textures/mesh/" + name), new DynamicTexture(NativeImage.read(new ByteArrayInputStream(data))));
                }
            }
        }
        opened = true;
        MeshModel.reload(null);
    }

    private static void leave(String why) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() != null) {
            mc.getConnection().getConnection().disconnect(Component.literal(why));
        }
    }

    private static void reset() {
        challenge = null;
        nonce = null;
        pair = null;
        trusted = false;
        age = 0;
    }

    @SubscribeEvent
    public static void enter(ClientPlayerNetworkEvent.LoggingIn event) {
        age = 0;
        if (Seal.on() && Minecraft.getInstance().hasSingleplayerServer()) {
            event.getConnection().disconnect(Component.literal("Steelfront only runs on its own server."));
        }
    }

    @SubscribeEvent
    public static void exit(ClientPlayerNetworkEvent.LoggingOut event) {
        reset();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && Seal.on() && !trusted && Minecraft.getInstance().player != null && ++age > PATIENCE) {
            leave("This is not the official Steelfront server.");
        }
    }
}
