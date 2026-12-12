package com.immortaladdon.jiumo;

import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** 酒诡同步：服务端 → 客户端 HUD；客户端 → 服务端施卡与烙印。 */
public final class JmNetwork {

    private static final String VERSION = "1";
    private static SimpleChannel CHANNEL;

    private static volatile int drunk;
    private static volatile int drunkMax = JmBalance.DRUNK_MAX_BASE;
    private static volatile int candles;
    private static volatile int candleMax = JmBalance.CANDLES_BASE;
    private static volatile int vomit;
    private static volatile int vomitMax = JmBalance.VOMIT_TICKS_BASE;
    private static volatile int superTicks;
    private static volatile int embrace;
    private static volatile boolean heartbreak;
    private static volatile boolean beloved;
    private static volatile boolean active;
    private static volatile boolean upgraded;
    private static final int[] COOLDOWNS = new int[6];

    private JmNetwork() {
    }

    public static void register() {
        CHANNEL = NetworkRegistry.newSimpleChannel(
                new ResourceLocation(JiumoDLC.MODID, "main"),
                () -> VERSION, VERSION::equals, VERSION::equals);

        CHANNEL.registerMessage(0, StatePacket.class,
                JmNetwork::writeState,
                JmNetwork::readState,
                (msg, supplier) -> {
                    drunk = msg.drunk;
                    drunkMax = msg.max;
                    candles = msg.candles;
                    candleMax = msg.candleMax;
                    vomit = msg.vomit;
                    vomitMax = msg.vomitMax;
                    superTicks = msg.superTicks;
                    embrace = msg.embrace;
                    heartbreak = msg.heartbreak;
                    beloved = msg.beloved;
                    active = msg.active;
                    upgraded = msg.upgraded;
                    System.arraycopy(msg.cooldowns, 0, COOLDOWNS, 0, COOLDOWNS.length);
                    supplier.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(1, CardPacket.class,
                (msg, buf) -> buf.m_130130_(msg.index),
                buf -> new CardPacket(buf.m_130242_()),
                (msg, supplier) -> {
                    supplier.get().enqueueWork(() -> {
                        ServerPlayer player = supplier.get().getSender();
                        if (player != null) {
                            JmCards.cast(player, msg.index);
                        }
                    });
                    supplier.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    static void writeState(StatePacket msg, net.minecraft.network.FriendlyByteBuf buf) {
        buf.m_130130_(msg.drunk);
        buf.m_130130_(msg.max);
        buf.m_130130_(msg.candles);
        buf.m_130130_(msg.candleMax);
        buf.m_130130_(msg.vomit);
        buf.m_130130_(msg.vomitMax);
        buf.m_130130_(msg.superTicks);
        buf.m_130130_(msg.embrace);
        buf.writeBoolean(msg.heartbreak);
        buf.writeBoolean(msg.beloved);
        buf.writeBoolean(msg.active);
        buf.writeBoolean(msg.upgraded);
        for (int cd : msg.cooldowns) {
            buf.m_130130_(cd);
        }
    }

    static StatePacket readState(net.minecraft.network.FriendlyByteBuf buf) {
        int drunk = buf.m_130242_();
        int max = buf.m_130242_();
        int candles = buf.m_130242_();
        int candleMax = buf.m_130242_();
        int vomit = buf.m_130242_();
        int vomitMax = buf.m_130242_();
        int superTicks = buf.m_130242_();
        int embrace = buf.m_130242_();
        boolean heartbreak = buf.readBoolean();
        boolean beloved = buf.readBoolean();
        boolean active = buf.readBoolean();
        boolean upgraded = buf.readBoolean();
        int[] cds = new int[6];
        for (int i = 0; i < cds.length; i++) {
            cds[i] = buf.m_130242_();
        }
        return new StatePacket(drunk, max, candles, candleMax, vomit, vomitMax,
                superTicks, embrace, heartbreak, beloved, active, upgraded, cds);
    }

    public static void sync(ServerPlayer player) {        if (CHANNEL == null || player == null || player.f_8906_ == null) {
            return;
        }
        boolean isPlayer = JmProf.is(player);
        int[] cds = new int[JmCards.ORDER.length];
        for (int i = 0; i < cds.length; i++) {
            cds[i] = JmCards.cooldownLeft(player, JmCards.ORDER[i]);
        }
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new StatePacket(
                JmProf.drunk(player),
                JmProf.drunkMax(player),
                JmProf.candleCount(player),
                JmProf.candleMax(player),
                JmProf.vomitTicks(player),
                JmProf.vomitMax(player),
                JmProf.superTicks(player),
                com.immortaldlc.core.DlcPlayerData.number(player, JmProf.K_EMBRACE),
                JmBuffs.HEARTBREAK != null && com.immortaldlc.core.DlcBuffs.has(player, JmBuffs.HEARTBREAK),
                JmProf.beloved(player) != null,
                isPlayer,
                JmProf.upgraded(player),
                cds));
    }

    public static void sendCard(int index) {
        if (CHANNEL != null) {
            CHANNEL.sendToServer(new CardPacket(index));
        }
    }

    public static int drunk() {
        return drunk;
    }

    public static int max() {
        return Math.max(1, drunkMax);
    }

    public static int candles() {
        return candles;
    }

    public static int candleMax() {
        return Math.max(1, candleMax);
    }

    public static int vomit() {
        return vomit;
    }

    public static int vomitMax() {
        return Math.max(1, vomitMax);
    }

    public static int superTicks() {
        return superTicks;
    }

    public static int embraceTicks() {
        return embrace;
    }

    public static boolean heartbreak() {
        return heartbreak;
    }

    public static boolean beloved() {
        return beloved;
    }

    public static boolean active() {
        return active;
    }

    public static boolean upgraded() {
        return upgraded;
    }

    public static int cooldown(int index) {
        return index >= 0 && index < COOLDOWNS.length ? COOLDOWNS[index] : 0;
    }

    public static final class StatePacket {
        public final int drunk;
        public final int max;
        public final int candles;
        public final int candleMax;
        public final int vomit;
        public final int vomitMax;
        public final int superTicks;
        public final int embrace;
        public final boolean heartbreak;
        public final boolean beloved;
        public final boolean active;
        public final boolean upgraded;
        public final int[] cooldowns;

        public StatePacket(int drunk, int max, int candles, int candleMax, int vomit, int vomitMax,
                           int superTicks, int embrace, boolean heartbreak, boolean beloved, boolean active,
                           boolean upgraded, int[] cooldowns) {
            this.drunk = drunk;
            this.max = max;
            this.candles = candles;
            this.candleMax = candleMax;
            this.vomit = vomit;
            this.vomitMax = vomitMax;
            this.superTicks = superTicks;
            this.embrace = embrace;
            this.heartbreak = heartbreak;
            this.beloved = beloved;
            this.active = active;
            this.upgraded = upgraded;
            this.cooldowns = cooldowns;
        }
    }

    public static final class CardPacket {
        public final int index;

        public CardPacket(int index) {
            this.index = index;
        }
    }
}
