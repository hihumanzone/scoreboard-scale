package com.sidebar.config;

import net.caffeinemc.mods.sodium.api.config.StorageEventHandler;
import net.caffeinemc.mods.sodium.api.config.option.ControlValueFormatter;
import net.caffeinemc.mods.sodium.api.config.structure.BooleanOptionBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.IntegerOptionBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.ModOptionsBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.OptionGroupBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.OptionPageBuilder;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SodiumConfigEntryPointTest {
    @BeforeEach
    void resetDefaults() {
        SidebarConfig.resetToDefaults();
    }

    @Test
    void registersExpectedOptionsAndBindings() {
        Map<String, Object> captured = new HashMap<>();

        ModOptionsBuilder modOptions = proxyBuilder(ModOptionsBuilder.class, (method, args) -> {
            if ("setName".equals(method)) {
                captured.put("modName", args[0]);
            } else if ("setIcon".equals(method)) {
                captured.put("icon", args[0]);
            }
        });
        OptionPageBuilder page = proxyBuilder(OptionPageBuilder.class, (method, args) -> {
            if ("setName".equals(method)) {
                captured.put("pageName", args[0]);
            }
        });
        OptionGroupBuilder group = proxyBuilder(OptionGroupBuilder.class, (method, args) -> {
            if ("addOption".equals(method)) {
                captured.merge("optionCount", 1, (a, b) -> (int) a + (int) b);
            }
        });
        IntegerOptionBuilder intOption = proxyBuilder(IntegerOptionBuilder.class, (method, args) -> {
            switch (method) {
                case "setRange" -> {
                    captured.put("min", args[0]);
                    captured.put("max", args[1]);
                    captured.put("step", args[2]);
                }
                case "setValueFormatter" -> captured.put("formatter", args[0]);
                case "setDefaultValue" -> captured.put("intDefault", args[0]);
                case "setBinding" -> {
                    captured.put("intSetter", args[0]);
                    captured.put("intGetter", args[1]);
                }
                case "setStorageHandler" -> captured.put("intStorage", args[0]);
                default -> {
                }
            }
        });
        BooleanOptionBuilder boolOption = proxyBuilder(BooleanOptionBuilder.class, (method, args) -> {
            switch (method) {
                case "setDefaultValue" -> captured.put("boolDefault", args[0]);
                case "setBinding" -> {
                    captured.put("boolSetter", args[0]);
                    captured.put("boolGetter", args[1]);
                }
                case "setStorageHandler" -> captured.put("boolStorage", args[0]);
                default -> {
                }
            }
        });

        ConfigBuilder builder = (ConfigBuilder) Proxy.newProxyInstance(
                ConfigBuilder.class.getClassLoader(),
                new Class<?>[]{ConfigBuilder.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "registerOwnModOptions" -> modOptions;
                    case "createOptionPage" -> page;
                    case "createOptionGroup" -> group;
                    case "createIntegerOption" -> {
                        captured.put("intId", args[0]);
                        yield intOption;
                    }
                    case "createBooleanOption" -> {
                        captured.put("boolId", args[0]);
                        yield boolOption;
                    }
                    default -> null;
                }
        );

        new SodiumConfigEntryPoint().registerConfigLate(builder);

        assertEquals("Scoreboard Scale", captured.get("modName"));
        assertEquals(Identifier.fromNamespaceAndPath("scoreboard-scale", "icon.png"), captured.get("icon"));
        assertEquals(2, captured.get("optionCount"));
        assertEquals(Identifier.fromNamespaceAndPath("scoreboard-scale", "scale"), captured.get("intId"));
        assertEquals(50, captured.get("min"));
        assertEquals(150, captured.get("max"));
        assertEquals(1, captured.get("step"));
        assertEquals(100, captured.get("intDefault"));

        ControlValueFormatter formatter = (ControlValueFormatter) captured.get("formatter");
        assertNotNull(formatter);
        assertEquals("125%", formatter.format(125).getString());

        assertEquals(Identifier.fromNamespaceAndPath("scoreboard-scale", "hide_score_numbers"), captured.get("boolId"));
        assertEquals(false, captured.get("boolDefault"));
        assertTrue(captured.get("intStorage") instanceof StorageEventHandler);
        assertTrue(captured.get("boolStorage") instanceof StorageEventHandler);

        @SuppressWarnings("unchecked")
        Consumer<Integer> intSetter = (Consumer<Integer>) captured.get("intSetter");
        @SuppressWarnings("unchecked")
        Supplier<Integer> intGetter = (Supplier<Integer>) captured.get("intGetter");
        intSetter.accept(135);
        assertEquals(135, intGetter.get());
        assertEquals(1.35f, SidebarConfig.scaleFactor(), 1e-6f);

        @SuppressWarnings("unchecked")
        Consumer<Boolean> boolSetter = (Consumer<Boolean>) captured.get("boolSetter");
        @SuppressWarnings("unchecked")
        Supplier<Boolean> boolGetter = (Supplier<Boolean>) captured.get("boolGetter");
        assertFalse(boolGetter.get());
        boolSetter.accept(true);
        assertTrue(boolGetter.get());
        assertTrue(SidebarConfig.hideScoreNumbers());
    }

    @FunctionalInterface
    private interface CallRecorder {
        void onCall(String methodName, Object[] args);
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxyBuilder(Class<T> iface, CallRecorder recorder) {
        return (T) Proxy.newProxyInstance(
                iface.getClassLoader(),
                new Class<?>[]{iface},
                (proxy, method, args) -> {
                    recorder.onCall(method.getName(), args);
                    if (method.getReturnType().isInstance(proxy)) {
                        return proxy;
                    }
                    return null;
                }
        );
    }
}
