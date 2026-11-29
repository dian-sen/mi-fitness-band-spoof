package io.github.mifitness.bandspoof

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SettingsValuesTest {
    @Test fun enabledConfigurationRequiresTwoValidTokens() {
        assertEquals(SettingsIssue.SOURCE, SettingsValues(true, "", "miwear.watch.n67cn").issue())
        assertEquals(SettingsIssue.TARGET, SettingsValues(true, "miwear.watch.n67cn", "手环8").issue())
        assertNull(SettingsValues(true, "band8", "band8").issue())
        assertNull(SettingsValues(true, "band8", "Band8").issue())
    }

    @Test fun sameModelIsDownloadOnlyInsteadOfAnError() {
        val values = SettingsValues(true, " band8 ", "band8\t").normalized()
        assertNull(values.issue())
        assertEquals(true, values.downloadOnly)
        assertEquals(false, values.copy(enabled = false).downloadOnly)
        assertEquals(false, values.copy(target = "band9").downloadOnly)
        assertEquals(false, SettingsValues(true, ".bad", ".bad").downloadOnly)
    }

    @Test fun disabledConfigurationAcceptsEmptyFields() {
        assertNull(SettingsValues(false, "", "").issue())
    }

    @Test fun saveNormalizationMatchesPreviousJavaTrim() {
        val values = SettingsValues(true, "\tmiwear.watch.n67cn  ", "  miwear.watch.m66\n").normalized()
        assertEquals(SettingsValues(true, "miwear.watch.n67cn", "miwear.watch.m66"), values)
        assertNull(values.issue())
        assertEquals(SettingsIssue.TARGET, values.copy(target = "\u00A0miwear.watch.m66").normalized().issue())
    }

    @Test fun catalogSearchMatchesNameRegionAndExactCodeWithoutReordering() {
        val domestic = ModelCatalog.Entry("miwear.watch.n67cn", "小米手环9 Pro（国行）", "小米手环 9 Pro")
        val global = ModelCatalog.Entry("miwear.watch.n67gl", "小米手环 9 Pro（国际版）", "小米手环 9 Pro")
        val entries = listOf(domestic, global)
        assertEquals(entries, filterModels(entries, "  "))
        assertEquals(entries, filterModels(entries, "手环9 PRO"))
        assertEquals(listOf(global), filterModels(entries, "pro　国际版"))
        assertEquals(listOf(domestic), filterModels(entries, "MIWEAR.WATCH.N67CN"))
        assertEquals(emptyList<ModelCatalog.Entry>(), filterModels(entries, "10 陶瓷"))
    }
}
