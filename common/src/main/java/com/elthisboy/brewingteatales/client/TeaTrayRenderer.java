package com.elthisboy.brewingteatales.client;

import com.elthisboy.brewingteatales.blocks.CupBlock;
import com.elthisboy.brewingteatales.blocks.DrinkCupBlock;
import com.elthisboy.brewingteatales.blocks.TeaTrayBlock;
import com.elthisboy.brewingteatales.blocks.TeaTrayBlockEntity;
import com.elthisboy.brewingteatales.blocks.TeacupBlock;
import com.elthisboy.brewingteatales.content.Brewing;
import com.elthisboy.brewingteatales.items.Drinking;
import com.elthisboy.brewingteatales.items.WaterCupItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Dibuja lo que hay sobre la bandeja.
 *
 * Las tazas van paradas, con el modelo de su bloque; lo demas va acostado,
 * como la comida en una fogata.
 */
public class TeaTrayRenderer implements BlockEntityRenderer<TeaTrayBlockEntity> {

    private static final float TOP = 1.25F / 16.0F;
    private static final float CUP_SCALE = 0.8F;
    private static final float FLAT_SCALE = 0.36F;

    private final BlockRenderDispatcher blocks;
    private final ItemRenderer items;

    public TeaTrayRenderer(BlockEntityRendererProvider.Context context) {
        this.blocks = context.getBlockRenderDispatcher();
        this.items = context.getItemRenderer();
    }

    /** El bloque con el que se ve parada esta taza, o null si va acostada. */
    @Nullable
    private static BlockState standing(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem item)) {
            return null;
        }
        Block block = item.getBlock();
        if (block instanceof DrinkCupBlock cup) {
            return block.defaultBlockState()
                    .setValue(DrinkCupBlock.CUP, Drinking.cupOf(cup.drink(), stack))
                    .setValue(DrinkCupBlock.FILLED, true)
                    .setValue(DrinkCupBlock.MILK, Brewing.needsMilk(cup.drink()));
        }
        if (block instanceof CupBlock) {
            return block.defaultBlockState().setValue(CupBlock.WATER, item instanceof WaterCupItem);
        }
        return block instanceof TeacupBlock ? block.defaultBlockState() : null;
    }

    @Override
    public void render(TeaTrayBlockEntity tray, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        boolean turned = tray.getBlockState().getValue(TeaTrayBlock.FACING).getAxis()
                == net.minecraft.core.Direction.Axis.X;
        float yaw = -tray.getBlockState().getValue(TeaTrayBlock.FACING).getOpposite().toYRot();
        for (int slot = 0; slot < TeaTrayBlockEntity.SLOTS; slot++) {
            ItemStack stack = tray.get(slot);
            if (stack.isEmpty()) {
                continue;
            }
            float wide = 3.5F / 16.0F;
            float deep = 3.0F / 16.0F;
            float x = turned ? deep : wide;
            float z = turned ? wide : deep;
            pose.pushPose();
            pose.translate(0.5F + (slot % 2 == 0 ? -x : x), TOP, 0.5F + (slot / 2 == 0 ? -z : z));
            pose.mulPose(Axis.YP.rotationDegrees(yaw));
            BlockState cup = standing(stack);
            if (cup != null) {
                pose.scale(CUP_SCALE, CUP_SCALE, CUP_SCALE);
                pose.translate(-0.5F, 0.0F, -0.5F);
                blocks.renderSingleBlock(cup, pose, buffers, light, overlay);
            } else {
                pose.translate(0.0F, FLAT_SCALE / 32.0F, 0.0F);
                pose.mulPose(Axis.XP.rotationDegrees(90.0F));
                pose.scale(FLAT_SCALE, FLAT_SCALE, FLAT_SCALE);
                items.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, pose, buffers, tray.getLevel(), slot);
            }
            pose.popPose();
        }
    }
}
