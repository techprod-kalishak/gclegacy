package io.kalishak.galacticraftlegacy.client.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class PreLaunchCheckbox extends AbstractButton {
    protected static final Identifier CHECKBOX_SELECTED_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("widget/checklist_box_selected_highlighted");
    protected static final Identifier CHECKBOX_SELECTED_SPRITE = Identifier.withDefaultNamespace("widget/checklist_box_selected");
    protected static final Identifier CHECKBOX_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("widget/checklist_box_highlighted");
    protected static final Identifier CHECKBOX_SPRITE = Identifier.withDefaultNamespace("widget/checklist_box");
    private static final int SPACING = 4;
    private static final int ROWS = 2;
    private static final int BOX_PADDING = 8;
    private boolean isSelected;
    private final OnValueChange onValueChange;

    private PreLaunchCheckbox(int x, int y, int maxWidth, Component message, Font font, boolean isSelected, OnValueChange onValueChange) {
        super(x, y, 0, 0, message);
        this.width = adjustWidth(maxWidth, font);
        this.height = getAdjustedHeight(font);
        this.isSelected = isSelected;
        this.onValueChange = onValueChange;
    }

    public int adjustWidth(int maxWidth, Font font) {
        this.width = getAdjustedWidth(maxWidth, getMessage(), font);
        return this.width;
    }

    private int getAdjustedWidth(int maxWidth, Component message, Font font) {
        return Math.min(getDefaultWidth(message, font), maxWidth);
    }

    private int getAdjustedHeight(Font font) {
        return getBoxSize(font);
    }

    private static int getDefaultWidth(Component message, Font font) {
        return getBoxSize(font) + SPACING + font.width(message);
    }

    private boolean overflowsRowLimit(Font font) {
        return font.getSplitter().splitLines(getMessage(), this.width, Style.EMPTY).size() > ROWS;
    }

    public static Builder builder(Component message, Font font) {
        return new Builder(message, font);
    }

    public static int getBoxSize(Font font) {
        return 9 + BOX_PADDING;
    }

    @Override
    public void onPress(@NonNull InputWithModifiers input) {
        this.isSelected = !this.isSelected;
        this.onValueChange.onValueChange(this, this.isSelected);
    }

    public boolean isSelected() {
        return this.isSelected;
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, this.createNarrationMessage());
        if (this.active) {
            if (this.isFocused()) {
                output.add(
                        NarratedElementType.USAGE,
                        Component.translatable(this.isSelected ? "narration.checkbox.usage.focused.uncheck" : "narration.checkbox.usage.focused.check")
                );
            } else {
                output.add(
                        NarratedElementType.USAGE,
                        Component.translatable(this.isSelected ? "narration.checkbox.usage.hovered.uncheck" : "narration.checkbox.usage.hovered.check")
                );
            }
        }
    }

    @Override
    public void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        Identifier sprite;

        if (this.isSelected) {
            sprite = this.isFocused() ? CHECKBOX_SELECTED_HIGHLIGHTED_SPRITE : CHECKBOX_SELECTED_SPRITE;
        } else {
            sprite = this.isFocused() ? CHECKBOX_HIGHLIGHTED_SPRITE : CHECKBOX_SPRITE;
        }

        int boxSize = getBoxSize(font);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, getX(), getY(), boxSize, boxSize, ARGB.white(this.alpha));
    }

    public static class Builder {
        private final Component message;
        private final Font font;
        private int maxWidth;
        private int x = 0;
        private int y = 0;
        private OnValueChange onValueChange = OnValueChange.NO_OP;
        private boolean selected = false;
        private @Nullable OptionInstance<Boolean> option = null;
        private @Nullable Tooltip tooltip = null;

        private Builder(Component message, Font font) {
            this.message = message;
            this.font = font;
            this.maxWidth = getDefaultWidth(message, font);
        }

        public Builder pos(int x, int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public Builder onValueChange(OnValueChange onValueChange) {
            this.onValueChange = onValueChange;
            return this;
        }

        public Builder selected(boolean selected) {
            this.selected = selected;
            this.option = null;
            return this;
        }

        public Builder selected(OptionInstance<Boolean> option) {
            this.option = option;
            this.selected = option.get();
            return this;
        }

        public Builder tooltip(Tooltip tooltip) {
            this.tooltip = tooltip;
            return this;
        }

        public Builder maxWidth(int maxWidth) {
            this.maxWidth = maxWidth;
            return this;
        }

        @SuppressWarnings("ConstantConditions")
        public PreLaunchCheckbox build() {
            OnValueChange onChange = this.option == null ? this.onValueChange : (checkbox, value) -> {
                this.option.set(value);
                this.onValueChange.onValueChange(checkbox, value);
            };
            PreLaunchCheckbox box = new PreLaunchCheckbox(this.x, this.y, this.maxWidth, this.message, this.font, this.selected, onChange);
            if (box.overflowsRowLimit(this.font)) {
                box.setTooltip(this.tooltip);
            }

            return box;
        }
    }

    public interface OnValueChange {
        OnValueChange NO_OP = (_, _) -> {};

        void onValueChange(PreLaunchCheckbox checkbox, boolean isNew);
    }
}
