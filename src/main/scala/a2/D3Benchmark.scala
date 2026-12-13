package a2

import a2.io.{CsvLoader, StreamingLoader}
import a2.analysis.{Q1, Q2, StreamingAnalysis}
import a2.model.{AnalysisResult, ParseError}
import a2.report.AnalysisReport

/** Compares the normal and streaming versions of Q1 and Q2. */
object D3Benchmark:

  private val DefaultPath = "data/dataset.csv"

  /** Stores the answers and runtime of each version. */
  private case class BenchmarkResult(
                                      q1: AnalysisResult,
                                      q2: AnalysisResult,
                                      durationMs: Double
                                    )

  /** Measures the normal List-based version. */
  private def runNormal(path: String): Either[ParseError, BenchmarkResult] =
    val startTime = System.nanoTime()

    CsvLoader.loadOrders(path).map { data =>
      val q1 = new Q1().run(data.orders)
      val q2 = new Q2().run(data.orders)

      val durationMs = (System.nanoTime() - startTime) / 1000000.0

      BenchmarkResult(q1, q2, durationMs)
    }

  /** Measures the single-pass streaming version. */
  private def runStreaming(path: String): Either[ParseError, BenchmarkResult] =
    val startTime = System.nanoTime()

    StreamingLoader.readOrders(
      path,
      StreamingAnalysis.initial
    )(StreamingAnalysis.update).map { state =>
      val q1 = StreamingAnalysis.q1(state)
      val q2 = StreamingAnalysis.q2(state)

      val durationMs = (System.nanoTime() - startTime) / 1000000.0

      BenchmarkResult(q1, q2, durationMs)
    }

  /** Runs both versions and compares their results. */
  private def compare(path: String): Unit =
    val result = for
      normal <- runNormal(path)
      streaming <- runStreaming(path)
    yield (normal, streaming)

    result match
      case Right((normal, streaming)) =>

        val q1Match =
          AnalysisReport.format("Q1", normal.q1) ==
            AnalysisReport.format("Q1", streaming.q1)

        val q2Match =
          AnalysisReport.format("Q2", normal.q2) ==
            AnalysisReport.format("Q2", streaming.q2)

        println("== D3 BENCHMARK ==")
        println(s"Dataset: $path")
        println(s"Q1 results match: $q1Match")
        println(s"Q2 results match: $q2Match")

        if q1Match && q2Match then
          println(f"Normal runtime: ${normal.durationMs}%.3f ms")
          println(f"Streaming runtime: ${streaming.durationMs}%.3f ms")
        else
          Console.err.println("Results do not match. Runtime comparison skipped.")

      case Left(error) =>
        Console.err.println(s"Benchmark failed: $error")

  /** Selects which benchmark version to run. */
  def main(args: Array[String]): Unit =
    val path = args.headOption.getOrElse(DefaultPath)
    val mode = args.lift(1).getOrElse("compare")

    mode match
      case "compare" =>
        compare(path)

      case "normal" | "streaming" =>
        val result =
          if mode == "normal" then runNormal(path)
          else runStreaming(path)

        result match
          case Right(answer) =>
            val heapMb =
              Runtime.getRuntime.maxMemory() / (1024.0 * 1024.0)

            println(s"Mode: $mode")
            println(f"Maximum heap: $heapMb%.2f MiB")
            println(AnalysisReport.format("Q1", answer.q1))
            println(AnalysisReport.format("Q2", answer.q2))
            println(f"Runtime: ${answer.durationMs}%.3f ms")

          case Left(error) =>
            Console.err.println(s"Benchmark failed: $error")

      case _ =>
        Console.err.println("Use compare, normal or streaming.")
