package me.lukiiy.lysten.client;

import com.google.common.collect.Lists;
import me.lukiiy.lysten.Config;
import me.lukiiy.lysten.Lysten;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

@Environment(EnvType.CLIENT)
public class IngameConfScreen extends Screen {
    private static final int HEADER_HEIGHT = 32;

    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, HEADER_HEIGHT);
    private ConfigList list;
    private final Screen before;
    private StringWidget titleWid;
    private StringWidget restartWarn;

    public IngameConfScreen(Screen before) {
        super(Component.translatable("lysten.config.title"));

        this.before = before;
    }

    @Override
    protected void init() {
        titleWid = addRenderableWidget(new StringWidget(this.getTitle(), font));
        restartWarn = addRenderableWidget(new StringWidget(Component.translatable("lysten.config.mustReload").withStyle(ChatFormatting.RED), font));
        list = new ConfigList();

        layout.addToContents(list);
        layout.addToFooter(LinearLayout.horizontal().spacing(8)).addChild(Button.builder(CommonComponents.GUI_DONE, _ -> onClose()).width(100).build());
        layout.visitWidgets(this::addRenderableWidget);
        checkUnreloadable();
        repositionElements();
    }

    @Override
    protected void repositionElements() { // todo
        layout.arrangeElements();

        boolean warn = restartWarn != null && restartWarn.visible;
        int headerHeight = layout.getHeaderHeight();

        if (titleWid != null) {
            titleWid.setX((width - titleWid.getWidth()) / 2);

            if (warn) {
                int top = (headerHeight - titleWid.getHeight() + 3 + restartWarn.getHeight()) / 2;

                titleWid.setY(top);
                restartWarn.setX((width - restartWarn.getWidth()) / 2);
                restartWarn.setY(top + titleWid.getHeight() + 3);
            } else titleWid.setY((headerHeight - titleWid.getHeight()) / 2);
        }

        if (list != null) list.updateSize(width, layout);
    }

    @Override
    public boolean isPauseScreen() {
        return before != null && before.isPauseScreen();
    }

    @Override
    public void onClose() {
        if (before != null) minecraft.setScreenAndShow(before);
    }

    private static void filteredResponder(EditBox box, UnaryOperator<String> filtered, Consumer<String> responder) {
        AtomicBoolean internal = new AtomicBoolean(false);

        box.setResponder(text -> {
            if (internal.get()) return;

            String cleaned = filtered.apply(text);
            if (!cleaned.equals(text)) {
                internal.set(true);

                int cursor = box.getCursorPosition();

                box.setValue(cleaned);
                box.setCursorPosition(Math.min(cursor, cleaned.length()));
                internal.set(false);

                text = cleaned;
            }

            responder.accept(text);
        });
    }

    private <T> void setValue(Config.Key<T> key, T value) {
        key.set(value);

        checkUnreloadable();
    }

    private void checkUnreloadable() {
        if (restartWarn == null) return;

        boolean warn = Lysten.CONFIG.needsRestart();
        int height = warn ? HEADER_HEIGHT + 12 : HEADER_HEIGHT;

        restartWarn.visible = warn;
        if (layout.getHeaderHeight() != height) layout.setHeaderHeight(height);
        repositionElements();
    }

    private class ConfigList extends ContainerObjectSelectionList<ConfigList.Entry> {
        public final Font font;

        public ConfigList() {
            super(IngameConfScreen.this.minecraft, IngameConfScreen.this.width, layout.getContentHeight(), layout.getHeaderHeight(), 24);

            font = IngameConfScreen.this.font;

            loadStuff();
        }

        private void loadStuff() {
            addEntry(new CategoryEntry("visuals"));
            addBoolean(Lysten.screenBobbing);
            addEnum(Lysten.itemStyle, Lysten.ItemRenderStyle.class);
            addBoolean(Lysten.dropBobbing);
            addBoolean(Lysten.itemDropShadow);
            addBoolean(Lysten.blockOutlineFull);
            addColor(Lysten.blockOutlineColor, true);
            addTintColor(Lysten.hitColor);
            addEnum(Lysten.deathAnimStyle, Lysten.DeathAnimationStyle.class);
            addEnum(Lysten.particleRenderStyle, Lysten.ParticleRenderStyle.class);
            addBoolean(Lysten.armorHitTint);
            addBoolean(Lysten.capeHitTint);
            addBoolean(Lysten.filteredFireLayer);
            addBoolean(Lysten.nametagShadow);
            addColor(Lysten.nametagBg, true);
            addBoolean(Lysten.cleanerHitboxes);
            addBoolean(Lysten.hideCloseBobbers);
            addBoolean(Lysten.cleanerDebugMenu);

            addEntry(new CategoryEntry("misc"));
            addBoolean(Lysten.renderOwnNametag);
            addString(Lysten.containerExtra, true);
            addBoolean(Lysten.containerExtraPause);
            addBoolean(Lysten.renderStuckArtifacts);
            addBoolean(Lysten.tutorialToasts);
            addBoolean(Lysten.arrowCount);
            addBoolean(Lysten.lighterBlockParticles);
            addBoolean(Lysten.survivalTestHurt);
            addBoolean(Lysten.forceOffhand);

            addEntry(new CategoryEntry("uichanges"));
            addBoolean(Lysten.invBlur);
            addBoolean(Lysten.uiSeeThrough);
            addBoolean(Lysten.chatShadow);
            addInt(Lysten.maxChatHistory, 256, 10000);
            addColor(Lysten.subtitlesBgColor, true);
            addBoolean(Lysten.subtitleArrows);
            addFloat(Lysten.titleScale, 0.1f, 4f);
            addFloat(Lysten.subtitleScale, 0.1f, 4f);
            addBoolean(Lysten.playerlessSubtitles);
            addBoolean(Lysten.envlessSubtitles);
            addBoolean(Lysten.renderNamesInF1);
            addBoolean(Lysten.renderHandInF1);
        }

        private void addBoolean(Config.Key<Boolean> key) {
            addEntry(new Entry(key, Checkbox.builder(Component.empty(), font).selected(key.get()).onValueChange((_, v) -> setValue(key, v)).build()));
        }

        private void addInt(Config.Key<Integer> key, int min, int max) {
            EditBox box = createEditBox(key, 60);

            filteredResponder(box, text -> text.replaceAll("\\D+", ""), s -> setValue(key, Math.clamp(s.isEmpty() ? 0 : Integer.parseInt(s), min, max)));
            addEntry(new Entry(key, box));
        }

        private void addFloat(Config.Key<Float> key, float min, float max) {
            EditBox box = createEditBox(key, 80);

            filteredResponder(box, it -> {
                it = it.replaceAll("[^\\d.]", "");

                int dot = it.indexOf('.');

                return dot != -1 ? it.substring(0, dot + 1) + it.substring(dot + 1).replace(".", "") : it;
            }, it -> {
                if (!it.isEmpty() && !it.equals(".")) setValue(key, Math.clamp(Float.parseFloat(it), min, max));
            });

            addEntry(new Entry(key, box));
        }

        private void addString(Config.Key<String> key, boolean fancy) {
            EditBox box = createEditBox(key, 120);

            box.setResponder(it -> {
                setValue(key, it);

                if (fancy) box.setTooltip(Tooltip.create(Lysten.parseText(it)));
            });

            addEntry(new Entry(key, box));
        }

        private void addTintColor(Config.Key<Integer> key) {
            addEntry(new ColorEntry(key, true, true));
        }

        private void addColor(Config.Key<Integer> key, boolean transparency) {
            addEntry(new ColorEntry(key, transparency, false));
        }

        private <T extends Enum<T>> void addEnum(Config.Key<T> key, Class<T> enumClass) {
            T[] values = enumClass.getEnumConstants();
            T current = Optional.ofNullable(key.get()).orElse(values[0]);
            int width = Arrays.stream(values).mapToInt(v -> font.width(v.name())).max().orElse(0) + 10;

            addEntry(new Entry(key, CycleButton.<T>builder(v -> Component.literal(v.name()), () -> current).withValues(values).displayOnlyValue().create(0, 0, width, 20, Component.empty(), (_, val) -> setValue(key, val))));
        }

        @Override
        public int getRowWidth() {
            return 310;
        }

        private EditBox createEditBox(Config.Key<?> key, int width) {
            EditBox box = new EditBox(font, 0, 0, width, 20, Component.literal(key.key));
            Object value = key.get();

            box.setMaxLength(512);
            box.setValue(value == null ? "" : value.toString());

            return box;
        }

        private record StaticNarration(Component text) implements NarratableEntry {
            @Override
            public NarrationPriority narrationPriority() {
                return NarrationPriority.HOVERED;
            }

            @Override
            public void updateNarration(NarrationElementOutput output) {
                output.add(NarratedElementType.TITLE, text);
            }
        }

        class Entry extends ContainerObjectSelectionList.Entry<Entry> {
            protected final Config.Key<?> key;
            protected final List<AbstractWidget> children = Lists.newArrayList();
            protected Component label;
            protected final StaticNarration labelNarration;
            protected AbstractWidget widget;

            protected Entry(Config.Key<?> key, AbstractWidget widget) {
                this.key = key;
                this.label = key == null ? null : Component.translatable("lysten.setting." + key.key);
                this.labelNarration = label == null ? null : new StaticNarration(label);

                setWidget(widget);
            }

            protected void setWidget(AbstractWidget widget) {
                this.widget = widget;

                if (widget != null) {
                    if (key != null && !key.reloadable) widget.setTooltip(Tooltip.create(Component.translatable("lysten.config.nonReloadable")));
                    if (!(widget instanceof CycleButton<?>)) widget.setMessage(label);

                    children.add(widget);
                }
            }

            @Override
            public List<? extends GuiEventListener> children() {
                return children;
            }

            @Override
            public List<? extends NarratableEntry> narratables() {
                return widget != null ? children : (labelNarration != null ? List.of(labelNarration) : List.of());
            }

            @Override
            public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
                if (label != null) graphics.text(ConfigList.this.font, label, getContentX(), getContentY() + 6, -1);
                if (widget == null) return;

                widget.setX(getContentRight() - widget.getWidth());
                widget.setY(getContentY());
                widget.extractRenderState(graphics, mouseX, mouseY, a);
            }
        }

        class CategoryEntry extends Entry {
            public CategoryEntry(String categoryKey) {
                super(null, null);

                this.label = Component.translatable("lysten.config.category." + categoryKey).withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD);
            }

            @Override
            public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
                graphics.centeredText(ConfigList.this.font, label, getContentXMiddle(), getContentY() + 6, -1);
            }
        }

        class ColorEntry extends Entry {
            private final boolean optAlpha;
            private int current;

            public ColorEntry(Config.Key<Integer> key, boolean transparency, boolean optAlpha) {
                super(key, createEditBox(key, transparency ? 80 : 64));
                this.optAlpha = optAlpha;
                this.current = transparency ? key.get() : ARGB.opaque(key.get());
                int max = transparency ? 8 : 6;
                EditBox box = (EditBox) widget;

                box.setMaxLength(max + 1);
                box.setValue(current == 0 ? "" : display(current, transparency));
                box.setHint(Component.literal(transparency ? "AARRGGBB" : "RRGGBB"));

                filteredResponder(box, filter -> {
                    String digits = filter.replaceAll("[^0-9A-Fa-f]", "").toUpperCase();
                    if (digits.length() > max) digits = digits.substring(0, max);

                    return filter.startsWith("#") ? "#" + digits : digits;
                }, s -> {
                    String hex = s.replace("#", "").trim();

                    if (hex.isEmpty()) {
                        current = 0;

                        setValue(key, 0);
                        return;
                    }

                    if (hex.length() < 6 || (transparency && hex.length() == 7)) return;

                    try {
                        int value = alphaCheck(optAlpha, hex);
                        current = value;

                        setValue(key, value);
                    } catch (NumberFormatException ignored) {}
                });

                box.setTooltip(Tooltip.create(Component.translatable("lysten.config.colorbox")));
            }

            private static int alphaCheck(boolean optAlpha, String hex) {
                int value;

                if (optAlpha) {
                    value = (int) Long.parseLong(hex, 16);

                    if (hex.length() == 6) {
                        value &= 0xFFFFFF;

                        if (value == 0) value = 0x010101;
                    } else if (ARGB.alpha(value) == 0) value = (value & 0xFFFFFF) | (1 << 24); // 00 = off
                } else value = (int) Long.parseLong(hex.length() == 6 ? "FF" + hex : hex, 16);

                return value;
            }

            private String display(int color, boolean transparency) {
                if (!transparency) return String.format("%06X", ARGB.transparent(color));
                if (!optAlpha) return String.format("%08X", color);
                if (ARGB.alpha(color) == 0) return String.format("%06X", color & 0xFFFFFF); // full
                if (ARGB.alpha(color) == 1) return String.format("%08X", color & 0xFFFFFF); // shows 0RGB

                return String.format("%08X", color);
            }

            @Override
            public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
                super.extractContent(graphics, mouseX, mouseY, hovered, a);

                String val = ((EditBox) widget).getValue().replace("#", "").trim();
                if (val.isEmpty()) return;

                int preview = optAlpha ? ARGB.opaque(current) : current;
                if (ARGB.alpha(preview) == 0) return;

                int size = 10;
                int px = widget.getX() + widget.getWidth() - size / 2;
                int py = widget.getY() - size / 2;

                graphics.fill(px, py, px + size, py + size, preview);
                graphics.outline(px, py, size, size, ARGB.opaque(0));
            }
        }
    }
}