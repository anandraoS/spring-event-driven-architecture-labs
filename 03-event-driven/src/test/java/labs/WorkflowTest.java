package labs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.jdbc.core.JdbcTemplate;
import static org.mockito.Mockito.*;

class WorkflowTest {
    @Test
    void inventoryFailureEmitsNoResultAndDoesNotAffectAnotherRole() throws Exception {
        var db = mock(JdbcTemplate.class);
        var outbox = mock(Outbox.class);
        var failure = Message.create("id", Message.Kind.PLACED, "inventory", 0);
        assertThrows(IllegalStateException.class, () -> new Workflow("inventory", db, outbox).handle(failure));
        verifyNoInteractions(db, outbox);
        when(db.update(anyString(), eq("id"), eq("inventory"))).thenReturn(1);
        new Workflow("notifications", db, outbox).handle(failure);
        verify(outbox).enqueue(eq("id"), argThat((Message event) ->
                event.kind() == Message.Kind.NOTIFICATION_HANDLED));
    }
}
