package foo.starred.ionic.mixin.mixins.event.gui;

import foo.starred.ionic.event.impl.GuiEvent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//~ if >= 26.4 'net.minecraft.world.inventory.Slot' -> 'net.minecraft.client.gui.components.inventory.SlotWidget'
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ContainerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
    //~ if >= 26.4 'Lnet/minecraft/world/inventory/Slot;' -> 'Lnet/minecraft/client/gui/components/inventory/SlotWidget;'
    @Inject(method = "slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ContainerInput;)V", at = @At("HEAD"), cancellable = true)
    //~ if >= 26.4 'Slot slot' -> 'SlotWidget slot'
    private void ionic$slotClicked(Slot slot, int slotId, int button, ContainerInput input, CallbackInfo ci) {
        if (new GuiEvent.Click.Slot(ionic$self(), slotId).post()) ci.cancel();
    }

    @Unique
    private AbstractContainerScreen<?> ionic$self() {
        return (AbstractContainerScreen<?>) (Object) this;
    }
}
