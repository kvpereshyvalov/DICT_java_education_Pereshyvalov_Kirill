
package MatrixProcessing;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Scanner;

public class MatrixProcessing {

    private static final MathContext MATH_CONTEXT = MathContext.DECIMAL128;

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

                case 4 -> transposeMatrix(scanner);

                case 5 -> calculateMatrixDeterminant(scanner);

                case 6 -> calculateInverseMatrix(scanner);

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
        System.out.println("4. Transpose matrix");
        System.out.println("5. Calculate a determinant");
        System.out.println("6. Inverse matrix");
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

    private static void transposeMatrix(Scanner scanner) {

        System.out.println("1. Main diagonal");
        System.out.println("2. Side diagonal");
        System.out.println("3. Vertical line");
        System.out.println("4. Horizontal line");

        System.out.print("Your choice: ");
        int transposeChoice = scanner.nextInt();

        TransposeType transposeType;

        switch (transposeChoice) {

            case 1 -> transposeType = TransposeType.MAIN_DIAGONAL;

            case 2 -> transposeType = TransposeType.SIDE_DIAGONAL;

            case 3 -> transposeType = TransposeType.VERTICAL_LINE;

            case 4 -> transposeType = TransposeType.HORIZONTAL_LINE;

            default -> {
                System.out.println("Invalid choice.");
                return;
            }
        }

        Matrix matrix = Matrix.readFrom(scanner, "");

        if (transposeType == TransposeType.SIDE_DIAGONAL
                && !matrix.isSquare()) {

            System.out.println("The operation cannot be performed.");
            return;
        }

        Matrix resultMatrix = matrix.transpose(transposeType);

        printResult(resultMatrix);
    }

    private static void calculateMatrixDeterminant(Scanner scanner) {

        Matrix matrix = Matrix.readFrom(scanner, "");

        if (!matrix.isSquare()) {
            System.out.println("The operation cannot be performed.");
            return;
        }

        BigDecimal determinant = matrix.calculateDeterminant();

        System.out.println("The result is:");
        System.out.println(
                determinant.stripTrailingZeros().toPlainString()
        );
    }

    private static void calculateInverseMatrix(Scanner scanner) {

        Matrix matrix = Matrix.readFrom(scanner, "");

        if (!matrix.isSquare()) {
            System.out.println("The operation cannot be performed.");
            return;
        }

        BigDecimal determinant = matrix.calculateDeterminant();

        if (determinant.compareTo(BigDecimal.ZERO) == 0) {

            System.out.println("This matrix doesn't have an inverse.");
            return;
        }

        Matrix inverseMatrix = matrix.calculateInverse();

        if (inverseMatrix == null) {
            System.out.println("This matrix doesn't have an inverse.");
            return;
        }

        System.out.println("The result is:");
        inverseMatrix.printRounded(2);
    }

    private static void printResult(Matrix resultMatrix) {

        System.out.println("The result is:");
        resultMatrix.print();
    }

    private enum TransposeType {

        MAIN_DIAGONAL,
        SIDE_DIAGONAL,
        VERTICAL_LINE,
        HORIZONTAL_LINE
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

            String sizePrompt = matrixName.isEmpty()
                    ? "Enter matrix size: "
                    : "Enter size of " + matrixName + " matrix: ";

            String namePrefix = matrixName.isEmpty()
                    ? ""
                    : matrixName + " ";

            System.out.print(sizePrompt);

            int rowCount = scanner.nextInt();
            int columnCount = scanner.nextInt();

            System.out.println("Enter " + namePrefix + "matrix:");

            Matrix matrix = new Matrix(rowCount, columnCount);

            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                for (int columnIndex = 0;
                     columnIndex < columnCount;
                     columnIndex++) {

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

        private boolean isSquare() {

            return rowCount == columnCount;
        }

        private Matrix add(Matrix otherMatrix) {

            Matrix resultMatrix = new Matrix(rowCount, columnCount);

            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                for (int columnIndex = 0;
                     columnIndex < columnCount;
                     columnIndex++) {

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

                for (int columnIndex = 0;
                     columnIndex < columnCount;
                     columnIndex++) {

                    resultMatrix.elements[rowIndex][columnIndex] =
                            elements[rowIndex][columnIndex].multiply(constant);
                }
            }

            return resultMatrix;
        }

        private Matrix multiply(Matrix otherMatrix) {

            Matrix resultMatrix =
                    new Matrix(rowCount, otherMatrix.columnCount);

            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                for (int columnIndex = 0;
                     columnIndex < otherMatrix.columnCount;
                     columnIndex++) {

                    BigDecimal sum = BigDecimal.ZERO;

                    for (int index = 0; index < columnCount; index++) {

                        sum = sum.add(
                                elements[rowIndex][index]
                                        .multiply(
                                                otherMatrix.elements[index][columnIndex]
                                        )
                        );
                    }

                    resultMatrix.elements[rowIndex][columnIndex] = sum;
                }
            }

            return resultMatrix;
        }

        private Matrix transpose(TransposeType transposeType) {

            Matrix resultMatrix;

            switch (transposeType) {

                case MAIN_DIAGONAL -> {

                    resultMatrix = new Matrix(columnCount, rowCount);

                    for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                        for (int columnIndex = 0;
                             columnIndex < columnCount;
                             columnIndex++) {

                            resultMatrix.elements[columnIndex][rowIndex] =
                                    elements[rowIndex][columnIndex];
                        }
                    }
                }

                case SIDE_DIAGONAL -> {

                    resultMatrix = new Matrix(rowCount, columnCount);

                    for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                        for (int columnIndex = 0;
                             columnIndex < columnCount;
                             columnIndex++) {

                            resultMatrix.elements[rowCount - 1 - columnIndex]
                                    [columnCount - 1 - rowIndex] =
                                    elements[rowIndex][columnIndex];
                        }
                    }
                }

                case VERTICAL_LINE -> {

                    resultMatrix = new Matrix(rowCount, columnCount);

                    for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                        for (int columnIndex = 0;
                             columnIndex < columnCount;
                             columnIndex++) {

                            resultMatrix.elements[rowIndex]
                                    [columnCount - 1 - columnIndex] =
                                    elements[rowIndex][columnIndex];
                        }
                    }
                }

                case HORIZONTAL_LINE -> {

                    resultMatrix = new Matrix(rowCount, columnCount);

                    for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                        for (int columnIndex = 0;
                             columnIndex < columnCount;
                             columnIndex++) {

                            resultMatrix.elements[rowCount - 1 - rowIndex]
                                    [columnIndex] =
                                    elements[rowIndex][columnIndex];
                        }
                    }
                }

                default -> throw new IllegalArgumentException(
                        "Unknown transpose type."
                );
            }

            return resultMatrix;
        }

        private BigDecimal calculateDeterminant() {

            BigDecimal[][] workingElements =
                    new BigDecimal[rowCount][columnCount];

            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
                workingElements[rowIndex] = elements[rowIndex].clone();
            }

            BigDecimal previousPivot = BigDecimal.ONE;
            int determinantSign = 1;

            for (int pivotIndex = 0;
                 pivotIndex < rowCount - 1;
                 pivotIndex++) {

                int pivotRow = pivotIndex;

                for (int candidateRow = pivotIndex + 1;
                     candidateRow < rowCount;
                     candidateRow++) {

                    if (workingElements[candidateRow][pivotIndex].abs()
                            .compareTo(
                                    workingElements[pivotRow][pivotIndex].abs()
                            ) > 0) {

                        pivotRow = candidateRow;
                    }
                }

                if (workingElements[pivotRow][pivotIndex]
                        .compareTo(BigDecimal.ZERO) == 0) {

                    return BigDecimal.ZERO;
                }

                if (pivotRow != pivotIndex) {

                    BigDecimal[] temporaryRow =
                            workingElements[pivotIndex];

                    workingElements[pivotIndex] =
                            workingElements[pivotRow];

                    workingElements[pivotRow] = temporaryRow;

                    determinantSign *= -1;
                }

                BigDecimal pivot = workingElements[pivotIndex][pivotIndex];

                for (int rowIndex = pivotIndex + 1;
                     rowIndex < rowCount;
                     rowIndex++) {

                    for (int columnIndex = pivotIndex + 1;
                         columnIndex < columnCount;
                         columnIndex++) {

                        BigDecimal numerator =
                                workingElements[rowIndex][columnIndex]
                                        .multiply(pivot)
                                        .subtract(
                                                workingElements[rowIndex][pivotIndex]
                                                        .multiply(
                                                                workingElements[pivotIndex][columnIndex]
                                                        )
                                        );

                        workingElements[rowIndex][columnIndex] =
                                numerator.divide(
                                        previousPivot,
                                        MATH_CONTEXT
                                );
                    }

                    workingElements[rowIndex][pivotIndex] =
                            BigDecimal.ZERO;
                }

                previousPivot = pivot;
            }

            BigDecimal determinant =
                    workingElements[rowCount - 1][columnCount - 1];

            if (determinantSign < 0) {
                determinant = determinant.negate();
            }

            return determinant;
        }

        private Matrix calculateInverse() {

            int augmentedColumnCount = columnCount * 2;

            BigDecimal[][] augmentedElements =
                    new BigDecimal[rowCount][augmentedColumnCount];

            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                for (int columnIndex = 0;
                     columnIndex < augmentedColumnCount;
                     columnIndex++) {

                    if (columnIndex < columnCount) {

                        augmentedElements[rowIndex][columnIndex] =
                                elements[rowIndex][columnIndex];

                    } else if (columnIndex - columnCount == rowIndex) {

                        augmentedElements[rowIndex][columnIndex] =
                                BigDecimal.ONE;

                    } else {

                        augmentedElements[rowIndex][columnIndex] =
                                BigDecimal.ZERO;
                    }
                }
            }

            for (int pivotIndex = 0;
                 pivotIndex < rowCount;
                 pivotIndex++) {

                int pivotRow = pivotIndex;

                for (int candidateRow = pivotIndex + 1;
                     candidateRow < rowCount;
                     candidateRow++) {

                    if (augmentedElements[candidateRow][pivotIndex].abs()
                            .compareTo(
                                    augmentedElements[pivotRow][pivotIndex].abs()
                            ) > 0) {

                        pivotRow = candidateRow;
                    }
                }

                if (augmentedElements[pivotRow][pivotIndex]
                        .compareTo(BigDecimal.ZERO) == 0) {

                    return null;
                }

                if (pivotRow != pivotIndex) {

                    BigDecimal[] temporaryRow =
                            augmentedElements[pivotIndex];

                    augmentedElements[pivotIndex] =
                            augmentedElements[pivotRow];

                    augmentedElements[pivotRow] = temporaryRow;
                }

                BigDecimal pivot =
                        augmentedElements[pivotIndex][pivotIndex];

                for (int columnIndex = 0;
                     columnIndex < augmentedColumnCount;
                     columnIndex++) {

                    augmentedElements[pivotIndex][columnIndex] =
                            augmentedElements[pivotIndex][columnIndex]
                                    .divide(pivot, MATH_CONTEXT);
                }

                augmentedElements[pivotIndex][pivotIndex] =
                        BigDecimal.ONE;

                for (int rowIndex = 0;
                     rowIndex < rowCount;
                     rowIndex++) {

                    if (rowIndex == pivotIndex) {
                        continue;
                    }

                    BigDecimal eliminationFactor =
                            augmentedElements[rowIndex][pivotIndex];

                    if (eliminationFactor.compareTo(BigDecimal.ZERO) == 0) {
                        continue;
                    }

                    for (int columnIndex = 0;
                         columnIndex < augmentedColumnCount;
                         columnIndex++) {

                        BigDecimal subtractionValue =
                                eliminationFactor.multiply(
                                        augmentedElements[pivotIndex][columnIndex],
                                        MATH_CONTEXT
                                );

                        augmentedElements[rowIndex][columnIndex] =
                                augmentedElements[rowIndex][columnIndex]
                                        .subtract(
                                                subtractionValue,
                                                MATH_CONTEXT
                                        );
                    }

                    augmentedElements[rowIndex][pivotIndex] =
                            BigDecimal.ZERO;
                }
            }

            Matrix inverseMatrix = new Matrix(rowCount, columnCount);

            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                for (int columnIndex = 0;
                     columnIndex < columnCount;
                     columnIndex++) {

                    inverseMatrix.elements[rowIndex][columnIndex] =
                            augmentedElements[rowIndex]
                                    [columnIndex + columnCount];
                }
            }

            return inverseMatrix;
        }

        private void print() {

            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                for (int columnIndex = 0;
                     columnIndex < columnCount;
                     columnIndex++) {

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

        private void printRounded(int decimalPlaces) {

            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {

                for (int columnIndex = 0;
                     columnIndex < columnCount;
                     columnIndex++) {

                    if (columnIndex > 0) {
                        System.out.print(" ");
                    }

                    BigDecimal displayedValue =
                            elements[rowIndex][columnIndex]
                                    .setScale(decimalPlaces, RoundingMode.DOWN)
                                    .stripTrailingZeros();

                    System.out.print(displayedValue.toPlainString());
                }

                System.out.println();
            }
        }
    }
}
