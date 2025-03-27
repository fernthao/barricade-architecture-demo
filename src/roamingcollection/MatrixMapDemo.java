package roamingcollection;

import java.util.Scanner;

public class MatrixMapDemo {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("MatrixMap Demo");
        
        try {
            // Get matrix dimensions
            System.out.print("Enter number of rows: ");
            int rows = scanner.nextInt();
            
            System.out.print("Enter number of columns: ");
            int cols = scanner.nextInt();
            scanner.nextLine(); // Consume newline
            
            // Create matrix
            Integer[][] matrix = new Integer[rows][cols];
            
            System.out.println("\nEnter matrix values (row by row, space separated):");
            for (int i = 0; i < rows; i++) {
                System.out.print("Row " + (i+1) + ": ");
                String[] values = scanner.nextLine().split(" ");
                
                // Check if input matches column count
                if (values.length != cols) {
                    System.out.println("Error: Expected " + cols + " values, got " + values.length);
                    return;
                }
                
                // Parse values
                for (int j = 0; j < cols; j++) {
                    try {
                        matrix[i][j] = Integer.parseInt(values[j]);
                    } catch (NumberFormatException e) {
                        System.out.println("Error: Invalid number '" + values[j] + "'");
                        return;
                    }
                }
            }
            
            // Create and display matrix
            MatrixMap<Integer> matrixMap = MatrixMap.from(matrix);
            System.out.println("\nCreated matrix:");
            System.out.println(matrixMap);
            System.out.println("Matrix size: " + matrixMap.size());
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}