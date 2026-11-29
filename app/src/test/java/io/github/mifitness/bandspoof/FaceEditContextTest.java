package io.github.mifitness.bandspoof;

import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

public final class FaceEditContextTest {
    @Test public void scopeEndsAfterNormalReturn() {
        FaceEditContext context = new FaceEditContext();
        assertFalse(context.active());
        try (FaceEditContext.Scope ignored = context.enter()) { assertTrue(context.active()); }
        assertFalse(context.active());
    }

    @Test public void scopeEndsAfterException() {
        FaceEditContext context = new FaceEditContext();
        assertThrows(IllegalArgumentException.class, () -> {
            try (FaceEditContext.Scope ignored = context.enter()) { throw new IllegalArgumentException(); }
        });
        assertFalse(context.active());
    }

    @Test public void nestedScopesRemainActiveUntilOuterReturn() {
        FaceEditContext context = new FaceEditContext();
        try (FaceEditContext.Scope outer = context.enter()) {
            try (FaceEditContext.Scope inner = context.enter()) { assertTrue(context.active()); }
            assertTrue(context.active());
        }
        assertFalse(context.active());
    }

    @Test public void anotherThreadDoesNotInheritFaceEditing() throws Exception {
        FaceEditContext context = new FaceEditContext();
        AtomicBoolean otherActive = new AtomicBoolean(true);
        try (FaceEditContext.Scope ignored = context.enter()) {
            Thread other = new Thread(() -> otherActive.set(context.active()));
            other.start();
            other.join();
            assertFalse(otherActive.get());
            assertTrue(context.active());
        }
    }

    @Test public void wrongCloseOrderDoesNotLoseActiveProtection() {
        FaceEditContext context = new FaceEditContext();
        FaceEditContext.Scope outer = context.enter();
        FaceEditContext.Scope inner = context.enter();
        assertThrows(IllegalStateException.class, outer::close);
        assertTrue(context.active());
        inner.close();
        outer.close();
        outer.close();
        assertFalse(context.active());
    }

    @Test public void genericGalleryFilesAreNotBlockedOutsideFaceEdit() {
        assertTrue(WatchFaceTransferPolicy.blocksFile(1, 0, false));
        assertFalse(WatchFaceTransferPolicy.blocksFile(3, 0, false));
        assertFalse(WatchFaceTransferPolicy.blocksFile(3, 5, false));
        assertTrue(WatchFaceTransferPolicy.blocksFile(3, 0, true));
        assertTrue(WatchFaceTransferPolicy.blocksFile(3, 5, true));
        assertFalse(WatchFaceTransferPolicy.blocksFile(3, 1, true));
        assertFalse(WatchFaceTransferPolicy.blocksFile(2, 0, true));
    }
}
