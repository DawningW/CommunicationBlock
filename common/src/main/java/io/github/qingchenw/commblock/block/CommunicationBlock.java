package io.github.qingchenw.commblock.block;

import com.mojang.serialization.MapCodec;
import io.github.qingchenw.commblock.blockentity.CommunicationBlockEntity;
import io.github.qingchenw.commblock.entity.PlayerExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class CommunicationBlock extends BaseEntityBlock implements GameMasterBlock {
    public static final MapCodec<CommunicationBlock> CODEC = simpleCodec(CommunicationBlock::new);

    public CommunicationBlock(Properties properties) {
        super(properties);
    }

    public CommunicationBlock() {
        this(Properties.of()
                .mapColor(MapColor.COLOR_BROWN)
                .requiresCorrectToolForDrops()
                .strength(-1.0F, 3600000.0F)
                .noLootTable());
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CommunicationBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity instanceof CommunicationBlockEntity ? ((CommunicationBlockEntity) blockEntity).getSuccessCount() : 0;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (level.getBlockEntity(pos) instanceof CommunicationBlockEntity communicationBlockEntity) {
            if (stack.has(DataComponents.CUSTOM_NAME)) {
                communicationBlockEntity.setName(stack.getHoverName());
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof CommunicationBlockEntity communicationBlockEntity
                && player.canUseGameMasterBlocks()) {
            ((PlayerExtension) player).openCommunicationBlock(communicationBlockEntity);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (!level.isClientSide) {
            if (level.getBlockEntity(pos) instanceof CommunicationBlockEntity communicationBlockEntity) {
                boolean newState = level.hasNeighborSignal(pos);
                boolean oldState = communicationBlockEntity.isPowered();
                communicationBlockEntity.setPowered(newState);
                if (!oldState && newState) {
                    level.scheduleTick(pos, this, 1);
                }
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof CommunicationBlockEntity communicationBlockEntity) {
            communicationBlockEntity.sendData(level);
            level.updateNeighbourForOutputSignal(pos, this);
        }
    }
}
