package com.itselix99.betterworldoptions.event;

import com.itselix99.betterworldoptions.gui.screen.BWOStructuresScreen;
import net.mine_diver.unsafeevents.listener.EventListener;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.modificationstation.stationapi.api.client.event.gui.screen.EditWorldScreenEvent;
import net.modificationstation.stationapi.api.client.gui.widget.ButtonWidgetDetachedContext;
import net.modificationstation.stationapi.mixin.gui.client.ScreenAccessor;

public class EditWorldScreenListener {

    @EventListener
    public void registerEditStructures(EditWorldScreenEvent.ScrollableButtonContextRegister event) {
        event.contexts.add(screen -> new ButtonWidgetDetachedContext(
                id -> new ButtonWidget(id, 0, 0, "Edit Structures"),
                button -> ((ScreenAccessor) screen).getMinecraft().setScreen(new BWOStructuresScreen(screen, null, true, screen.worldData.getSaveName()))
        ));
    }
}