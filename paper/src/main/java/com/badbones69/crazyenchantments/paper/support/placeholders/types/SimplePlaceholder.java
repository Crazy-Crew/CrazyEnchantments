package com.badbones69.crazyenchantments.paper.support.placeholders.types;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.api.CrazyManager;
import com.badbones69.crazyenchantments.paper.api.objects.gkitz.GKitz;
import com.badbones69.crazyenchantments.paper.api.objects.gkitz.GkitCoolDown;
import com.badbones69.crazyenchantments.paper.support.placeholders.api.AbstractPlaceholder;
import com.ryderbelserion.crazyenchantments.common.CrazyEnchantmentsPlugin;
import com.ryderbelserion.crazyenchantments.common.storage.StorageHolder;
import com.ryderbelserion.fusion.api.enums.Level;
import com.ryderbelserion.fusion.paper.FusionPaper;
import org.jspecify.annotations.NonNull;
import java.util.Optional;
import java.util.UUID;

public final class SimplePlaceholder implements AbstractPlaceholder {

    private final CrazyEnchantments plugin = CrazyEnchantments.getPlugin();

    private final CrazyManager crazyManager = this.plugin.getCrazyManager();

    private final CrazyEnchantmentsPlugin platform = this.plugin.getPlatform();

    private final FusionPaper fusion = (FusionPaper) this.platform.getFusion();

    private final StorageHolder holder = this.platform.getHolder();

    private final UUID uuid;

    public SimplePlaceholder(@NonNull final UUID uuid) {
        this.uuid = uuid;
    }

    @Override
    public @NonNull Optional<String> get(@NonNull final String placeholder) {
        final String[] index = placeholder.split("_");

        if (index.length == 0) {
            return Optional.empty();
        }

        final String reference = index[0];

        if (index.length >= 2) {
            final String id = index[1];

            if (placeholder.equalsIgnoreCase("%s_%s_cooldown".formatted(reference, id))) {
                final GKitz kit = this.crazyManager.getGKitFromName(index[1]);

                if (kit == null) {
                    return Optional.empty();
                }

                final GkitCoolDown cooldown = this.holder.getKitCooldown(this.uuid, kit);

                return Optional.of(this.fusion.replacePlaceholders("%day%d %hour%h %minute%m %second%s", cooldown.getDisplay()));
            }

            return Optional.empty();
        }

        this.fusion.log(true, Level.error, "<red>Placeholder: %s is invalid!", placeholder);

        return Optional.empty();
    }
}