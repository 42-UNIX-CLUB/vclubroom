package pt.vclubroom.shared.merge;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The plain moves most modules need (E37-S04). Table and column names come from the modules' own code, never from
 * input.
 */
public final class MergeSql {

    private final JdbcTemplate jdbc;
    private final UUID from;
    private final UUID into;

    public MergeSql(JdbcTemplate jdbc, UUID from, UUID into) {
        this.jdbc = jdbc;
        this.from = from;
        this.into = into;
    }

    /** Re-points a column with no uniqueness on it. */
    public int move(String table, String column) {
        return jdbc.update("update " + table + " set " + column + " = ? where " + column + " = ?", into, from);
    }

    /**
     * Re-points a column that is part of a unique key: rows the account that stays already has (same values in
     * {@code keyColumns}) are dropped first. {@code where}, if not null, limits both sides (a partial unique index).
     */
    public int moveDistinct(String table, String column, String where, String... keyColumns) {
        StringBuilder same = new StringBuilder();
        for (String k : keyColumns) {
            same.append(" and i.").append(k).append(" is not distinct from f.").append(k);
        }
        String limit = where == null ? "" : " and " + where.replace("{t}", "f");
        String limitInto = where == null ? "" : " and " + where.replace("{t}", "i");
        jdbc.update("delete from " + table + " f where f." + column + " = ?" + limit
            + " and exists (select 1 from " + table + " i where i." + column + " = ?" + limitInto + same + ")", from, into);
        return jdbc.update("update " + table + " f set " + column + " = ? where f." + column + " = ?" + limit, into, from);
    }

    /**
     * Re-points both ends of a one-way pair (follows, blocks, friend requests): a pair between the two accounts goes,
     * and so do duplicates of pairs the account that stays already has. Returns how many rows moved.
     */
    public int movePair(String table, String a, String b) {
        jdbc.update("delete from " + table + " where (" + a + " = ? and " + b + " = ?) or (" + a + " = ? and " + b + " = ?)", from, into, into, from);
        int moved = 0;
        for (String[] side : new String[][] {{a, b}, {b, a}}) {
            jdbc.update("delete from " + table + " f where f." + side[0] + " = ? and exists (select 1 from " + table
                + " i where i." + side[0] + " = ? and i." + side[1] + " = f." + side[1] + ")", from, into);
            moved += jdbc.update("update " + table + " set " + side[0] + " = ? where " + side[0] + " = ?", into, from);
        }
        return moved;
    }

    public UUID from() {
        return from;
    }

    public UUID into() {
        return into;
    }

    public JdbcTemplate jdbc() {
        return jdbc;
    }
}
