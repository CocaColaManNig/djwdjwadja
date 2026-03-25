package com.quantumclient.util;

import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.util.math.MathHelper;

public class TickRateManager {
    private static long lastPacketTime = -1;
    private static float[] tpsBuffer = new float[20];
    private static int bufferIndex = 0;

    public static void onPacket(WorldTimeUpdateS2CPacket packet) {
        long currentTime = System.currentTimeMillis();
        if (lastPacketTime != -1) {
            long timeDiff = currentTime - lastPacketTime;
            float tps = 20000.0f / (float) timeDiff;
            tpsBuffer[bufferIndex % tpsBuffer.length] = MathHelper.clamp(tps, 0.0f, 20.0f);
            bufferIndex++;
        }
        lastPacketTime = currentTime;
    }

    public static float getTPS() {
        if (bufferIndex == 0) return 20.0f;
        float sum = 0;
        int count = Math.min(bufferIndex, tpsBuffer.length);
        for (int i = 0; i < count; i++) {
            sum += tpsBuffer[i];
        }
        return sum / count;
    }
    public static void reset() {
        lastPacketTime = -1;
        bufferIndex = 0;
        for (int i = 0; i < tpsBuffer.length; i++) tpsBuffer[i] = 20.0f;
    }

}