package net.createcobblestone.fabric.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import net.createcobblestone.fabric.blocks.MechanicalGeneratorBlock;
import net.createcobblestone.fabric.blocks.MechanicalGeneratorBlockEntity;
import net.createcobblestone.fabric.data.GeneratorType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Draws the shaft (if Flywheel does not do that) and the generated block on the four sides without a shaft.
 */
public class MechanicalGeneratorRenderer extends KineticBlockEntityRenderer<MechanicalGeneratorBlockEntity, MechanicalGeneratorRenderer.State> {

    public static class State extends KineticRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        final Direction[] sides = new Direction[4];
        final int[] sideLight = new int[4];
        boolean hasItem;
    }

    private final ItemModelResolver itemModelResolver;

    public MechanicalGeneratorRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
        itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected BlockState getRenderedBlockState(MechanicalGeneratorBlockEntity be) {
        return shaft(getRotationAxisOf(be));
    }

    @Override
    public void extractRenderState(MechanicalGeneratorBlockEntity be, State state, float partialTicks, Vec3 cameraPos, @Nullable CrumblingOverlay crumblingOverlay) {
        super.extractRenderState(be, state, partialTicks, cameraPos, crumblingOverlay);

        if (state.support) {
            // Flywheel draws the shaft, so the call above did nothing. Without the basic state nothing would be drawn.
            BlockEntityRenderState.extractBase(be, state, crumblingOverlay);
        }

        Level level = be.getLevel();
        state.hasItem = level != null && be.type != GeneratorType.NONE;
        if (!state.hasItem) {
            return;
        }

        itemModelResolver.updateForTopItem(state.item, new ItemStack(be.type.getBlock()), ItemDisplayContext.FIXED, level, null, 0);

        Direction facing = be.getBlockState().getValue(MechanicalGeneratorBlock.HORIZONTAL_FACING);
        state.sides[0] = Direction.UP;
        state.sides[1] = Direction.DOWN;
        state.sides[2] = facing.getClockWise();
        state.sides[3] = facing.getCounterClockWise();

        // The generator itself is a full block, so each side is lit by the block next to it
        for (int i = 0; i < state.sides.length; i++) {
            BlockPos sidePos = be.getBlockPos().relative(state.sides[i]);
            int blockBright = level.getBrightness(LightLayer.BLOCK, sidePos);
            int skyBright = level.getBrightness(LightLayer.SKY, sidePos);
            state.sideLight[i] = (skyBright << 20) + (blockBright << 4);
        }
    }

    @Override
    public void submit(State state, PoseStack ms, SubmitNodeCollector queue, CameraRenderState camera) {
        if (state.hasItem) {
            for (int i = 0; i < state.sides.length; i++) {
                Direction side = state.sides[i];

                ms.pushPose();
                ms.translate(0.5 + side.getStepX() * 0.5, 0.5 + side.getStepY() * 0.5, 0.5 + side.getStepZ() * 0.5);
                ms.scale(0.5f, 0.5f, 0.5f);
                state.item.submit(ms, queue, state.sideLight[i], OverlayTexture.NO_OVERLAY, 0);
                ms.popPose();
            }
        }

        // Last, because this rotates the pose
        super.submit(state, ms, queue, camera);
    }
}
