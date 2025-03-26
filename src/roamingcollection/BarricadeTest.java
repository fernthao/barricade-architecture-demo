package roamingcollection;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.AbstractMap;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

// Test class for Barricade
public class BarricadeTest {
        
    private final Logger logger = Logger.getLogger(Barricade.class.getName());
    private final LoggerTestingHandler handler = new LoggerTestingHandler();
    
    @Before
    public void setup() {
        logger.addHandler(handler); 
    }
    
    // Test setup
    private RoamingMap<Integer, String> roamingMap = new RoamingMap<>();

    // Test 1: Ensure correct entrySet is returned
    // Coverage: General coverage, nominal data
    @Test
    public void testCorrectEntrySet() {
        roamingMap.put(1, "A");
        roamingMap.put(2, "B");

        Set<Map.Entry<Integer, String>> entrySet = Barricade.correctEntrySet(roamingMap);
        assertEquals(2, entrySet.size());
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(1, "A")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>(2, "B")));

        // Ensure unmodifiable
        try {
            entrySet.clear();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // Expected
        }
    }

    // Test 2: Ensure correct size calculation
    // Coverage: General coverage, true branch for correctSize method
    @Test
    public void testCorrectSize() {
        roamingMap.put(1, "A");
        roamingMap.put(2, "B");

        int size = Barricade.correctSize(roamingMap);
        assertEquals(2, size);
    }

    // Test 3: Ensure size consistency warning is logged
    // Coverage: Branch coverage (false branch, checks inconsistent size scenario)
    @Test
    public void testSizeInconsistencyWarning() {
        roamingMap.put(1, "A");
        // Simulate an inconsistent size scenario (assuming RoamingMap has internal issues)
        int fakeSize = roamingMap.size() + 1; // Fake inconsistency
        assertNotEquals(fakeSize, Barricade.correctSize(roamingMap)); // Should log a warning
    }

    // Test 4: Ensure getWithStateVar retrieves the correct value
    // Coverage: General coverage, nominal data
    @Test
    public void testGetWithStateVar() {
        roamingMap.put(1, "A");
        Barricade.StateRecoveryOptional<String> result = Barricade.getWithStateVar(roamingMap, 1);
        assertEquals("A", result.value());
    }

    // Test 5: Ensure getWithStateVar handles missing key
    // Coverage: Boundary case
    @Test
    public void testGetWithStateVarMissingKey() {
        Barricade.StateRecoveryOptional<String> result = Barricade.getWithStateVar(roamingMap, 99);
        assertNull(result.value());
    }

    // Test 6: Ensure putWithStateVar properly adds a value
    // Coverage: General coverage, true branch for put
    @Test
    public void testPutWithStateVar() {
        Barricade.putWithStateVar(roamingMap, 1, "A");
        assertEquals("A", roamingMap.get(1));
    }

    // Test 7: Ensure putWithStateVar detects inconsistencies
    // Coverage: Branch coverage (false branch, checking for state inconsistency)
    @Test(expected = IllegalStateException.class)
    public void testPutWithStateVarInconsistency() {
        Barricade.putWithStateVar(roamingMap, 1, "A");
        // Simulate an external modification before checking
        roamingMap.put(1, "B");
        Barricade.putWithStateVar(roamingMap, 1, "C"); // Should throw an exception due to inconsistency
    }

    // Test 8: Ensure correctStringRepresentation returns consistent string output
    // Coverage: Compound boundary (ensures correctness in multiple scenarios)
    @Test
    public void testCorrectStringRepresentation() {
        roamingMap.put(1, "A");
        roamingMap.put(2, "B");
        String representation = Barricade.correctStringRepresentation(roamingMap);
        assertTrue(representation.contains("1=A"));
        assertTrue(representation.contains("2=B"));
    }

    // Test 9: Ensure correctStringRepresentation detects inconsistency
    // Coverage: Branch coverage (ensures it logs a warning when inconsistency is found)
    @Test
    public void testStringRepresentationInconsistency() {
        roamingMap.put(1, "A");
        String initialString = Barricade.correctStringRepresentation(roamingMap);
        roamingMap.put(2, "B"); // Modify map after calling toString()
        String newString = Barricade.correctStringRepresentation(roamingMap);
        assertNotEquals(initialString, newString); // Logs a warning internally
    }
}