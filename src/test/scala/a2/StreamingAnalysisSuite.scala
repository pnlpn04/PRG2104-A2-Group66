package a2

import a2.analysis.{Q1, Q2, StreamingAnalysis}
import a2.model.{Order, AnalysisResult, ResultCell}
import a2.io.{CsvLoader, StreamingLoader}
import java.nio.file.Files
import java.nio.charset.StandardCharsets

/** Test the D3 streaming analysis */
class StreamingAnalysisSuite extends munit.FunSuite:

  test("Q1 calculates restaurant totals correctly") {

    val orders = List(
      Order("C1", "Restaurant A", "Chinese", 20.0, "Weekday", 30.0),
      Order("C2", "Restaurant B", "Italian", 15.0, "Weekday", 25.0),
      Order("C3", "Restaurant A", "Chinese", 10.0, "Weekday", 20.0),
    )

    /** Update the immutable state one order at a time */
    val result = orders.foldLeft(StreamingAnalysis.initial)(
      StreamingAnalysis.update
    )

    /** Restaurant A = 20 + 10 = 30, Restaurant B = 15. */
    val expected = AnalysisResult(List(
      List(
        ResultCell.WholeNumber(1),
        ResultCell.Text("Restaurant A"),
        ResultCell.Decimal(30.0)
      ),
      List(
        ResultCell.WholeNumber(2),
        ResultCell.Text("Restaurant B"),
        ResultCell.Decimal(15.0)
      )
    ))

    assertEquals(StreamingAnalysis.q1(result), expected)
  }

  test("Q2 calculates average cost per cuisine correctly") {

    val orders = List(
      Order("C1", "Restaurant A", "Chinese", 20.0, "Weekday", 30.0),
      Order("C2", "Restaurant B", "Italian", 15.0, "Weekend", 25.0),
      Order("C3", "Restaurant C", "Chinese", 10.0, "Weekday", 20.0)
    )

    /** Process orders using immutable accumulator */
    val result = orders.foldLeft(StreamingAnalysis.initial) (
      StreamingAnalysis.update
    )

    /** Chinese = (20 + 10) / 2 = 15, Italian = 15 / 1 = 15. */
    val expected = AnalysisResult(List(
      List(ResultCell.Text("Chinese"), ResultCell.Decimal(15.0)),
      List(ResultCell.Text("Italian"), ResultCell.Decimal(15.0))
    ))

    assertEquals(StreamingAnalysis.q2(result), expected)
  }

  /** Check streaming CSV processing */
  test("Streaming loader processes CSV orders correctly") {

    val csv =
      """customer_id,restaurant_name,cuisine_type,cost_of_the_order,day_of_the_week,delivery_time
    |C1, Restaurant A, Chinese, 20.0, Weekday, 30
    |C2, Restaurant B, Italian, 15.0, Weekend, 25
    |C3, Restaurant A, Chinese, 10.0, Weekday, 20
    |""".stripMargin

    val path = Files.createTempFile("streaming-test", ".csv")

    try {
      Files.write(path, csv.getBytes(StandardCharsets.UTF_8))

      /** Read and aggregate CSV in one pass */
      val result = StreamingLoader.readOrders(
        path.toString,
        StreamingAnalysis.initial) (StreamingAnalysis.update)


      result match
        case Right(state) =>
          /** Restaurant A = 20 + 10 = 30, Restaurant B = 15. */
          assertEquals(
            StreamingAnalysis.q1(state),
            AnalysisResult(List(
              List(
                ResultCell.WholeNumber(1),
                ResultCell.Text("Restaurant A"),
                ResultCell.Decimal(30.0)
              ),
              List(
                ResultCell.WholeNumber(2),
                ResultCell.Text("Restaurant B"),
                ResultCell.Decimal(15.0)
              )
            ))
          )

          /** Chinese = (20 + 10) / 2 = 15, Italian = 15 / 1 = 15. */
          assertEquals(
            StreamingAnalysis.q2(state),
            AnalysisResult(List(
              List(ResultCell.Text("Chinese"), ResultCell.Decimal(15.0)),
              List(ResultCell.Text("Italian"), ResultCell.Decimal(15.0))
            ))
          )

        case Left(error) =>
          fail(s"Streaming failed: $error")


    } finally {
      Files.deleteIfExists(path)
    }

  }

  test("Streaming and normal versions produce the same results") {
    val path = "src/test/resources/fixtures/repeat_orders.csv"

    val result = for
      normal <- CsvLoader.loadOrders(path)
      streaming <- StreamingLoader.readOrders(
        path,
        StreamingAnalysis.initial
      )(StreamingAnalysis.update)
    yield (normal, streaming)

    result match
      case Right((normal, streaming)) =>
        /** Both versions process the same valid CSV records. */
        val normalQ1 = new Q1().run(normal.orders)
        val normalQ2 = new Q2().run(normal.orders)

        val streamingQ1 = StreamingAnalysis.q1(streaming)
        val streamingQ2 = StreamingAnalysis.q2(streaming)

        /** Q1 and Q2 should match between both versions. */
        assertEquals(streamingQ1, normalQ1)
        assertEquals(streamingQ2, normalQ2)

      case Left(error) =>
        fail(s"Comparison failed: $error")
  }




