fun fib(n: Int?): Long {
				if (n == null) {
						return 0
				}
    return when (n) {				
        0 -> 0
        1 -> 1
        else -> fib(n - 1) + fib(n - 2)
    }
}


var N: Int? = null
while (N == null) {
    print("Enter the number: ")
    N = readLine()?.toIntOrNull()
    
    if (N == null) {
        println("Please enter a valid number.")
    }
}



println("Calculating the $N-th Fibonacci number...")
val result = fib(N)
println("Result: $result"


