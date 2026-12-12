package com.immortaladdon.jiumo;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;

/** 序衡（OrderGuard）只读桥：读取世界内容开关，事件关闭时不执行酒诡逻辑。 */
public final class JmOrderGuard {

    public static final String PROFESSION = "THE_FEMME";
    private static final int TALENT = 1;
    private static final int EVENT = 2;

    private JmOrderGuard() {
    }

    private static final class Bridge {
        private static final MethodHandle READ = bind();

        private static MethodHandle bind() {
            try {
                Class<?> access = Class.forName("com.immortaladdon.orderguard.content.DcrAccess",
                        false, JmOrderGuard.class.getClassLoader());
                Method state = access.getMethod("state");
                Method mask = state.getReturnType().getMethod("mask", String.class);
                var lookup = MethodHandles.publicLookup();
                var femmeMask = MethodHandles.insertArguments(lookup.unreflect(mask), 1, PROFESSION);
                var read = MethodHandles.filterReturnValue(lookup.unreflect(state), femmeMask);
                return read.type().parameterCount() == 0 && read.type().returnType() == int.class ? read : null;
            } catch (ClassNotFoundException absent) {
                return null;
            } catch (ReflectiveOperationException | IllegalArgumentException incompatible) {
                JiumoDLC.LOGGER.warn("[Jiumo] 无法接入当前序衡的内容开关接口", incompatible);
                return null;
            }
        }
    }

    public static boolean installed() {
        return Bridge.READ != null;
    }

    /** 序衡能力目录：酒诡没有独立武器，事件与天赋由 DCR 管理。 */
    public static boolean supportsEvents(String profession) {
        return PROFESSION.equals(profession) && Bridge.READ != null;
    }

    static int mask() {
        MethodHandle read = Bridge.READ;
        if (read == null) {
            return 0;
        }
        try {
            return (int) read.invokeExact();
        } catch (RuntimeException | Error failure) {
            throw failure;
        } catch (Throwable failure) {
            throw new IllegalStateException("序衡内容开关读取失败", failure);
        }
    }

    static boolean eventsEnabled() {
        return eventsEnabled(mask());
    }

    static boolean eventsEnabled(int mask) {
        return (mask & EVENT) == 0;
    }

    static boolean talentsEnabled() {
        return talentsEnabled(mask());
    }

    static boolean talentsEnabled(int mask) {
        return (mask & (EVENT | TALENT)) == 0;
    }
}
