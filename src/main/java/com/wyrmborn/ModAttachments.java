package com.wyrmborn;

import java.util.function.Supplier;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, WyrmbornMod.MODID);

    public static final Supplier<AttachmentType<DragonData>> DRAGON = ATTACHMENTS.register("dragon",
            () -> AttachmentType.builder(DragonData::new)
                    .serialize(DragonData.CODEC)
                    .copyOnDeath()
                    .build());

    private ModAttachments() {}
}
