package io.github.mifitness.bandspoof;
import org.junit.Test;
import static org.junit.Assert.*;
public class ModelCatalogTest {
    @Test public void retainsOfficialWatchfaceRowsAndAdmitsExplicitCatalogOnlyRows() {
        assertTrue(ModelCatalog.validCapability(true,null));
        assertTrue(ModelCatalog.validCapability(true,false));
        assertTrue(ModelCatalog.validCapability(null,true));
        assertTrue(ModelCatalog.validCapability(false,true));
        assertFalse(ModelCatalog.validCapability(false,null));
        assertFalse(ModelCatalog.validCapability(null,null));
        assertFalse(ModelCatalog.validCapability(false,false));
    }
    @Test public void doesNotCoerceStringsNumbersOrArbitraryObjectsToCapabilities() {
        for(Object bad:new Object[]{"true","false",1,0,new Object()}) {
            assertFalse(ModelCatalog.validCapability(bad,true));
            assertFalse(ModelCatalog.validCapability(true,bad));
        }
    }
    @Test public void entryRetainsCapabilityForSelectionDisclosure() {
        assertTrue(new ModelCatalog.Entry("official.model","label","family").watchfaceConfirmed);
        assertFalse(new ModelCatalog.Entry("catalog.model","label","family",false).watchfaceConfirmed);
    }
}
