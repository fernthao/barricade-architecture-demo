package roamingcollection;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Function;

public class MatrixMapTest {

    // Test data
    private final Integer[][] TEST_MATRIX = {
        {1, 2, 3},
        {4, 5, 6},
        {7, 8, 9}
    };
    
    private final Function<Indexes, Integer> TEST_MAPPER = indexes -> 
        indexes.row() * 10 + indexes.column();

    // Test cases for InvalidLengthException
    @Test
    public void invalidLengthException_shouldStoreCauseAndLength() {
        MatrixMap.InvalidLengthException exception = 
            new MatrixMap.InvalidLengthException(MatrixMap.InvalidLengthException.Cause.ROW, -1);
        
        assertEquals(MatrixMap.InvalidLengthException.Cause.ROW, exception.getTheCause());
        assertEquals(-1, exception.getTheLength());
    }

    @Test
    public void requireNonEmpty_shouldReturnLengthWhenPositive() {
        int result = MatrixMap.InvalidLengthException.requireNonEmpty(
            MatrixMap.InvalidLengthException.Cause.ROW, 5);
        assertEquals(5, result);
    }

    @Test
    public void requireNonEmpty_shouldThrowWhenLengthZero() {
        assertThrows(IllegalArgumentException.class, () -> 
            MatrixMap.InvalidLengthException.requireNonEmpty(
                MatrixMap.InvalidLengthException.Cause.COLUMN, 0));
    }

    @Test
    public void requireNonEmpty_shouldThrowWhenLengthNegative() {
        assertThrows(IllegalArgumentException.class, () -> 
            MatrixMap.InvalidLengthException.requireNonEmpty(
                MatrixMap.InvalidLengthException.Cause.ROW, -5));
    }

    // Test cases for instance(int, int, Function)
    @Test
    public void instance_withRowsColumns_shouldCreateCorrectMatrix() {
        MatrixMap<Integer> matrix = MatrixMap.instance(2, 3, TEST_MAPPER);
        
        assertEquals(Integer.valueOf(11), matrix.value(1, 1));
        assertEquals(Integer.valueOf(12), matrix.value(1, 2));
    }

    @Test
    public void instance_withRowsColumns_shouldThrowOnInvalidRows() {
        assertThrows(IllegalArgumentException.class, () -> 
            MatrixMap.instance(0, 3, TEST_MAPPER));
    }

    @Test
    public void instance_withRowsColumns_shouldThrowOnInvalidColumns() {
        assertThrows(IllegalArgumentException.class, () -> 
            MatrixMap.instance(2, -1, TEST_MAPPER));
    }

    @Test
    public void instance_withRowsColumns_shouldThrowOnNullMapper() {
        assertThrows(NullPointerException.class, () -> 
            MatrixMap.instance(2, 3, null));
    }

    // Test cases for instance(Indexes, Function)
    @Test
    public void instance_withIndexes_shouldCreateCorrectMatrix() {
        MatrixMap<Integer> matrix = MatrixMap.instance(new Indexes(2, 3), TEST_MAPPER);
        
        // assertEquals(2, matrix.size().row());
        // assertEquals(3, matrix.size().column());
        assertEquals(Integer.valueOf(11), matrix.value(1, 1));
    }

    @Test
    public void instance_withIndexes_shouldThrowOnNullSize() {
        assertThrows(NullPointerException.class, () -> 
            MatrixMap.instance(null, TEST_MAPPER));
    }

    @Test
    public void instance_withIndexes_shouldThrowOnNullMapper() {
        assertThrows(NullPointerException.class, () -> 
            MatrixMap.instance(new Indexes(2, 3), null));
    }

    // Test cases for constant()
    @Test
    public void constant_shouldCreateMatrixWithConstantValue() {
        MatrixMap<String> matrix = MatrixMap.constant(3, "test");
        
        assertEquals(3, matrix.size().row());
        assertEquals(3, matrix.size().column());
        assertEquals("test", matrix.value(0, 0));
        assertEquals("test", matrix.value(2, 2));
    }

    @Test
    public void constant_shouldThrowOnInvalidSize() {
        assertThrows(IllegalArgumentException.class, () -> 
            MatrixMap.constant(0, "test"));
    }

    @Test
    public void constant_shouldThrowOnNullValue() {
        assertThrows(NullPointerException.class, () -> 
            MatrixMap.constant(3, null));
    }

    // Test cases for identity()
    @Test
    public void identity_shouldCreateIdentityMatrix() {
        MatrixMap<Integer> matrix = MatrixMap.identity(3, 0, 1);
        
        assertEquals(3, matrix.size().row());
        assertEquals(3, matrix.size().column());
        assertEquals(Integer.valueOf(1), matrix.value(0, 0));
        assertEquals(Integer.valueOf(0), matrix.value(0, 1));
        assertEquals(Integer.valueOf(1), matrix.value(2, 2));
    }

    @Test
    public void identity_shouldThrowOnInvalidSize() {
        assertThrows(IllegalArgumentException.class, () -> 
            MatrixMap.identity(-1, 0, 1));
    }

    @Test
    public void identity_shouldThrowOnNullZero() {
        assertThrows(NullPointerException.class, () -> 
            MatrixMap.identity(3, null, 1));
    }

    @Test
    public void identity_shouldThrowOnNullIdentity() {
        assertThrows(NullPointerException.class, () -> 
            MatrixMap.identity(3, 0, null));
    }

    // Test cases for from()
    @Test
    public void from_shouldCreateMatrixFromArray() {
        MatrixMap<Integer> matrix = MatrixMap.from(TEST_MATRIX);
        
        assertEquals(3, matrix.size().row());
        assertEquals(3, matrix.size().column());
        assertEquals(Integer.valueOf(1), matrix.value(0, 0));
        assertEquals(Integer.valueOf(5), matrix.value(1, 1));
        assertEquals(Integer.valueOf(9), matrix.value(2, 2));
    }

    @Test
    public void from_shouldThrowOnNullMatrix() {
        assertThrows(NullPointerException.class, () -> 
            MatrixMap.from(null));
    }

    @Test
    public void from_shouldThrowOnEmptyMatrix() {
        Integer[][] emptyMatrix = {};
        assertThrows(IllegalArgumentException.class, () -> 
            MatrixMap.from(emptyMatrix));
    }

    @Test
    public void from_shouldThrowOnEmptyRows() {
        Integer[][] invalidMatrix = {{}, {}, {}};
        assertThrows(IllegalArgumentException.class, () -> 
            MatrixMap.from(invalidMatrix));
    }

    // Test cases for size()
    @Test
    public void size_shouldReturnCorrectDimensions() {
        MatrixMap<Integer> matrix = MatrixMap.from(TEST_MATRIX);
        Indexes size = matrix.size();
        
        assertEquals(3, size.row());
        assertEquals(3, size.column());
    }
 
     // Test for single element matrix
     @Test
     public void size_shouldReturnOneForSingleElementMatrix() {
         Integer[][] singleElementMatrix = {{1}};
         MatrixMap<Integer> matrix = MatrixMap.from(singleElementMatrix);
         
         Indexes size = matrix.size();
         
         assertEquals(1, size.row());
         assertEquals(1, size.column());
     }

    // Test cases for value()
    @Test
    public void value_withIndexes_shouldReturnCorrectValue() {
        MatrixMap<Integer> matrix = MatrixMap.from(TEST_MATRIX);
        
        assertEquals(Integer.valueOf(5), matrix.value(new Indexes(1, 1)));
    }

    @Test
    public void value_withIndexes_shouldThrowOnNullIndexes() {
        MatrixMap<Integer> matrix = MatrixMap.from(TEST_MATRIX);
        
        assertThrows(NullPointerException.class, () -> 
            matrix.value(null));
    }

    @Test
    public void value_withRowColumn_shouldReturnCorrectValue() {
        MatrixMap<Integer> matrix = MatrixMap.from(TEST_MATRIX);
        
        assertEquals(Integer.valueOf(5), matrix.value(1, 1));
    }

    // Test cases for toString()
    @Test
    public void toString_shouldReturnStringRepresentation() {
        MatrixMap<Integer> matrix = MatrixMap.from(TEST_MATRIX);
        String result = matrix.toString();
        
        assertTrue(result.contains("1"));
        assertTrue(result.contains("5"));
        assertTrue(result.contains("9"));
    }

    // Test buildMatrix

    // Helper function to create simple index-to-value mapping
    private static final Function<Indexes, String> SIMPLE_MAPPER = indexes -> 
        "Value_" + indexes.row() + "_" + indexes.column();
    
    // Test normal matrix construction
    @Test
    public void testBuildMatrixNormalCase() {
        RoamingMap<Indexes, String> matrix = MatrixMap.Tester.buildMatrixPublic(3, 4, SIMPLE_MAPPER);
        
        assertEquals(12, matrix.size()); // 3x4 matrix
        assertEquals("Value_0_0", matrix.get(new Indexes(0, 0)));
        assertEquals("Value_2_3", matrix.get(new Indexes(2, 3)));
    }
    
    // Test with minimum valid dimensions (1x1)
    @Test
    public void testBuildMatrixMinDimensions() {
        RoamingMap<Indexes, String> matrix = MatrixMap.Tester.buildMatrixPublic(1, 1, indexes -> "Single");
        
        assertEquals(1, matrix.size());
        assertEquals("Single", matrix.get(new Indexes(0, 0)));
    }
    
    // Test with non-square matrix
    @Test
    public void testBuildMatrixNonSquare() {
        RoamingMap<Indexes, Integer> matrix = MatrixMap.Tester.buildMatrixPublic(2, 5, 
            indexes -> indexes.row() * 10 + indexes.column());
        
        assertEquals(10, matrix.size()); // 2x5 matrix
        assertEquals(Integer.valueOf(0), matrix.get(new Indexes(0, 0)));
        assertEquals(Integer.valueOf(14), matrix.get(new Indexes(1, 4)));
    }
    
    // Test with zero rows (should throw exception)
    @Test(expected = IllegalArgumentException.class)
    public void testBuildMatrixZeroRows() {
        MatrixMap.Tester.buildMatrixPublic(0, 5, SIMPLE_MAPPER);
    }
    
    // Test with zero columns (should throw exception)
    @Test(expected = IllegalArgumentException.class)
    public void testBuildMatrixZeroColumns() {
        MatrixMap.Tester.buildMatrixPublic(5, 0, SIMPLE_MAPPER);
    }
    
    // Test with negative rows (should throw exception)
    @Test(expected = IllegalArgumentException.class)
    public void testBuildMatrixNegativeRows() {
        MatrixMap.Tester.buildMatrixPublic(-2, 5, SIMPLE_MAPPER);
    }
    
    // Test with negative columns (should throw exception)
    @Test(expected = IllegalArgumentException.class)
    public void testBuildMatrixNegativeColumns() {
        MatrixMap.Tester.buildMatrixPublic(5, -3, SIMPLE_MAPPER);
    }
    
    // Test with null mapper (should throw exception)
    @Test(expected = NullPointerException.class)
    public void testBuildMatrixNullMapper() {
        MatrixMap.Tester.buildMatrixPublic(3, 3, null);
    }
    
    // // Test that all positions are filled correctly
    // @Test
    // public void testBuildMatrixAllPositionsFilled() {
    //     RoamingMap<Indexes, Boolean> matrix = MatrixMap.Tester.buildMatrixPublic(3, 3, 
    //         indexes -> true);
        
    //     for (int row = 0; row < 3; row++) {
    //         for (int col = 0; col < 3; col++) {
    //             assertTrue(matrix.containsKey(new Indexes(row, col)));
    //             assertTrue(matrix.get(new Indexes(row, col)));
    //         }
    //     }
    // }
    
    // Test that mapper is called for each index
    @Test
    public void testBuildMatrixMapperCalledForEachIndex() {
        final int[] callCount = {0};
        
        Function<Indexes, String> countingMapper = indexes -> {
            callCount[0]++;
            return "X";
        };
        
        MatrixMap.Tester.buildMatrixPublic(2, 2, countingMapper);
        assertEquals(4, callCount[0]); // Should be called 4 times for 2x2 matrix
    }
    
    // Test with complex value mapping
    @Test
    public void testBuildMatrixComplexMapping() {
        Function<Indexes, String> complexMapper = indexes -> {
            if (indexes.row() == indexes.column()) {
                return "Diagonal";
            } else if (indexes.row() < indexes.column()) {
                return "Upper";
            } else {
                return "Lower";
            }
        };
        
        RoamingMap<Indexes, String> matrix = MatrixMap.Tester.buildMatrixPublic(3, 3, complexMapper);
        
        assertEquals("Diagonal", matrix.get(new Indexes(0, 0)));
        assertEquals("Upper", matrix.get(new Indexes(0, 1)));
        assertEquals("Lower", matrix.get(new Indexes(1, 0)));
        assertEquals("Diagonal", matrix.get(new Indexes(2, 2)));
    }
}