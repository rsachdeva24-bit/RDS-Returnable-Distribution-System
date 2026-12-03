package com.returnableassets.repository;

import java.time.Instant;

/**
 * Read-only projection of an inventory ledger row used by the movement-history API.
 * Keeping this separate from the JPA entity prevents the JDBC endpoint from exposing
 * entity associations or becoming another source of inventory calculations.
 */
public record InventoryMovementHistory(
        Long id,
        Long assetId,
        String movementType,
        int quantity,
        String relatedReference,
        String reason,
        Instant timestamp) {
}
