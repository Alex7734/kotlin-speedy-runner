import kotlin.time.measureTime

fun simulateLongTask(taskName: String, totalSteps: Int, stepDurationMs: Long) {
    println("--- Starting '$taskName' ---")
    val spinner = charArrayOf('|', '/', '-', '\\')
    val barLength = 50 
    val totalTime = measureTime {
        for (i in 0..totalSteps) {
            val progress = i * 100 / totalSteps
            val currentBarLength = (progress * barLength / 100)
            val bar = "[${"█".repeat(currentBarLength)}${" ".repeat(barLength - currentBarLength)}]"
            val spin = spinner[i % spinner.size]
            print("\r$spin $taskName: $bar $progress%")
            Thread.sleep(stepDurationMs)
        }
    }

    print("\r✓ $taskName: [${"█".repeat(barLength)}] 100%")
    println() 
    println("Task completed in ${totalTime.inWholeMilliseconds}ms.")
}

fun main() {
    simulateLongTask("Loading cats...", 50, 60)
    simulateLongTask("Loading dogos...", 100, 35)
    simulateLongTask("Generating Cute Report", 25, 100)
}
main()