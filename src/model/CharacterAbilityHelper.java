package model;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Utility helpers shared by multiple character implementations.
 */
final class CharacterAbilityHelper {

    private CharacterAbilityHelper() {
    }

    static RegionType requireRegion(CharacterAbilityContext context,
                                    Predicate<RegionType> filter,
                                    String errorMessage) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(filter, "filter");
        Objects.requireNonNull(errorMessage, "errorMessage");
        Optional<RegionType> requested = context.getRequestedRegionChoice()
                .filter(filter)
                .filter(region -> hasTiles(context, region));
        if (requested.isPresent()) {
            return requested.get();
        }
        return context.getRegionSummaries().stream()
                .filter(summary -> summary.availableTiles() > 0)
                .map(CharacterAbilityContext.RegionSummary::region)
                .filter(filter)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(errorMessage));
    }

    private static boolean hasTiles(CharacterAbilityContext context, RegionType region) {
        return context.getRegionSummaries().stream()
                .filter(summary -> summary.region() == region)
                .anyMatch(summary -> summary.availableTiles() > 0);
    }
}
