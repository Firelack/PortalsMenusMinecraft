package firelack.freeinventory.mixin.client;

import firelack.freeinventory.client.FreeInventoryClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.phys.AABB;

@Mixin(Gui.class)
public class NoPortalCloseMixin {

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void preventPortalClosing(Screen screen, CallbackInfo ci) {
        
        Minecraft mc = Minecraft.getInstance();

        if (screen == null) {
            boolean isInPortal = mc.player != null && (mc.player.portalProcess != null || isInsideAnyPortal(mc.player));

            if (isInPortal) {
                if (!FreeInventoryClient.isInputActive) {
                    if (mc.gui.screen() instanceof AbstractContainerScreen) {
                        ci.cancel();
                    }
                }
            }
        }
    }

    @Unique
    private boolean isInsideAnyPortal(Player player) {
        AABB box = player.getBoundingBox();
        BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
        BlockPos max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
             String id = BuiltInRegistries.BLOCK.getKey(player.level().getBlockState(pos).getBlock()).toString();
             if (id.contains("portal")) return true;
        }
        return false;
    }
}