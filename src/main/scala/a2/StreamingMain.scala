package a2

import a2.io.StreamingLoader
import a2.analysis.StreamingAnalysis

/** Run the D3 single pass streaming analysis */
object StreamingMain:

  private val DefaultPath = "data/dataset.csv"

  def main(args: Array[String]): Unit =
    val path = args.headOption.getOrElse(DefaultPath)

    /** Measure streaming processing time */
    val startTime = System.nanoTime()

    /** Read the CSV and calculate Q1 and Q2 together */
    val result = StreamingLoader.readOrders(
      path,
      StreamingAnalysis.initial
    )(StreamingAnalysis.update)

    val endTime = System.nanoTime()

    val durationMs = (endTime - startTime) / 1000000.0

    println(f"Streaming runtime: $durationMs%.3f ms")

    result match
      case Right(state) =>

        println("== Q1 ==")
        StreamingAnalysis.q1(state).foreach {
          case (restaurant, total) =>
            println(f"$restaurant|$total%.2f")
        }

        println("== Q2 ==")
        StreamingAnalysis.q2(state).foreach {
          case (cuisine, average) =>
            println(f"$cuisine|$average%.2f")
        }

      case Left(error) =>
        Console.err.println(s"Unable to stream dataset: $error")




