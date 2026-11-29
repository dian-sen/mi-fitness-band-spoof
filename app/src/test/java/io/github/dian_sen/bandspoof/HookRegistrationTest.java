package io.github.dian_sen.bandspoof;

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
    @Test public void exactlyEighteenAreRequiredBeforeProtectionCommit() {
        for (int count = 0; count <= 19; count++) {
            final int registrations = count;
            List<Integer> removed = new ArrayList<>();
            try (HookRegistration registration = new HookRegistration()) {
                for (int i = 0; i < registrations; i++) {
                    final int index = i;
                    registration.add(() -> removed.add(index));
                }
                if (count == 18) registration.commit(NativeGuardContract.REGISTRATIONS);
                else assertThrows(IllegalStateException.class,
                        () -> registration.commit(NativeGuardContract.REGISTRATIONS));
            }
            assertEquals(count == 18 ? 0 : count, removed.size());
            for (int i = 0; i < removed.size(); i++)
                assertEquals(count - i - 1, (int) removed.get(i));
        }
    }
}

