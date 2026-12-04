package pt.vclubroom.shared.merge;

import java.util.List;
import java.util.UUID;

/**
 * E37-S04: each module moves one person's rows from a merged-in account to the account that stays. Every step runs
 * in the caller's transaction; the dry run is the same code, rolled back. Conflicts (rows the account that stays
 * already has) follow the module's own rules, never an error.
 */
public interface AccountMergeStep {

    /** Moves everything from {@code from} to {@code into}; returns what moved, for the summary. */
    List<MergeCount> merge(UUID from, UUID into);
}
