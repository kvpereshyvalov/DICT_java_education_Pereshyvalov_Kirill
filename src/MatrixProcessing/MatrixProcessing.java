
package MatrixProcessing;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Scanner;

public class MatrixProcessing {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        scanner.useLocale(Locale.US);

        Matrix matrix = Matrix.readFrom(scanner);

        BigDecimal constant = scanner.nextBigDecimal();

        Matrix resultMatrix = matrix.multiplyByConstant(constant);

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

        private static Matrix readFrom(Scanner scanner) {

            int rowCount = scanner.nextInt();
            int columnCount = scanner.nextInt();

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
