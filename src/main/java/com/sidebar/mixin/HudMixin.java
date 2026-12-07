package com.sidebar.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.sidebar.config.SidebarConfig;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Applies user-configured scale and optional score-number hiding to the vanilla scoreboard sidebar.
 */
@Mixin(Hud.class)
public abstract class HudMixin {
    @WrapMethod(method = "displayScoreboardSidebar")
    private void sidebar$scaleScoreboardSidebar(
            GuiGraphicsExtractor guiGraphics, Objective objective, Operation<Void> original
    ) {
        if (SidebarConfig.isDefaultScale()) {
            original.call(guiGraphics, objective);
            return;
        }

        float scale = SidebarConfig.scaleFactor();
        Matrix3x2fStack pose = guiGraphics.pose();
        pose.pushMatrix();
        pose.scaleAround(scale, scale, guiGraphics.guiWidth(), guiGraphics.guiHeight() / 2.0f);
        try {
            original.call(guiGraphics, objective);
        } finally {
            pose.popMatrix();
        }
    }

    @ModifyExpressionValue(
            method = "displayScoreboardSidebar",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/gui/Hud$1DisplayEntry;scoreWidth:I"
            )
    )
    private int sidebar$hideScoreWidth(int original) {
        return SidebarConfig.hideScoreNumbers() ? 0 : original;
    }

    @WrapWithCondition(
            method = "displayScoreboardSidebar",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V",
                    ordinal = 2
            )
    )
    private boolean sidebar$shouldDrawScoreText(
            GuiGraphicsExtractor instance, Font font, Component text, int x, int y, int color, boolean shadow
    ) {
        return !SidebarConfig.hideScoreNumbers();
    }
}
