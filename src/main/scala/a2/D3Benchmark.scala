package a2

import a2.io.{CsvLoader, StreamingLoader}
import a2.analysis.{Q1, Q2, StreamingAnalysis}

/** Compares the performance of List-based and streaming Q1 Q2 */
object D3Benchmark: 
  
  private val DefaultPath = "data/dataset.csv"
  
  def main(args: Array[String]): Unit =

    val path = args.headOption.getOrElse(DefaultPath)

      /** Measure normal list based processing time */
      val normalStart = System.nanoTime()

      val normalResult = CsvLoader.loadOrders(path)

      normalResult match
        case Left(error) =>
          Console.err.println(s"Normal loading failed: $error")

        case Right(data) =>
          val normalQ1 = new Q1().run(data.orders)
          val normalQ2 = new Q2().run(data.orders)

          val normalTime = (System.nanoTime() - normalStart) / 1000000.0
          
          /** Measure single pass streaming processing */
          val streamingStart = System.nanoTime()
          
          val streamingResult = StreamingLoader.readOrders(
            path,
            StreamingAnalysis.initial
          ) (StreamingAnalysis.update)
          
          streamingResult match 
            case Left(error) => 
              Console.err.println(s"Streaming failed: $error")

            case Right(state) =>
              val streamingQ1 = StreamingAnalysis.q1(state)
              val streamingQ2 = StreamingAnalysis.q2(state)

              val streamingTime = (System.nanoTime() - streamingStart) / 1000000.0
              
              /** Display both execution times */
              println(f"Normal runtime: $normalTime%.3f ms")
              println(f"Streaming runtime: $streamingTime%.3f ms")
              
              /** Display the number of results */
              println(s"Normal Q1 completed: $normalQ1")
              println(s"Normal Q2 completed: $normalQ2")
              println(s"Streaming Q1 completed: $streamingQ1")
              println(s"Streaming Q2 completed: $streamingQ2")
              



