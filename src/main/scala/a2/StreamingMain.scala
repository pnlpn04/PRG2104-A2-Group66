
package a2

import a2.io.StreamingLoader
import a2.analysis.StreamingAnalysis
import a2.report.AnalysisReport

/** Runs the D3 single-pass streaming analysis. */
object StreamingMain:

  private val DefaultPath = "data/dataset.csv"

  /** Reads the CSV file and displays the streaming results. */
  def main(args: Array[String]): Unit =
    val path = args.headOption.getOrElse(DefaultPath)

    /** Records the starting time. */
    val startTime = System.nanoTime()

    val result = StreamingLoader.readOrders(
      path,
      StreamingAnalysis.initial
    )(StreamingAnalysis.update)

    result match
      case Right(state) =>
        val q1Answer = StreamingAnalysis.q1(state)
        val q2Answer = StreamingAnalysis.q2(state)

        val endTime = System.nanoTime()
        val durationMs = (endTime - startTime) / 1000000.0

        println(AnalysisReport.format("Q1", q1Answer))
        println(AnalysisReport.format("Q2", q2Answer))

        Console.err.println(f"Streaming runtime: $durationMs%.3f ms")

      case Left(error) =>
        Console.err.println(s"Unable to stream dataset: $error")
