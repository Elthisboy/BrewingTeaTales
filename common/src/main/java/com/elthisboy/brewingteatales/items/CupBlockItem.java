package com.elthisboy.brewingteatales.items;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Un recipiente vacio que se puede apoyar como decoracion.
 *
 * Se coloca con click derecho normal, como cualquier bloque. Los que ademas se
 * llenan en el agua — el vaso y la tetera — lo resuelven en {@code use}, que
 * corre cuando el click no pego contra ningun bloque.
 */
public class CupBlockItem extends BlockItem {

    public CupBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public String getDescriptionId() {
        // Sin esto tomaria el nombre del bloque en vez del suyo
        return this.getOrCreateDescriptionId();
    }

    /** Si este recipiente se llena apuntandole al agua. */
    protected boolean fillsWithWater() {
        return false;
    }

    /**
     * Apuntar al agua llena; agachado apoya.
     *
     * Hace falta pisar {@code useOn} porque el rayo con el que Minecraft elige
     * contra que bloque hiciste click **ignora el agua**: mirando un charco la
     * mira le pega al fondo, y como colocar un bloque consume el click, la
     * tetera terminaba apoyada abajo del agua en vez de llenarse. Devolver
     * {@code PASS} deja que el click siga hasta {@code use}, que es donde vive
     * el llenado.
     *
     * Si no hay agua enfrente no pasa nada de esto y el recipiente se apoya
     * normal, asi que en tierra firme el gesto es el de siempre.
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (fillsWithWater() && player != null && !player.isSecondaryUseActive()
                && isLookingAtWater(context.getLevel(), player)) {
            return InteractionResult.PASS;
        }
        return super.useOn(context);
    }

    /** Si lo primero que hay enfrente, contando el agua, es agua. */
    private static boolean isLookingAtWater(Level level, Player player) {
        HitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        BlockPos pos = ((BlockHitResult) hit).getBlockPos();
        return level.getBlockState(pos).is(Blocks.WATER_CAULDRON)
                || level.getFluidState(pos).is(FluidTags.WATER);
    }
}
