package a2

import a2.analysis.StreamingAnalysis
import a2.model.Order
import a2.io.StreamingLoader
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

    val expected = List (
      ("Restaurant A", 30.0), ("Restaurant B", 15.0)
    )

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

    val expected = List (
      ("Chinese", 15.0),
      ("Italian", 15.0)
    )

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

          assertEquals(
            StreamingAnalysis.q1(state),
            List(("Restaurant A", 30.0), ("Restaurant B", 15.0))
          )

          assertEquals(
            StreamingAnalysis.q2(state),
            List(("Chinese", 15.0), ("Italian", 15.0))
          )

        case Left(error) =>
          fail(s"Streaming failed: $error")

    } finally {
      Files.deleteIfExists(path)
    }

  }



