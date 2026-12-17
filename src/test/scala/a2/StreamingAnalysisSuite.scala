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

        /** Restaurant A, Cafe = 20 + 10 = 30
         * Restaurant B = 15
         * Chinese = (20 + 10) / 2 = 15
         * Italian = 15 / 1 = 15
         * Both versions should produce the same results. */
        assertEquals(streamingQ1, normalQ1)
        assertEquals(streamingQ2, normalQ2)

      case Left(error) =>
        fail(s"Comparison failed: $error")
  }

  test("Streaming and normal versions handle messy CSV records consistently") {
    val path = "src/test/resources/fixtures/messy.csv"

    val result = for
      normal <- CsvLoader.loadOrders(path)
      streaming <- StreamingLoader.readOrders(
        path,
        (StreamingAnalysis.initial, 0)
      ) { (acc, order) =>
        (
          StreamingAnalysis.update(acc._1, order),
          acc._2 + 1
        )
      }
    yield (normal, streaming)

    result match
      case Right((normal, (state, accepted))) =>

        /** Total records = 11
         * Rejected records include an invalid number, missing field,
         * duplicate record, wrong column count and NaN.
         * Accepted records = 11 - 5 = 6 */
        assertEquals(accepted, normal.accepted)

        /** Q1: Shake Shack = 30 + 15 = 45
         * Pizza, Pasta and More = 40
         * Pizza "Deluxe" = 22
         * Hangawi = 20
         * Q2: American = (30 + 15) / 2 = 22.50
         * Italian = (40 + 22 + 18) / 3 = 26.67 (rounded)
         * Korean = 20 / 1 = 20 */
        assertEquals(
          StreamingAnalysis.q1(state),
          new Q1().run(normal.orders)
        )

        assertEquals(
          StreamingAnalysis.q2(state),
          new Q2().run(normal.orders)
        )

      case Left(error) =>
        fail(s"Comparison failed: $error")
  }

  test("Streaming loader detects duplicates using exact CSV record text") {
    val path = "src/test/resources/fixtures/duplicates.csv"

    val result = for
      normal <- CsvLoader.loadOrders(path)
      streaming <- StreamingLoader.readOrders(path, 0) {
        (count, _) => count + 1
      }
    yield (normal, streaming)

    result match
      case Right((normal, accepted)) =>

        /** Total records = 4
         * Records with different order IDs or ratings are accepted.
         * Only the exact duplicate is rejected.
         * Accepted records = 4 - 1 = 3 */
        assertEquals(accepted, normal.accepted)

      case Left(error) =>
        fail(s"Streaming failed: $error")
  }

  test("Streaming and normal loaders produce the same data quality counts") {
    val path = "src/test/resources/fixtures/messy.csv"

    val result = for
      normal <- CsvLoader.loadOrders(path)
      streaming <- StreamingLoader.readOrdersWithQuality(
        path,
        StreamingAnalysis.initial
      )(StreamingAnalysis.update)
    yield (normal, streaming)

    result match
      case Right((normal, streaming)) =>

        /** Total non-blank records = 11
         * Rejected records = 5
         * Accepted records = 11 - 5 = 6
         * Both loaders should return the same counts. */
        assertEquals(streaming.read, normal.read)
        assertEquals(streaming.accepted, normal.accepted)
        assertEquals(streaming.rejected, normal.rejected)

        /** Q1: Shake Shack = 30 + 15 = 45
         * Pizza, Pasta and More = 40
         * Pizza "Deluxe" = 22
         * Hangawi = 20
         * Q2: American = (30 + 15) / 2 = 22.50
         * Italian = (40 + 22 + 18) / 3 = 26.67 (rounded)
         * Korean = 20 / 1 = 20 */
        assertEquals(
          StreamingAnalysis.q1(streaming.state),
          new Q1().run(normal.orders)
        )

        assertEquals(
          StreamingAnalysis.q2(streaming.state),
          new Q2().run(normal.orders)
        )

      case Left(error) =>
        fail(s"Comparison failed: $error")
  }






