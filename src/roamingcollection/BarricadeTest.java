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

    // Test getWithStateVar
    // Test 1: Ensure getWithStateVar retrieves the correct value
    // Coverage: General coverage, nominal data
    @Test
    public void testGetWithStateVar() {
        roamingMap.put(1, "A");
        Barricade.StateRecoveryOptional<String> result = Barricade.getWithStateVar(roamingMap, 1);
        assertEquals("A", result.value());
    }

    // Test 2: Ensure getWithStateVar handles missing key
    // Coverage: Branch coverage, false branch
    @Test
    public void testGetWithStateVarMissingKey() {
        Barricade.StateRecoveryOptional<String> result = Barricade.getWithStateVar(roamingMap, 99);
        assertNull(result.value());
    }

    @Test(expected = NullPointerException.class)
    public void testGetWithStateVarNullMap() {
        Barricade.getWithStateVar(null, 1);
    }

    @Test(expected = NullPointerException.class)
    public void testGetWithStateVarNullKey() {
        Barricade.getWithStateVar(roamingMap, null);
    }

    @Test(expected = RuntimeException.class)
    public void testGetWithStateVarModifiedEntrySet() {
        // Create a mock RoamingMap that modifies its entry set when get is called
        RoamingMap<Integer, String> badMap = new RoamingMap<>() {
            @Override
            public String get(Integer key) {
                this.put(key, "modified"); // This will change the entry set
                return super.get(key);
            }
        };
        badMap.put(1, "A");
        Barricade.getWithStateVar(badMap, 1);
    }

    @Test
    public void testGetWithStateVarValueMismatch() {
        // Create a mock RoamingMap that returns wrong value
        RoamingMap<Integer, String> badMap = new RoamingMap<>() {
            @Override
            public String get(Integer key) {
                return "wrong";
            }
        };
        badMap.put(1, "A");
        Barricade.StateRecoveryOptional<String> result = Barricade.getWithStateVar(badMap, 1);
        assertEquals("A", result.value()); // Should use correct value
    }

    // Test correctSize

    @Test(expected = NullPointerException.class)
    public void testCorrectSizeNullMap() {
        Barricade.correctSize(null);
    }

    @Test(expected = RuntimeException.class)
    public void testCorrectSizeModifiedEntrySet() {
        // Create a mock RoamingMap that modifies its entry set when size is called
        RoamingMap<Integer, String> badMap = new RoamingMap<>() {
            @Override
            public int size() {
                this.put(1, "modified"); // This will change the entry set
                return super.size();
            }
        };
        Barricade.correctSize(badMap);
    }
    // Test 3: Ensure correct size calculation
    // Coverage: General coverage, true branch for correctSize method
    @Test
    public void testCorrectSize() {
        roamingMap.put(1, "A");
        roamingMap.put(2, "B");

        int size = Barricade.correctSize(roamingMap);
        assertEquals(2, size);
    }

    // Test putWithStateVar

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

    @Test(expected = NullPointerException.class)
    public void testPutWithStateVarNullMap() {
        Barricade.putWithStateVar(null, 1, "A");
    }

    @Test(expected = NullPointerException.class)
    public void testPutWithStateVarNullKey() {
        Barricade.putWithStateVar(roamingMap, null, "A");
    }

    @Test(expected = NullPointerException.class)
    public void testPutWithStateVarNullValue() {
        Barricade.putWithStateVar(roamingMap, 1, null);
    }

    @Test(expected = RuntimeException.class)
    public void testPutWithStateVarIncorrectBehavior() {
        // Create a mock RoamingMap that doesn't match TreeMap behavior
        RoamingMap<Integer, String> badMap = new RoamingMap<>() {
            @Override
            public String put(Integer key, String value) {
                super.put(key, "wrong");
                return "wrong";
            }
        };
        Barricade.putWithStateVar(badMap, 1, "A");
    }
    // Test correctEntrySet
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

    @Test(expected = NullPointerException.class)
    public void testCorrectKeySetNullMap() {
        Barricade.correctKeySet(null);
    }

    // Test correctStringRepresentation
    // Test 8: Ensure correctStringRepresentation returns consistent string output
    // Coverage: Branch coverage 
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

    @Test(expected = NullPointerException.class)
    public void testCorrectStringRepresentationNullMap() {
        Barricade.correctStringRepresentation(null);
    }

    @Test(expected = RuntimeException.class)
    public void testCorrectStringRepresentationModifiedEntrySet() {
        // Create a mock RoamingMap that modifies its entry set when toString is called
        RoamingMap<Integer, String> badMap = new RoamingMap<>() {
            @Override
            public String toString() {
                this.put(1, "modified"); // This will change the entry set
                return super.toString();
            }
        };
        Barricade.correctStringRepresentation(badMap);
    }
}