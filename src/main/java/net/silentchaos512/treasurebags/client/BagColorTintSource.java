package net.silentchaos512.treasurebags.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.silentchaos512.treasurebags.item.TreasureBagItem;
import org.jspecify.annotations.Nullable;

/**
 * Tints a layer of the treasure bag model with the color defined by the bag type.
 *
 * @param layer The model layer: 0 = bag, 1 = overlay, 2 = string
 */
public record BagColorTintSource(int layer) implements ItemTintSource {
    public static final MapCodec<BagColorTintSource> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.INT.fieldOf("layer").forGetter(BagColorTintSource::layer)
            ).apply(instance, BagColorTintSource::new)
    );

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        return TreasureBagItem.getColor(stack, this.layer);
    }

    @Override
    public MapCodec<BagColorTintSource> type() {
        return MAP_CODEC;
    }
}
