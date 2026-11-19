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
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

@Environment(EnvType.CLIENT)
public class IngameConfScreen extends Screen {
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 33, 33);
    private ConfigList list;
    private final Screen before;

    public IngameConfScreen(Screen before) {
        super(Component.translatable("lysten.config.title"));

        this.before = before;
    }

    @Override
    protected void init() {
        layout.addToHeader(LinearLayout.vertical().spacing(8)).addChild(new StringWidget(this.getTitle(), font), LayoutSettings::alignHorizontallyCenter);
        list = new ConfigList();

        layout.addToContents(list);
        layout.addToFooter(LinearLayout.horizontal().spacing(8)).addChild(Button.builder(CommonComponents.GUI_DONE, _ -> onClose()).width(100).build());
        layout.visitWidgets(this::addRenderableWidget);

        repositionElements();
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();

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
        int height = HEADER_HEIGHT + (warn ? 0 : 10);

        restartWarn.visible = warn;

        if (layout.getHeaderHeight() != height) {
            layout.setHeaderHeight(height);

            repositionElements();
        }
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
            addEntry(new BooleanEntry(LystenClient.screenBobbing));
            addEntry(new EnumEntry<>(LystenClient.itemStyle, LystenClient.ItemRenderStyle.class));
            addEntry(new BooleanEntry(LystenClient.dropBobbing));
            addEntry(new BooleanEntry(LystenClient.itemDropShadow));
            addEntry(new BooleanEntry(LystenClient.blockOutlineFull));
            addEntry(new ColorEntry(LystenClient.blockOutlineColor));
            addEntry(new ColorEntry(LystenClient.hitColor));
            addEntry(new EnumEntry<>(LystenClient.deathAnimStyle, LystenClient.DeathAnimationStyle.class));
            addEntry(new EnumEntry<>(LystenClient.particleRenderStyle, LystenClient.ParticleRenderStyle.class));
            addEntry(new BooleanEntry(LystenClient.armorHitTint));
            addEntry(new BooleanEntry(LystenClient.capeHitTint));
            addEntry(new BooleanEntry(LystenClient.filteredFireLayer));
            addEntry(new BooleanEntry(LystenClient.nametagShadow));
            addEntry(new ColorEntry(LystenClient.nametagBg));
            addEntry(new BooleanEntry(LystenClient.cleanerHitboxes));
            addEntry(new BooleanEntry(LystenClient.hideCloseBobbers));
            addEntry(new BooleanEntry(LystenClient.cleanerDebugMenu));

            addEntry(new CategoryEntry("misc"));
            addEntry(new BooleanEntry(LystenClient.renderOwnNametag));
            addEntry(new StringEntry(LystenClient.containerExtra, true));
            addEntry(new BooleanEntry(LystenClient.containerExtraPause));
            addEntry(new BooleanEntry(LystenClient.renderStuckArtifacts));
            addEntry(new BooleanEntry(LystenClient.tutorialToasts));
            addEntry(new BooleanEntry(LystenClient.arrowCount));
            addEntry(new BooleanEntry(LystenClient.lighterBlockParticles));
            addEntry(new BooleanEntry(LystenClient.survivalTestHurt));
            addEntry(new BooleanEntry(LystenClient.forceOffhand));

            addEntry(new CategoryEntry("uichanges"));
            addEntry(new BooleanEntry(LystenClient.invBlur));
            addEntry(new BooleanEntry(LystenClient.uiSeeThrough));
            addEntry(new BooleanEntry(LystenClient.chatShadow));
            addEntry(new IntEntry(LystenClient.maxChatHistory, 1, 10000));
            addEntry(new ColorEntry(LystenClient.subtitlesBgColor));
            addEntry(new BooleanEntry(LystenClient.subtitleArrows));
            addEntry(new FloatEntry(LystenClient.titleScale, .1f, 4f));
            addEntry(new FloatEntry(LystenClient.subtitleScale, .1f, 4f));
            addEntry(new BooleanEntry(LystenClient.playerlessSubtitles));
            addEntry(new BooleanEntry(LystenClient.envlessSubtitles));
            addEntry(new BooleanEntry(LystenClient.renderNamesInF1));
            addEntry(new BooleanEntry(LystenClient.renderHandInF1));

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

        private void addColor(Config.Key<Integer> key, boolean transparency) {
            addEntry(new ColorEntry(key, transparency));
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
            private int current;

            public ColorEntry(Config.Key<Integer> key, boolean transparency) {
                super(key, createEditBox(key, transparency ? 80 : 64));
                this.current = transparency ? key.get() : ARGB.opaque(key.get());
                int max = transparency ? 8 : 6;
                EditBox box = (EditBox) widget;

                box.setMaxLength(max + 1);
                box.setValue(String.format(transparency ? "%08X" : "%06X", transparency ? current : ARGB.transparent(current)));

                filteredResponder(box, filter -> {
                    String digits = filter.replaceAll("[^0-9A-Fa-f]", "").toUpperCase();
                    if (digits.length() > max) digits = digits.substring(0, max);
                    return filter.startsWith("#") ? "#" + digits : digits;
                }, s -> {
                    String hex = s.replace("#", "").trim();
                    if (hex.length() < 6 || (transparency && hex.length() == 7)) return;
                    if (hex.length() == 6) hex = "FF" + hex;

                    try {
                        current = (int) Long.parseLong(hex, 16);

                        setValue(key, current);
                    } catch (NumberFormatException ignored) {}
                });

                box.setTooltip(Tooltip.create(Component.translatable("lysten.config.colorbox")));
            }

            @Override
            public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
                super.extractContent(graphics, mouseX, mouseY, hovered, a);

                String val = ((EditBox) widget).getValue().replace("#", "").trim();
                if (val.isEmpty() || ARGB.alpha(current) == 0) return;

                int size = 10;
                int px = widget.getX() + widget.getWidth() - size / 2;
                int py = widget.getY() - size / 2;

                graphics.fill(px, py, px + size, py + size, current);
                graphics.outline(px, py, size, size, ARGB.opaque(0));
            }
        }
    }
}