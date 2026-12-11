package io.kalishak.galacticraftlegacy.world.item.component;

import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.kalishak.galacticraftlegacy.component.ChecklistEntry;
import io.kalishak.galacticraftlegacy.galaxies.celestial.Celestial;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;
import java.util.Map;

public record PreLaunchChecklistContent(Map<Holder<Celestial>, List<Entry>> pages) {
    private static final Codec<Map<Holder<Celestial>, List<Entry>>> ENTRY_CODEC = Codec.unboundedMap(
            Celestial.CODEC
                    .validate(celestialHolder -> celestialHolder.value().checklist().size() > 0
                            ? DataResult.success(celestialHolder)
                            : DataResult.error(() -> "Celestial body does not have any checklist")
                    ),
            Entry.CODEC.listOf(1, 16) //we expect at least one check
    );
    public static final Codec<PreLaunchChecklistContent> CODEC = RecordCodecBuilder.create(i -> i.group(
            ENTRY_CODEC.optionalFieldOf("pages", Maps.newHashMap()).forGetter(PreLaunchChecklistContent::pages)
    ).apply(i, PreLaunchChecklistContent::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, PreLaunchChecklistContent> STREAM_CODEC = ByteBufCodecs.map(
            Maps::newHashMapWithExpectedSize,
            Celestial.STREAM_CODEC,
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list(16))
    ).map(PreLaunchChecklistContent::new, checklistContent -> Maps.newHashMap(checklistContent.pages()));

    public record Entry(Holder<ChecklistEntry> checklistEntry, boolean isChecked) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                ChecklistEntry.CODEC.fieldOf("checklistEntry").forGetter(Entry::checklistEntry),
                Codec.BOOL.optionalFieldOf("isChecked", false).forGetter(Entry::isChecked)
        ).apply(i, Entry::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                ChecklistEntry.STREAM_CODEC, Entry::checklistEntry,
                ByteBufCodecs.BOOL, Entry::isChecked,
                Entry::new
        );
    }
}
