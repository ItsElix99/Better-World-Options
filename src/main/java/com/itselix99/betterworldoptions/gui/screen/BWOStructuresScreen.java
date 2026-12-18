package com.itselix99.betterworldoptions.gui.screen;

import com.itselix99.betterworldoptions.api.options.OptionType;
import com.itselix99.betterworldoptions.api.structure.Structure;
import com.itselix99.betterworldoptions.api.worldtype.WorldType;
import com.itselix99.betterworldoptions.gui.widget.list.BWOStructuresListWidget;
import com.itselix99.betterworldoptions.gui.widget.list.EntryListWidgetButtons;
import com.itselix99.betterworldoptions.interfaces.BWOScreen;
import com.itselix99.betterworldoptions.mixin.screen.AlphaWorldStorageSourceAccessor;
import com.itselix99.betterworldoptions.world.BWOWorldPropertiesStorage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.TranslationStorage;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.storage.WorldStorageSource;
import net.modificationstation.stationapi.api.util.Identifier;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class BWOStructuresScreen extends Screen {
    private final Screen parent;
    private final TranslationStorage translation = TranslationStorage.getInstance();
    protected String title = this.translation.get("mapFeatures.title");
    private final BWOWorldPropertiesStorage bwoWorldPropertiesStorage;
    private EntryListWidgetButtons listWidget;
    private WorldType worldType;
    private final Map<Identifier, Boolean> structuresToEdit;
    private final boolean editStructures;
    private final String worldName;

    public BWOStructuresScreen(Screen parent, BWOWorldPropertiesStorage bwoWorldPropertiesStorage, boolean editStructures, String worldName) {
        this.parent = parent;
        this.bwoWorldPropertiesStorage = bwoWorldPropertiesStorage;
        this.structuresToEdit = new HashMap<>();
        this.editStructures = editStructures;
        this.worldName = worldName;
    }

    @Override
    public void tick() {
        this.listWidget.tick();
    }

    @SuppressWarnings("unchecked")
    public void init() {
        this.buttons.clear();
        if (this.listWidget != null) ((BWOStructuresListWidget)this.listWidget).entries.clear();

        if (this.editStructures) {
            this.getStructuresFromNBT();
        }

        this.buttons.add(new ButtonWidget(0, this.width / 2 - 105, 20, 100, 20, this.translation.get("mapFeatures.enableAll")));
        this.buttons.add(new ButtonWidget(1, this.width / 2 + 5, 20, 100, 20, this.translation.get("mapFeatures.disableAll")));
        this.buttons.add(new ButtonWidget(10000, this.width / 2 - 100, this.height - 27, this.editStructures ? "Save" : this.translation.get("gui.done")));
        Structure[] structures;
        int i = 0;

        structures = new Structure[Structure.getStructuresList().size()];
        for (Structure structure : Structure.getStructuresList()) {
            structures[i] = structure;
            ++i;
        }

        this.listWidget = new BWOStructuresListWidget(this.minecraft, this.width, this.height, 44, this.height - 32, 25, this.bwoWorldPropertiesStorage, this.worldType, this.editStructures, this.structuresToEdit, structures);
    }

    private void getStructuresFromNBT() {
        if (!this.structuresToEdit.isEmpty()) return;

        WorldStorageSource var2 = this.minecraft.getWorldStorageSource();
        File var3 = new File(((AlphaWorldStorageSourceAccessor) var2).getDir(), this.worldName);
        if (var3.exists()) {
            File var4 = new File(var3, "level.dat");
            if (var4.exists()) {
                try {
                    NbtCompound var5 = NbtIo.readCompressed(new FileInputStream(var4));
                    NbtCompound var6 = var5.getCompound("Data");
                    NbtCompound var7 = var6.getCompound("BetterWorldOptions");
                    String worldTypeId = var7.getString("WorldType");
                    this.worldType = worldTypeId.contains(":") ? WorldType.getWorldTypeById(Identifier.of(worldTypeId)) : WorldType.getWorldTypeByLegacyId(worldTypeId);
                    NbtCompound var8 = var7.getCompound("Structures");

                    for (Structure structure : Structure.getStructuresList()) {
                        if (var8.contains(structure.getId().toString())) {
                            this.structuresToEdit.put(structure.getId(), var8.getBoolean(structure.getId().toString()));
                        } else {
                            this.structuresToEdit.put(structure.getId(), false);
                        }
                    }
                } catch (Exception var7) {
                    var7.printStackTrace();
                }
            }

        }
    }

    private void saveStructures() {
        WorldStorageSource var2 = this.minecraft.getWorldStorageSource();
        File var3 = new File(((AlphaWorldStorageSourceAccessor) var2).getDir(), this.worldName);
        if (var3.exists()) {
            File var4 = new File(var3, "level.dat");
            if (var4.exists()) {
                try {
                    NbtCompound var5 = NbtIo.readCompressed(new FileInputStream(var4));
                    NbtCompound var6 = var5.getCompound("Data");
                    NbtCompound var7 = var6.getCompound("BetterWorldOptions");
                    NbtCompound var8 = var7.getCompound("Structures");

                    for (Map.Entry<Identifier, Boolean> structure : this.structuresToEdit.entrySet()) {
                        var8.putBoolean(structure.getKey().toString(), structure.getValue());
                    }

                    NbtIo.writeCompressed(var5, new FileOutputStream(var4));
                } catch (Exception var7) {
                    var7.printStackTrace();
                }
            }

        }
    }

    public void onMouseEvent() {
        super.onMouseEvent();
        this.listWidget.handleMouse();
    }

    protected void buttonClicked(ButtonWidget button) {
        if (button.active) {
            Identifier worldType = this.editStructures ? this.worldType.getId() : Identifier.of(this.bwoWorldPropertiesStorage.getOptionValue("WorldType", OptionType.GENERAL_OPTION, ""));
            if (button.id == 0) {
                for (int i = 0; i < Structure.getStructuresList().size(); ++i) {
                    Structure structure = Structure.getStructuresList().get(i);
                    if (!structure.getIncompatibleWorldTypes().contains(worldType)) {
                        if (this.editStructures) {
                            this.structuresToEdit.put(structure.getId(), true);
                        } else {
                            this.bwoWorldPropertiesStorage.setGenerateStructure(structure.getId(), true);
                        }
                    }

                    boolean value = this.editStructures ? this.structuresToEdit.get(structure.getId()) : this.bwoWorldPropertiesStorage.isGenerateStructure(structure.getId());
                    ((BWOScreen) this.listWidget).bwo_getButtonsList().get(i).text = structure.getName() + ": " + (value ? this.translation.get("options.on") : this.translation.get("options.off"));
                }
            } else if (button.id == 1) {
                for (int i = 0; i < Structure.getStructuresList().size(); ++i) {
                    Structure structure = Structure.getStructuresList().get(i);
                    if (!structure.getIncompatibleWorldTypes().contains(worldType)) {
                        if (this.editStructures) {
                            this.structuresToEdit.put(structure.getId(), false);
                        } else {
                            this.bwoWorldPropertiesStorage.setGenerateStructure(structure.getId(), false);
                        }
                    }

                    boolean value = this.editStructures ? this.structuresToEdit.get(structure.getId()) : this.bwoWorldPropertiesStorage.isGenerateStructure(structure.getId());
                    ((BWOScreen) this.listWidget).bwo_getButtonsList().get(i).text = structure.getName() + ": " + (value ? this.translation.get("options.on") : this.translation.get("options.off"));
                }
            } else if (button.id == 10000) {
                if (this.editStructures) {
                    this.saveStructures();
                }

                this.minecraft.setScreen(this.parent);
            }
        }
    }

    protected void keyPressed(char character, int keyCode) {
        this.listWidget.keyPressed(character, keyCode);
    }

    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        this.listWidget.mouseClicked(mouseX, mouseY, button);
    }

    protected void mouseReleased(int mouseX, int mouseY, int button) {
        super.mouseReleased(mouseX, mouseY, button);
        this.listWidget.mouseReleased(mouseX, mouseY, button);
    }

    public void render(int mouseX, int mouseY, float delta) {
        this.renderBackground();
        this.listWidget.render(mouseX, mouseY, delta);
        this.listWidget.renderTooltip(mouseX, mouseY);
        this.drawCenteredTextWithShadow(this.textRenderer, this.translation.get(this.title), this.width / 2, 5, 16777215);
        super.render(mouseX, mouseY, delta);
    }
}