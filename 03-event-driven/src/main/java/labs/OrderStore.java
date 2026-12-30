package labs;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class OrderStore {
    private final JdbcTemplate db;

    OrderStore(JdbcTemplate db) {
        this.db = db;
    }

    boolean open(String id, String status, String failure) {
        return db.update("""
                insert into orders(id,status,failure) values (?,?,?) on conflict (id) do nothing
                """, id, status, failure) == 1;
    }

    boolean accept(Message message) {
        return db.update("insert into inbox(event_id) values (?) on conflict do nothing", message.eventId()) == 1;
    }

    void save(String id, State state) {
        db.update("""
                update orders set status=?,reserved=?,paid=? where id=?
                """, state.status(), state.reserved(), state.paid(), id);
    }

    State find(String id) {
        return db.query("select status,reserved,paid from orders where id=?", (rs, row) ->
                new State(rs.getString(1), rs.getBoolean(2), rs.getBoolean(3)), id)
                .stream().findFirst().orElse(new State("UNKNOWN", false, false));
    }

    record State(String status, boolean reserved, boolean paid) {}
}
