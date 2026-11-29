package io.github.mifitness.bandspoof;

/** The verified watch-face transport codes; no generic BLE or firmware suppression. */
final class WatchFaceTransferPolicy {
    private WatchFaceTransferPolicy() {}

    static boolean blocksFile(int type, int subtype) {
        return blocksFile(type, subtype, false);
    }

    static boolean blocksFile(int type, int subtype, boolean faceEditing) {
        return (type == 1 && subtype == 0)
                || (faceEditing && type == 3 && (subtype == 0 || subtype == 5));
    }

    static boolean blocksPacket(int type, int id) {
        return type == 4 && id == 4;
    }
}
