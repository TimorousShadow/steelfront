package dev.timorousshadow.steelfront.item;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.industry.OilField;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public class ProspectorItem extends InfoItem {
    private static final int REACH = 12;
    private static final String[] WAYS = {"south", "south-west", "west", "north-west", "north", "north-east", "east", "south-east"};

    public ProspectorItem(Content.ItemSpec spec) {
        super(spec);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            player.displayClientMessage(read(server, player.blockPosition()), true);
            level.playSound(null, player.blockPosition(), Content.sound("beep"), SoundSource.PLAYERS, 0.7f, 0.8f);
            player.getCooldowns().addCooldown(this, 40);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static ChunkPos nearest(long seed, ChunkPos at) {
        ChunkPos best = null;
        double score = Double.MAX_VALUE;
        for (int x = -REACH; x <= REACH; x++) {
            for (int z = -REACH; z <= REACH; z++) {
                ChunkPos chunk = new ChunkPos(at.x + x, at.z + z);
                float rich = OilField.richness(seed, chunk);
                double far = Math.hypot(x, z) - rich * 4;
                if (rich > 0.15f && far < score) {
                    score = far;
                    best = chunk;
                }
            }
        }
        return best;
    }

    public static Component read(ServerLevel level, BlockPos pos) {
        return null;
    }
}
