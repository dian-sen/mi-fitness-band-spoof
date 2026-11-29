package io.github.mifitness.bandspoof;

import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

public final class HookRegistrationTest {
    @Test public void incompleteGuardIsRolledBackInReverseOrder() {
        List<Integer> removed = new ArrayList<>();
        try (HookRegistration registration = new HookRegistration()) {
            registration.add(() -> removed.add(1));
            registration.add(() -> removed.add(2));
        }
        assertEquals(Arrays.asList(2, 1), removed);
    }

    @Test public void committedGuardRemainsInstalled() {
        List<Integer> removed = new ArrayList<>();
        try (HookRegistration registration = new HookRegistration()) {
            registration.add(() -> removed.add(1));
            registration.commit();
        }
        assertTrue(removed.isEmpty());
    }

    @Test public void rollbackFailureDoesNotSkipOtherGuards() {
        List<Integer> removed = new ArrayList<>();
        try (HookRegistration registration = new HookRegistration()) {
            registration.add(() -> removed.add(1));
            registration.add(() -> { throw new IllegalStateException("unhook failed"); });
            registration.add(() -> removed.add(3));
        }
        assertEquals(Arrays.asList(3, 1), removed);
    }

    @Test public void closingTwiceDoesNotUnhookTwice() {
        List<Integer> removed = new ArrayList<>();
        HookRegistration registration = new HookRegistration();
        registration.add(() -> removed.add(1));
        registration.close();
        registration.close();
        assertEquals(Arrays.asList(1), removed);
        assertThrows(IllegalStateException.class, registration::commit);
        assertThrows(IllegalStateException.class, () -> registration.add(() -> {}));
    }
}
