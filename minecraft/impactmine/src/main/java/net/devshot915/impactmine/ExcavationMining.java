package net.devshot915.impactmine;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.registry.tag.BlockTags;

public final class ExcavationMining {
    private static final TagKey<Enchantment> EXCAVATION_ENCHANTMENT =
            TagKey.of(RegistryKeys.ENCHANTMENT, Identifier.of(ImpactMine.MOD_ID, "excavation"));
    private static final TagKey<Item> SUPPORTED_PICKAXES =
            TagKey.of(RegistryKeys.ITEM, Identifier.of(ImpactMine.MOD_ID, "pickaxes"));

    private static final Map<UUID, MiningHit> LAST_HITS = new HashMap<>();
    private static final Set<UUID> PROCESSING_PLAYERS = new HashSet<>();

    private ExcavationMining() {
    }

    public static void register() {
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (!world.isClient && hand == Hand.MAIN_HAND) {
                LAST_HITS.put(
                        player.getUuid(),
                        new MiningHit(new BlockPos(pos.getX(), pos.getY(), pos.getZ()), direction)
                );
            }
            return ActionResult.PASS;
        });

        PlayerBlockBreakEvents.AFTER.register(ExcavationMining::afterBlockBreak);
    }

    private static void afterBlockBreak(
            World world,
            PlayerEntity player,
            BlockPos brokenPos,
            BlockState brokenState,
            net.minecraft.block.entity.BlockEntity brokenBlockEntity
    ) {
        UUID playerId = player.getUuid();
        MiningHit hit = LAST_HITS.remove(playerId);

        if (!(world instanceof ServerWorld serverWorld)
                || !(player instanceof ServerPlayerEntity serverPlayer)) {
            return;
        }

        // Secondary breaks use this same event; prevent another 3x3 activation.
        if (PROCESSING_PLAYERS.contains(playerId)) {
            return;
        }

        if (serverPlayer.isCreative()
                || serverPlayer.isSpectator()
                || !isExcavationPickaxe(serverPlayer.getMainHandStack())) {
            return;
        }

        Direction hitFace = hit != null && hit.pos().equals(brokenPos)
                ? hit.face()
                : getFallbackFace(serverPlayer);

        int extraBlocksBroken = 0;
        PROCESSING_PLAYERS.add(playerId);

        try {
            outer:
            for (int first = -1; first <= 1; first++) {
                for (int second = -1; second <= 1; second++) {
                    if (first == 0 && second == 0) {
                        continue;
                    }

                    if (!isExcavationPickaxe(serverPlayer.getMainHandStack())) {
                        break outer;
                    }

                    BlockPos targetPos = getPlaneOffset(brokenPos, hitFace, first, second);
                    if (!isEligibleExtraBlock(serverWorld, serverPlayer, targetPos)) {
                        continue;
                    }

                    // Reuses vanilla's server interaction flow for drops, XP,
                    // durability, tool checks and Fabric protection callbacks.
                    if (serverPlayer.interactionManager.tryBreakBlock(targetPos)) {
                        extraBlocksBroken++;
                    }
                }
            }
        } finally {
            PROCESSING_PLAYERS.remove(playerId);
        }

        if (extraBlocksBroken > 0) {
            playMiningFeedback(serverWorld, brokenPos);
        }
    }

    private static boolean isExcavationPickaxe(ItemStack stack) {
        return !stack.isEmpty()
                && stack.isIn(SUPPORTED_PICKAXES)
                && EnchantmentHelper.hasAnyEnchantmentsIn(stack, EXCAVATION_ENCHANTMENT);
    }

    private static boolean isEligibleExtraBlock(
            ServerWorld world,
            ServerPlayerEntity player,
            BlockPos pos
    ) {
        BlockState state = world.getBlockState(pos);

        if (state.isAir()
                || state.getHardness(world, pos) < 0.0F
                || state.hasBlockEntity()
                || world.getBlockEntity(pos) != null
                || !state.isIn(BlockTags.PICKAXE_MINEABLE)) {
            return false;
        }

        return player.canHarvest(state);
    }

    private static BlockPos getPlaneOffset(
            BlockPos center,
            Direction face,
            int first,
            int second
    ) {
        return switch (face.getAxis()) {
            case Y -> center.add(first, 0, second);
            case X -> center.add(0, first, second);
            case Z -> center.add(first, second, 0);
        };
    }

    private static Direction getFallbackFace(PlayerEntity player) {
        float pitch = player.getPitch();
        if (pitch > 45.0F) {
            return Direction.UP;
        }
        if (pitch < -45.0F) {
            return Direction.DOWN;
        }
        return player.getHorizontalFacing();
    }

    private static void playMiningFeedback(ServerWorld world, BlockPos center) {
        // Temporary layered feedback using vanilla sounds. Custom OGG audio
        // is planned for the audio-polish milestone.
        world.playSound(null, center, SoundEvents.BLOCK_ANVIL_LAND,
                SoundCategory.BLOCKS, 0.85F, 0.85F);
        world.playSound(null, center, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                SoundCategory.BLOCKS, 0.55F, 1.25F);

        world.spawnParticles(
                ParticleTypes.CRIT,
                center.getX() + 0.5D,
                center.getY() + 0.5D,
                center.getZ() + 0.5D,
                10, 0.30D, 0.30D, 0.30D, 0.08D
        );
    }

    private record MiningHit(BlockPos pos, Direction face) {
    }
}
