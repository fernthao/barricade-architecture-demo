package roamingcollection;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import java.io.*;

public  class MatrixMapDemoTest {
    private final InputStream originalSystemIn = System.in;
    private final PrintStream originalSystemOut = System.out;
    private ByteArrayInputStream testIn;
    private ByteArrayOutputStream testOut;

    @Before
    public void setUp() {
        testOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(testOut));
    }

    @After
    public void restoreStreams() {
        System.setIn(originalSystemIn);
        System.setOut(originalSystemOut);
    }

    private void provideInput(String data) {
        testIn = new ByteArrayInputStream(data.getBytes());
        System.setIn(testIn);
    }

    private String getOutput() {
        return testOut.toString();
    }

    @Test
    public void testValidMatrixInput() {
        String input = "2\n2\n1 2\n3 4\n";
        provideInput(input);
        MatrixMapDemo.main(new String[]{});
        String output = getOutput();
        assertTrue(output.contains("Created matrix:"));
        assertTrue(output.contains("Matrix size: Indexes[row=2, column=2]"));
    }

    @Test
    public void testInvalidNumberInput() {
        String input = "2\n2\n1 X\n3 4\n";
        provideInput(input);
        MatrixMapDemo.main(new String[]{});
        String output = getOutput();
        assertTrue(output.contains("Error: Invalid number 'X'"));
    }

    @Test
    public void testMismatchedColumnCount() {
        String input = "2\n2\n1 2 3\n3 4\n";
        provideInput(input);
        MatrixMapDemo.main(new String[]{});
        String output = getOutput();
        assertTrue(output.contains("Error: Expected 2 values, got 3"));
    }

    @Test
    public void testZeroSizeMatrix() {
        String input = "0\n0\n";
        provideInput(input);
        MatrixMapDemo.main(new String[]{});
        String output = getOutput();
        assertTrue(output.contains("Error"));
    }

    @Test
    public void testNegativeSizeMatrix() {
        String input = "-1\n2\n";
        provideInput(input);
        MatrixMapDemo.main(new String[]{});
        String output = getOutput();
        assertTrue(output.contains("Error"));
    }
}