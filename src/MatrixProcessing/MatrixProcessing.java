
package MatrixProcessing;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Scanner;

public class MatrixProcessing {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        scanner.useLocale(Locale.US);

        while (true) {

            printMenu();

            System.out.print("Your choice: ");
            int userChoice = scanner.nextInt();

            switch (userChoice) {

                case 1 -> addMatrices(scanner);

                case 2 -> multiplyMatrixByConstant(scanner);

                case 3 -> multiplyMatrices(scanner);

                case 0 -> {
                    return;
                }

                default -> System.out.println("Invalid choice.");
            }

            System.out.println();
        }
    }

    private static void printMenu() {

        System.out.println("1. Add matrices");
        System.out.println("2. Multiply matrix by a constant");
        System.out.println("3. Multiply matrices");
        System.out.println("0. Exit");
    }

    private static void addMatrices(Scanner scanner) {

        Matrix firstMatrix = Matrix.readFrom(scanner, "first");
        Matrix secondMatrix = Matrix.readFrom(scanner, "second");

        if (!firstMatrix.hasSameDimensions(secondMatrix)) {
            System.out.println("The operation cannot be performed.");
            return;
        }

        Matrix resultMatrix = firstMatrix.add(secondMatrix);

        printResult(resultMatrix);
    }

    private static void multiplyMatrixByConstant(Scanner scanner) {

        Matrix matrix = Matrix.readFrom(scanner, "");

        System.out.print("Enter constant: ");
        BigDecimal constant = scanner.nextBigDecimal();

        Matrix resultMatrix = matrix.multiplyByConstant(constant);

        printResult(resultMatrix);
    }

    private static void multiplyMatrices(Scanner scanner) {

        Matrix firstMatrix = Matrix.readFrom(scanner, "first");
        Matrix secondMatrix = Matrix.readFrom(scanner, "second");

        if (!firstMatrix.canBeMultipliedWith(secondMatrix)) {
            System.out.println("The operation cannot be performed.");
            return;
        }

        Matrix resultMatrix = firstMatrix.multiply(secondMatrix);

        printResult(resultMatrix);
    }

    private static void printResult(Matrix resultMatrix) {

        System.out.println("The result is:");
        resultMatrix.print();
    }

    private static class Matrix {

        private final int rowCount;
        private final int columnCount;
        private final BigDecimal[][] elements;

        private Matrix(int rowCount, int columnCount) {

            this.rowCount = rowCount;
            this.columnCount = columnCount;
            this.elements = new BigDecimal[rowCount][columnCount];
        }

        private static Matrix readFrom(Scanner scanner, String matrixName) {

            String namePrefix = matrixName.isEmpty()
                    ? ""
                    : matrixName + " ";

            System.out.print("Enter size of " + namePrefix + "matrix: ");

            int rowCount = scanner.nextInt();
            int columnCount = scanner.nextInt();

            System.out.println("Enter " + namePrefix + "matrix:");

            Matrix matrix = new Matrix(rowCount, columnCount);

            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                for (int columnIndex = 0; columnIndex < columnCount; columnIndex++) {

                    matrix.elements[rowIndex][columnIndex] =
                            scanner.nextBigDecimal();
                }
            }

            return matrix;
        }

        private boolean hasSameDimensions(Matrix otherMatrix) {

            return rowCount == otherMatrix.rowCount
                    && columnCount == otherMatrix.columnCount;
        }

        private boolean canBeMultipliedWith(Matrix otherMatrix) {

            return columnCount == otherMatrix.rowCount;
        }

        private Matrix add(Matrix otherMatrix) {

            Matrix resultMatrix = new Matrix(rowCount, columnCount);

            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                for (int columnIndex = 0; columnIndex < columnCount; columnIndex++) {

                    resultMatrix.elements[rowIndex][columnIndex] =
                            elements[rowIndex][columnIndex]
                                    .add(otherMatrix.elements[rowIndex][columnIndex]);
                }
            }

            return resultMatrix;
        }

        private Matrix multiplyByConstant(BigDecimal constant) {

            Matrix resultMatrix = new Matrix(rowCount, columnCount);

            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                for (int columnIndex = 0; columnIndex < columnCount; columnIndex++) {

                    resultMatrix.elements[rowIndex][columnIndex] =
                            elements[rowIndex][columnIndex].multiply(constant);
                }
            }

            return resultMatrix;
        }

        private Matrix multiply(Matrix otherMatrix) {

            Matrix resultMatrix = new Matrix(rowCount, otherMatrix.columnCount);

            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                for (int columnIndex = 0;
                     columnIndex < otherMatrix.columnCount;
                     columnIndex++) {

                    BigDecimal sum = BigDecimal.ZERO;

                    for (int index = 0; index < columnCount; index++) {

                        sum = sum.add(
                                elements[rowIndex][index]
                                        .multiply(otherMatrix.elements[index][columnIndex])
                        );
                    }

                    resultMatrix.elements[rowIndex][columnIndex] = sum;
                }
            }

            return resultMatrix;
        }

        private void print() {

            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                for (int columnIndex = 0; columnIndex < columnCount; columnIndex++) {

                    if (columnIndex > 0) {
                        System.out.print(" ");
                    }

                    System.out.print(
                            elements[rowIndex][columnIndex]
                                    .stripTrailingZeros()
                                    .toPlainString()
                    );
                }

                System.out.println();
            }
        }
    }
}
