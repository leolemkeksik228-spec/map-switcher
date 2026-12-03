package com.example.mapswap.mixin;

import com.example.mapswap.MapSwapClient;
import net.minecraft.client.render.MapRenderState;
import net.minecraft.client.render.MapRenderer;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.item.map.MapState;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MapRenderer.class)
public class MapRendererMixin {
    // Runs after the game has prepared a map for drawing. Only the drawing data changes.
    @Inject(method = "update", at = @At("TAIL"))
    private void mapswap$replacePicture(MapIdComponent mapId, MapState mapState,
                                        MapRenderState renderState, CallbackInfo ci) {
        Identifier texture = MapSwapClient.getActiveTexture();
        if (texture != null) {
            renderState.texture = texture;
            renderState.decorations.clear();
        }
    }
}
