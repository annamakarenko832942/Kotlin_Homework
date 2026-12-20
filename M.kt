
import kotlin.random.Random

open class Matrix {
    protected val rows: Int
    protected val cols: Int
    protected val data: Array<DoubleArray>

    constructor(rows: Int, cols: Int) {
        require(rows > 0 && cols > 0) {
            "Matrix dimensions must be positive"
        }

        this.rows = rows
        this.cols = cols
        data = Array(rows) { DoubleArray(cols) }
    }

    constructor(rows: Int, cols: Int, random: Boolean) : this(rows, cols) {
        if (random) {
            for (i in 0 until rows) {
                for (j in 0 until cols) {
                    data[i][j] = Random.nextInt(0, 10).toDouble()
                }
            }
        }
    }

    operator fun plus(other: Matrix): Matrix {
        require(rows == other.rows && cols == other.cols) {
            "Matrices must have the same dimensions"
        }

        val result = Matrix(rows, cols)

        for (i in 0 until rows) {
            for (j in 0 until cols) {
                result.data[i][j] = data[i][j] + other.data[i][j]
            }
        }

        return result
    }

    operator fun minus(other: Matrix): Matrix {
        require(rows == other.rows && cols == other.cols) {
            "Matrices must have the same dimensions"
        }

        val result = Matrix(rows, cols)

        for (i in 0 until rows) {
            for (j in 0 until cols) {
                result.data[i][j] = data[i][j] - other.data[i][j]
            }
        }

        return result
    }

    operator fun times(other: Matrix): Matrix {
        require(cols == other.rows) {
            "Number of columns in first matrix must equal number of rows in second"
        }

        val result = Matrix(rows, other.cols)

        for (i in 0 until rows) {
            for (j in 0 until other.cols) {
                for (k in 0 until cols) {
                    result.data[i][j] += data[i][k] * other.data[k][j]
                }
            }
        }

        return result
    }

    fun transpose(): Matrix {
        val result = Matrix(cols, rows)

        for (i in 0 until rows) {
            for (j in 0 until cols) {
                result.data[j][i] = data[i][j]
            }
        }

        return result
    }

    fun printMatrix() {
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                print("${"%.2f".format(data[i][j])}\t")
            }
            println()
        }
    }

    protected fun determinantOf(source: Array<DoubleArray>): Double {
        val n = source.size
        val matrix = Array(n) { source[it].clone() }
        var determinant = 1.0

        for (i in 0 until n) {
            var pivot = i

            for (j in i + 1 until n) {
                if (kotlin.math.abs(matrix[j][i]) >
                    kotlin.math.abs(matrix[pivot][i])) {
                    pivot = j
                }
            }

            if (kotlin.math.abs(matrix[pivot][i]) < 1e-10) {
                return 0.0
            }

            if (pivot != i) {
                val temp = matrix[i]
                matrix[i] = matrix[pivot]
                matrix[pivot] = temp
                determinant *= -1
            }

            val value = matrix[i][i]
            determinant *= value

            for (j in i + 1 until n) {
                val factor = matrix[j][i] / value

                for (k in i + 1 until n) {
                    matrix[j][k] -= factor * matrix[i][k]
                }
            }
        }

        return determinant
    }
}

class SquareMatrix : Matrix {
    constructor(size: Int) : super(size, size)

    constructor(size: Int, random: Boolean) :
            super(size, size, random)

    fun determinant(): Double {
        return determinantOf(data)
    }

    fun inverse(): SquareMatrix? {
        val n = rows

        if (kotlin.math.abs(determinant()) < 1e-10) {
            return null
        }

        val a = Array(n) { i ->
            DoubleArray(2 * n) { j ->
                when {
                    j < n -> data[i][j]
                    j - n == i -> 1.0
                    else -> 0.0
                }
            }
        }

        for (i in 0 until n) {
            var pivot = i

            for (j in i + 1 until n) {
                if (kotlin.math.abs(a[j][i]) >
                    kotlin.math.abs(a[pivot][i])) {
                    pivot = j
                }
            }

            val temp = a[i]
            a[i] = a[pivot]
            a[pivot] = temp

            val divisor = a[i][i]

            for (j in 0 until 2 * n) {
                a[i][j] /= divisor
            }

            for (k in 0 until n) {
                if (k != i) {
                    val factor = a[k][i]

                    for (j in 0 until 2 * n) {
                        a[k][j] -= factor * a[i][j]
                    }
                }
            }
        }

        val result = SquareMatrix(n)

        for (i in 0 until n) {
            for (j in 0 until n) {
                result.data[i][j] = a[i][j + n]
            }
        }

        return result
    }
}

fun main() {
    println(" MATRIX 1 ")
    val first = Matrix(2, 2, true)
    first.printMatrix()

    println("\n MATRIX 2 ")
    val second = Matrix(2, 2, true)
    second.printMatrix()

    println("\n ADDITION ")
    (first + second).printMatrix()

    println("\n SUBTRACTION ")
    (first - second).printMatrix()

    println("\n MULTIPLICATION ")
    (first * second).printMatrix()

    println("\n TRANSPOSE ")
    first.transpose().printMatrix()

    println("\n SQUARE MATRIX ")
    val square = SquareMatrix(2, true)
    square.printMatrix()

    println("\nDeterminant: ${square.determinant()}")

    println("\n INVERSE ")
    val inverse = square.inverse()

    if (inverse != null) {
        inverse.printMatrix()
    } else {
        println("Inverse matrix does not exist")
    }
}
