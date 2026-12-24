package com.elthisboy.brewingteatales.client;

import com.elthisboy.brewingteatales.BrewingTeaTales;
import com.elthisboy.brewingteatales.blocks.CupBlock;
import com.elthisboy.brewingteatales.blocks.DrinkCupBlock;
import com.elthisboy.brewingteatales.blocks.TeaTrayBlock;
import com.elthisboy.brewingteatales.blocks.TeaTrayBlockEntity;
import com.elthisboy.brewingteatales.blocks.TeacupBlock;
import com.elthisboy.brewingteatales.items.Drinking;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * Dibuja lo que hay sobre la bandeja.
 *
 * Las tazas van paradas, con el modelo de su bloque; lo demas va acostado,
 * como la comida en una fogata.
 */
public class TeaTrayRenderer implements BlockEntityRenderer<TeaTrayBlockEntity, TeaTrayRenderer.State> {

    private static final float TOP = 1.25F / 16.0F;
    private static final float CUP_SCALE = 0.8F;
    private static final float FLAT_SCALE = 0.36F;

    /** Lo que hace falta para dibujar una bandeja, ya sin tocar el mundo. */
    public static class State extends BlockEntityRenderState {
        private final ItemStackRenderState[] items = new ItemStackRenderState[TeaTrayBlockEntity.SLOTS];
        private final boolean[] standing = new boolean[TeaTrayBlockEntity.SLOTS];
        private Direction facing = Direction.NORTH;
    }

    private final ItemModelResolver models;

    public TeaTrayRenderer(BlockEntityRendererProvider.Context context) {
        this.models = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    /** El modelo de {@code items/tray} con el que se ve parada esta taza, o null si va acostada. */
    @Nullable
    public static String standing(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem item)) {
            return null;
        }
        Block block = item.getBlock();
        if (block instanceof DrinkCupBlock cup) {
            return cup.drink().id() + "_" + Drinking.cupOf(cup.drink(), stack).getSerializedName();
        }
        return block instanceof CupBlock || block instanceof TeacupBlock
                ? BuiltInRegistries.ITEM.getKey(item).getPath() : null;
    }

    @Override
    public void extractRenderState(TeaTrayBlockEntity tray, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(tray, state, partialTick, camera, breaking);
        state.facing = tray.getBlockState().getValue(TeaTrayBlock.FACING);
        for (int slot = 0; slot < TeaTrayBlockEntity.SLOTS; slot++) {
            ItemStack stack = tray.get(slot);
            String cup = standing(stack);
            if (cup != null) {
                stack = stack.copy();
                stack.set(DataComponents.ITEM_MODEL, BrewingTeaTales.id("tray/" + cup));
            }
            ItemStackRenderState item = new ItemStackRenderState();
            models.updateForTopItem(item, stack, cup != null ? ItemDisplayContext.NONE : ItemDisplayContext.FIXED,
                    tray.getLevel(), null, slot);
            state.items[slot] = item;
            state.standing[slot] = cup != null;
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        boolean turned = state.facing.getAxis() == Direction.Axis.X;
        float yaw = -state.facing.getOpposite().toYRot();
        for (int slot = 0; slot < TeaTrayBlockEntity.SLOTS; slot++) {
            ItemStackRenderState item = state.items[slot];
            if (item == null || item.isEmpty()) {
                continue;
            }
            float wide = 3.5F / 16.0F;
            float deep = 3.0F / 16.0F;
            float x = turned ? deep : wide;
            float z = turned ? wide : deep;
            pose.pushPose();
            pose.translate(0.5F + (slot % 2 == 0 ? -x : x), TOP, 0.5F + (slot / 2 == 0 ? -z : z));
            pose.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(yaw)));
            if (state.standing[slot]) {
                // El modelo de un item sale centrado: hay que subirlo media altura
                pose.translate(0.0F, CUP_SCALE / 2.0F, 0.0F);
                pose.scale(CUP_SCALE, CUP_SCALE, CUP_SCALE);
            } else {
                pose.translate(0.0F, FLAT_SCALE / 32.0F, 0.0F);
                pose.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(90.0F)));
                pose.scale(FLAT_SCALE, FLAT_SCALE, FLAT_SCALE);
            }
            item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }
}
