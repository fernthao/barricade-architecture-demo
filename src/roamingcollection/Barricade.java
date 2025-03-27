package roamingcollection;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Barricade {

    record StateRecoveryOptional<V>(V value, Exception exception) {}

    private static final Logger logger = Logger.getLogger(Barricade.class.getName());

    // Check the get method
    final static <K extends Comparable<K>, V> StateRecoveryOptional<V> getWithStateVar(RoamingMap<K, V> roamingMap, K key) {
        // Validate inputs
        Objects.requireNonNull(roamingMap);
        Objects.requireNonNull(key);

        //  Copy roamingMap to a TreeMap
        Map<K, V> copy = new TreeMap<>();
        copy.putAll(roamingMap);

        // Extract a Set of key-value pairs from the TreeMap (before using get method)
        Set<Map.Entry<K, V>> entrySetBefore = copy.entrySet();

        // Find a value the TreeMap entry set that matches the key we want to get
        V prevValue = entrySetBefore.stream().filter(entry -> Objects.equals(entry.getKey(), key)).map(Map.Entry::getValue).findFirst().orElse(null);
        
        // Use the roamingMap get method
        V value = roamingMap.get(key);

        // If not found, return null
        if (prevValue == value && value == null) {
            return new StateRecoveryOptional<>(null, null);
        }

        // Extract a Set of key-value pairs from the roamingMap (after using get method)
        Set<Map.Entry<K, V>> entrySetAfter = correctEntrySet(roamingMap);

        // Check if entry set is modified by the get method. It is not supposed to.
        if (!Objects.equals(entrySetBefore, entrySetAfter)) {
            logger.log(Level.WARNING, "get method of RoamingMap operated incorrectly; correct value was used instead");
            return new StateRecoveryOptional<>(prevValue, null);
        }

        // Check if get gets the same value as TreeMap
        if (!Objects.equals(prevValue, value)) {
            logger.log(Level.WARNING, "get method of RoamingMap returned incorrect value; correct value was used instead");
            return new StateRecoveryOptional<>(prevValue, null);
        }

        return new StateRecoveryOptional<>(value, null);
    }

    // Check the size method 
    final static <K extends Comparable<K>, V> int correctSize(RoamingMap<K, V> roamingMap) {
        Objects.requireNonNull(roamingMap);

        // Deep copy of entries before any operations
        Set<Map.Entry<K, V>> entrySetBefore = new HashSet<>(correctEntrySet(roamingMap));

        int prevSize = entrySetBefore.size();

        // Use the roamingMap size method
        int size = roamingMap.size();

        // Set of entries in roamingMap after using size method
        Set<Map.Entry<K, V>> entrySetAfter = correctEntrySet(roamingMap);

        // Size method should not modify the map's entries
        if (!Objects.equals(entrySetBefore, entrySetAfter)) {
            throw new RuntimeException("size method of RoamingMap operated incorrectly");
        }

        // roamingMap size() method should return the same thing as NavigableMap size()
        if (size != prevSize) {
            logger.log(Level.WARNING, "size method of RoamingMap returned incorrect value; correct value was used instead");
            return prevSize;
        }
        return size;
    }

    // Check the put method
    final static <K extends Comparable<K>, V> StateRecoveryOptional<V> putWithStateVar(RoamingMap<K, V> roamingMap, K key, V value) {
        Objects.requireNonNull(roamingMap);
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);

        Map<K, V> copy = new TreeMap<>();
        copy.putAll(roamingMap);

        // Use the TreeMap put method
        copy.put(key, value);

        // Set of entries in the treeMap (after TreeMap put())
        Set<Map.Entry<K, V>> prevRoamingSet = copy.entrySet();

        // Use the roamingMap put method, return last value associated with the key
        V lastValue = roamingMap.put(key, value);

        // Value of the key that just got put in the Map
        V updatedValue = getWithStateVar(roamingMap, key).value();

        // Set of entries in the new roamingMap (after RoamingMap put())
        Set<Map.Entry<K, V>> newRoamingSet = correctEntrySet(roamingMap);

        // check that the value that got put is the same as input value, check that the entry set is affected the same way as the TreeMap put one
        if (Objects.equals(updatedValue, value) && Objects.equals(prevRoamingSet, newRoamingSet)) {
            return new StateRecoveryOptional<>(lastValue, null);
        } else {
            logger.log(Level.INFO, updatedValue.toString());
            logger.log(Level.INFO, value.toString());
            logger.log(Level.INFO, prevRoamingSet.toString());
            logger.log(Level.INFO, newRoamingSet.toString());
            throw new RuntimeException("put method of RoamingMap operated incorrectly");
        }
    }

    // Returns an unmodifiable Set of keys from the given RoamingMap
    final static <K extends Comparable<K>, V> Set<K> correctKeySet(RoamingMap<K, V> roamingMap) {
        return Collections.unmodifiableMap(Objects.requireNonNull(roamingMap)).keySet();
    }

    // Returns an unmodifiable Set of key-value pairs from the given RoamingMap
    final static <K extends Comparable<K>, V> Set<Map.Entry<K, V>> correctEntrySet(RoamingMap<K, V> roamingMap) {
        return Collections.unmodifiableMap(Objects.requireNonNull(roamingMap)).entrySet();
    }

    // Check toString method
    final static <K extends Comparable<K>, V> String correctStringRepresentation(RoamingMap<K, V> roamingMap) {
        Objects.requireNonNull(roamingMap);

        // Make a TreeMap copy 
        Map<K, V> copy = new TreeMap<>();
        copy.putAll(roamingMap);
        String prevRepresentation = copy.toString();

        // Entry set before roamingMap toString()
        Set<Map.Entry<K, V>> roamingSetBefore = copy.entrySet();

        // Use roamingMap toString()
        String representation = roamingMap.toString();

        // Entry set after roamingMap toString()
        Set<Map.Entry<K, V>> roamingSetAfter = correctEntrySet(roamingMap);

        // Check that entry set is not affected
        if (!Objects.equals(roamingSetBefore, roamingSetAfter)) {
            throw new RuntimeException("toString method of RoamingMap operated incorrectly");
        }

        // Check that string representation is same as the TreeMap one
        if (!Objects.equals(prevRepresentation, representation)) {
            logger.log(Level.WARNING, "toString method of RoamingMap returned incorrect value; correct value was used instead");
            return prevRepresentation;
        }
        return representation;
    }
}
