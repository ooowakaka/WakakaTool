package com.ooowakaka.wakakatool.feature;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import com.ooowakaka.wakakatool.Wakakatool;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class ChainSlideBoostFeature extends Feature {

    private static ChainSlideBoostFeature INSTANCE;

    private ModConfigSpec.IntValue multiplier;
    private ModConfigSpec.BooleanValue lockToChain;
    private ModConfigSpec.BooleanValue emptyHandRide;

    private boolean wasEnabled;

    private boolean reflectionReady;
    private Field ridingChainConveyorField;
    private Field chainPositionField;
    private Field ridingConnectionField;
    private Field catchingUpField;
    private Class<?> chainConveyorBEClass;

    private static Class<?> serverSpeedProviderClass;
    private static Method serverSpeedGetMethod;

    private volatile BlockPos savedRidingPos;
    private volatile float savedChainPos;
    private volatile BlockPos savedRidingConn;

    public ChainSlideBoostFeature() {
        super("chainslideboost");
        INSTANCE = this;
    }

    @Override
    public void defineConfig(ModConfigSpec.Builder builder) {
        super.defineConfig(builder);

        multiplier = builder
            .comment("链滑行速度倍率。0=关闭，1=原速，拉到N=N倍速。\n服务端不校验滑行速度，但原版移动过快可能被拉回。")
            .defineInRange("chainslideboostMultiplier", 1, 0, 100);

        lockToChain = builder
            .comment("高速滑行时防止从锁链上甩飞出去。\n按下 Shift 可退出。")
            .define("chainslideboostLockToChain", true);

        emptyHandRide = builder
            .comment("无需手持扳手，空手右键锁链传送带即可上车滑行。")
            .define("chainslideboostEmptyHandRide", false);
    }

    public int getMultiplier() {
        return multiplier != null ? multiplier.get() : 0;
    }

    public boolean isLockToChainEnabled() {
        return lockToChain != null && lockToChain.get();
    }

    public boolean isEmptyHandRideEnabled() {
        return emptyHandRide != null && emptyHandRide.get();
    }

    public static boolean isEmptyHandRideActive() {
        return INSTANCE != null && INSTANCE.isEnabled()
            && INSTANCE.isEmptyHandRideEnabled();
    }

    public static boolean isPlayerRidingChain() {
        if (INSTANCE == null) return false;
        if (!INSTANCE.reflectionReady && !INSTANCE.ensureReflection()) return false;
        try {
            return INSTANCE.ridingChainConveyorField.get(null) != null;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void onEnable() {
        savedRidingPos = null;
    }

    @Override
    public void onDisable() {
        savedRidingPos = null;
        savedChainPos = 0;
        savedRidingConn = null;
    }

    @Override
    public void onPreMotion() {
        boolean now = isEnabled();
        if (now && !wasEnabled) onEnable();
        if (!now && wasEnabled) onDisable();
        wasEnabled = now;
        if (!now) return;

        int mul = getMultiplier();
        boolean lock = isLockToChainEnabled();

        if (mul <= 0 && !lock)
            return;

        try {
            if (!ensureReflection())
                return;

            BlockPos ridingPos =
                (BlockPos)ridingChainConveyorField.get(null);

            if (ridingPos == null) {
                savedRidingPos = null;
                return;
            }

            if (mc.level == null)
                return;
            BlockEntity be = mc.level.getBlockEntity(ridingPos);
            if (be == null || !chainConveyorBEClass.isInstance(be))
                return;

            float chainPos = chainPositionField.getFloat(null);
            BlockPos ridingConn =
                (BlockPos)ridingConnectionField.get(null);

            if (mul > 0) {
                float speed = (float)be.getClass().getMethod("getSpeed")
                    .invoke(be);
                if (speed != 0.0F) {
                    float serverSpeed = getServerSpeed();
                    float vanillaDelta;
                    if (ridingConn != null)
                        vanillaDelta = serverSpeed
                            * (Math.abs(speed) / 360.0F);
                    else
                        vanillaDelta = serverSpeed
                            * (speed / ((float)Math.PI * 1.5F));

                    chainPositionField.setFloat(null,
                        chainPos + vanillaDelta * (mul - 1));
                }
            }

            savedRidingPos = ridingPos;
            savedChainPos = chainPositionField.getFloat(null);
            savedRidingConn =
                (BlockPos)ridingConnectionField.get(null);

            if (lock && ridingChainConveyorField.get(null) != null)
                catchingUpField.setInt(null, 20);

        } catch (Exception e) {
            Wakakatool.LOGGER.warn("链滑行加速运动处理异常", e);
        }
    }

    @Override
    public void onRender(float partialTick) {
        if (!isEnabled())
            return;

        if (!isLockToChainEnabled())
            return;

        try {
            if (!reflectionReady)
                return;

            BlockPos ridingPos =
                (BlockPos)ridingChainConveyorField.get(null);

            if (ridingPos == null && savedRidingPos != null
                && mc.player != null && !mc.player.isShiftKeyDown()) {
                ridingChainConveyorField.set(null, savedRidingPos);
                chainPositionField.setFloat(null, savedChainPos);
                ridingConnectionField.set(null, savedRidingConn);
            }

            if (ridingChainConveyorField.get(null) != null)
                catchingUpField.setInt(null, 20);

        } catch (Exception e) {
            Wakakatool.LOGGER.warn("链滑行加速渲染处理异常", e);
        }
    }

    private boolean ensureReflection() {
        if (reflectionReady)
            return true;

        try {
            Class<?> ridingHandlerClass = Class.forName(
                "com.simibubi.create.content.kinetics.chainConveyor"
                    + ".ChainConveyorRidingHandler");

            ridingChainConveyorField = ridingHandlerClass
                .getField("ridingChainConveyor");
            ridingChainConveyorField.setAccessible(true);

            chainPositionField = ridingHandlerClass
                .getField("chainPosition");
            chainPositionField.setAccessible(true);

            ridingConnectionField = ridingHandlerClass
                .getField("ridingConnection");
            ridingConnectionField.setAccessible(true);

            catchingUpField = ridingHandlerClass
                .getField("catchingUp");
            catchingUpField.setAccessible(true);

            chainConveyorBEClass = Class.forName(
                "com.simibubi.create.content.kinetics.chainConveyor"
                    + ".ChainConveyorBlockEntity");

            reflectionReady = true;
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private float getServerSpeed() {
        try {
            if (serverSpeedProviderClass == null) {
                serverSpeedProviderClass = Class.forName(
                    "com.simibubi.create.foundation.utility"
                        + ".ServerSpeedProvider");
                serverSpeedGetMethod = serverSpeedProviderClass
                    .getMethod("get");
            }
            return (float)serverSpeedGetMethod.invoke(null);
        } catch (Exception e) {
            Wakakatool.LOGGER.warn("获取服务端速度失败", e);
            return 1.0F;
        }
    }
}
