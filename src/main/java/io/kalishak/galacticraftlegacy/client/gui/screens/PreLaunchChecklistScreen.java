package io.kalishak.galacticraftlegacy.client.gui.screens;

import com.google.common.collect.Maps;
import io.kalishak.galacticraftlegacy.client.gui.components.PreLaunchCheckbox;
import io.kalishak.galacticraftlegacy.component.ChecklistEntry;
import io.kalishak.galacticraftlegacy.component.GalacticraftDataComponents;
import io.kalishak.galacticraftlegacy.galaxies.celestial.Celestial;
import io.kalishak.galacticraftlegacy.network.payload.EditChecklistPayload;
import io.kalishak.galacticraftlegacy.references.Constants;
import io.kalishak.galacticraftlegacy.world.item.component.PreLaunchChecklistContent;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Map;

public class PreLaunchChecklistScreen extends Screen {
    private static final Identifier TEXTURES = Constants.id("textures/gui/checklist_book.png");
    private final Player owner;
    private final ItemStack checklistItem;
    private final InteractionHand hand;
    private final Map<Holder<Celestial>, List<PreLaunchChecklistContent.Entry>> checklistEntries = Maps.newHashMap();
    private int currentPage;
    private int totalPages;
    private PageButton forwardButton;
    private PageButton backButton;
    private final PreLaunchChecklistContent localContent;

    public PreLaunchChecklistScreen(Player owner, ItemStack checklistItem, InteractionHand hand, PreLaunchChecklistContent checklistContent) {
        super(checklistItem.getDisplayName());
        this.owner = owner;
        this.checklistItem = checklistItem;
        this.hand = hand;
        this.localContent = new PreLaunchChecklistContent(checklistContent.pages());
    }

    @Override
    protected void init() {
        super.init();
        int left = backgroundLeft();
        int top = backgroundTop();
        this.backButton = addRenderableWidget(new PageButton(left + 120, top + 154, false, _ -> pageBack(), true));
        this.forwardButton = addRenderableWidget(new PageButton(left + 38, top + 154, true, _ -> pageForward(), false));

        int yPos = 25;
        int page = 0;

        for (Holder<Celestial> celestial : this.checklistEntries.keySet()) {

            Component title = celestial.value().description();
            List<PreLaunchChecklistContent.Entry> subCheckboxes = this.checklistEntries.get(celestial);

            PreLaunchCheckbox checkbox = PreLaunchCheckbox.builder(title, this.font)
                    .pos(this.width / 2 - 73 + 11, yPos)
                    .build();

            int size = checkbox.adjustWidth(152 - yPos, this.font);

            if (size < 0) {
                page++;
                yPos = 25;
                size = checkbox.adjustWidth(152 - yPos, this.font);
                checkbox = PreLaunchCheckbox.builder(title, this.font)
                        .pos(this.width / 2 - 73 + 11, yPos)
                        .build();

            }

            if (page == this.currentPage) {
                addRenderableWidget(checkbox);
            }

            yPos += size + this.font.lineHeight / 2;

            for (PreLaunchChecklistContent.Entry entry : subCheckboxes) {
                checkbox = createEntry(entry.checklistEntry(), entry.isChecked())
                        .pos(this.width / 2 - 73 + 16, yPos)
                        .build();

                size = checkbox.adjustWidth(152 - yPos, this.font);

                if (size < 0) {
                    page++;
                    yPos = 25;
                    size = checkbox.adjustWidth(152 - yPos, this.font);
                    checkbox = createEntry(entry.checklistEntry(), entry.isChecked())
                            .pos(this.width / 2 - 73 + 16, yPos)
                            .build();

                }

                if (page == this.currentPage) {
                    addRenderableWidget(checkbox);
                }

                yPos += size + this.font.lineHeight / 2;
            }
        }

        this.totalPages = page + 1;
        updateButtonVisibility();
    }

    private PreLaunchCheckbox.Builder createEntry(Holder<ChecklistEntry> check, boolean initialValue) {
        Identifier id = check.key().identifier();

        return PreLaunchCheckbox.builder(Component.translatable(id.toLanguageKey("checkbox", "key")), this.font)
                .selected(OptionInstance.createBoolean("isChecked", initialValue))
                .onValueChange((checkbox, value) -> updateEntry(check, checkbox, value));
    }

    private void updateEntry(Holder<ChecklistEntry> entry, PreLaunchCheckbox checkbox, boolean newValue) {
        saveChanges();
    }

    private int backgroundLeft() {
        return (this.width - 192) / 2;
    }

    private int backgroundTop() {
        return 2;
    }

    private int getNumPages() {
        return this.checklistEntries.size();
    }

    private void pageBack() {
        if (this.currentPage > 0) {
            this.currentPage--;
        }

        updateButtonVisibility();
    }

    private void pageForward() {
        if (currentPage < getNumPages() - 1) {
            this.currentPage++;
        } else {
            if (this.currentPage < getNumPages() - 1) {
                this.currentPage++;
            }
        }

        updateButtonVisibility();
    }

    private void updateButtonVisibility() {
        this.forwardButton.visible = this.currentPage < this.totalPages - 1;
        this.backButton.visible = this.currentPage > 0;
    }

    private void saveChanges() {
        updateLocalCopy();
        int slot = this.hand == InteractionHand.MAIN_HAND ? this.owner.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND;
        ClientPacketDistributor.sendToServer(new EditChecklistPayload(slot, this.localContent));
    }

    private void updateLocalCopy() {
        this.checklistItem.set(GalacticraftDataComponents.PRE_LAUNCH_CHECKLIST_CONTENTS, new PreLaunchChecklistContent(this.checklistEntries));
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return switch (event.shortcutKey()) {
            case 1073741899 -> {
                this.backButton.onPress(event);
                yield true;
            }
            case 1073741902 -> {
                this.forwardButton.onPress(event);
                yield true;
            }
            default -> super.keyPressed(event);
        };
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURES, backgroundLeft(), backgroundTop(), 0.0F, 0.0F, 192, 192, 256, 256);
    }
}
