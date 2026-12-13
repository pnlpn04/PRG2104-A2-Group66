package a2

import a2.analysis.{Q1, Q2, Q3, Q4}
import a2.io.CsvLoader
import a2.model.{Order, AnalysisResult, ResultCell}

/** Test for Q1 to Q4 and CSV validation */
class AnalysisSuite extends munit.FunSuite:

  test("Q1 calculates restaurant totals correctly") {
    val orders = List(
      Order("C1", "Restaurant A", "Chinese", 20.0, "Weekday", 30.0),
      Order("C2", "Restaurant B", "Italian", 15.0, "Weekend", 25.0),
      Order("C3", "Restaurant A", "Chinese", 10.0, "Weekday", 20.0)
    )

    val result = new Q1().run(orders)

    /** Restaurant A = 20 + 10 = 30, Restaurant B = 15 */
    /** Result sorted in descending order */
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

    assertEquals(result, expected)
  }

  test("Q1 sorts restaurants alphabetically when totals tie") {
    val orders = List(
      Order("C1", "Restaurant B", "Chinese", 20.0, "Weekday", 30.0),
      Order("C2", "Restaurant A", "Italian", 20.0, "Weekend", 25.0)
    )

    val result = new Q1().run(orders)

    /** Restaurant A = 20, Restaurant B = 20 */
    /** Both totals are equal so Restaurant A comes first alphabetically */
    val expected = AnalysisResult(List(
      List(
        ResultCell.WholeNumber(1),
        ResultCell.Text("Restaurant A"),
        ResultCell.Decimal(20.0)
      ),
      List(
        ResultCell.WholeNumber(2),
        ResultCell.Text("Restaurant B"),
        ResultCell.Decimal(20.0)
      )
    ))

    assertEquals(result, expected)
  }

  test("Q2 calculates average order cost per cuisine") {
    val orders = List(
      Order("C1", "Restaurant A", "Chinese", 20.0, "Weekday", 30.0),
      Order("C2", "Restaurant B", "Italian", 15.0, "Weekend", 25.0),
      Order("C3", "Restaurant C", "Chinese", 10.0, "Weekday", 20.0)
    )

    val result = new Q2().run(orders)

    /** Chinese = (20 + 10) / 2 = 15 */
    /** Italian = 15 / 1 = 15 */
    /** Sort cuisines alphabetically */
    val expected = AnalysisResult(List(
      List(ResultCell.Text("Chinese"), ResultCell.Decimal(15.0)),
      List(ResultCell.Text("Italian"), ResultCell.Decimal(15.0))
    ))

    assertEquals(result, expected)
  }

  test("Q3 selects top 30 percent and filters delivery time") {
    val orders = List(
      Order("C1", "Restaurant A", "Chinese", 50.0, "Weekday", 10.0),
      Order("C2", "Restaurant B", "Italian", 40.0, "Weekday", 40.0),
      Order("C3", "Restaurant C", "Chinese", 30.0, "Weekday", 20.0),
      Order("C4", "Restaurant D", "Italian", 20.0, "Weekday", 30.0),
      Order("C5", "Restaurant E", "Chinese", 10.0, "Weekday", 50.0),
    )

    val result = new Q3().run(orders)

    /** There are 5 restaurants, so top 30% = ceil(5 * 0.30) = 2
     Average costs: A = 50, B = 40, C = 30, D = 20, E = 10
     Top 2 restaurants by average cost: A and B
     Overall average delivery time = (10 + 40 + 20 + 30 + 50) / 5 = 30
     Restaurant A: 10 < 30, so keep A
     Restaurant B: 40 > 30, so exclude B
     Expected result: Restaurant A (50, 10) */
    val expected = AnalysisResult(List(
      List(
        ResultCell.Text("Restaurant A"),
        ResultCell.Decimal(50.0),
        ResultCell.Decimal(10.0)
      )
    ))

    assertEquals(result, expected)
  }

  test("Q4 calculates repeat customer percentage correctly") {
    val orders = List(
      Order("C1", "Restaurant A", "Chinese", 20.0, "Weekday", 30.0),
      Order("C1", "Restaurant B", "Italian", 15.0, "Weekend", 25.0),
      Order("C2", "Restaurant A", "Chinese", 10.0, "Weekday", 20.0)
    )

    val result = new Q4().run(orders)

    /** Total distinct customers = 2
     C1 ordered on Weekday and Weekend so C1 is a repeat customer
     C2 ordered only on Weekday so C2 is not a repeat customer
     Repeat rate = (1 / 2) * 100 = 50% */
    val expected = AnalysisResult(List(
      List(ResultCell.Text("repeat_rate"), ResultCell.Decimal(50.0))
    ))

    assertEquals(result, expected)
  }

  test("Q4 does not count multiple orders on the same day category") {
    val orders = List(
      Order("C1", "Restaurant A", "Chinese", 20.0, "Weekday", 30.0),
      Order("C1", "Restaurant B", "Italian", 15.0, "Weekday", 25.0),
      Order("C2", "Restaurant C", "Chinese", 10.0, "Weekday", 20.0)
    )

    val result = new Q4().run(orders)

    /** Total distinct customers = 2.
     C1 placed 2 orders but both are on Weekday.
     C2 placed 1 order on Weekday.
     Repeat customers = 0.
     Repeat rate = (0 / 2) * 100 = 0% */
    val expected = AnalysisResult(List(
      List(ResultCell.Text("repeat_rate"), ResultCell.Decimal(0.0))
    ))

    assertEquals(result, expected)
  }

  test("CSV rejects an invalid numeric value") {
    val header = List(
      "customer_id", "restaurant_name", "cuisine_type",
      "cost_of_the_order", "day_of_the_week", "delivery_time"
    )

    val columnMap = CsvLoader.buildColumnMap(header) match
      case Right(map) => map
      case Left(error) => fail(s"Failed to build column map: $error")

    val result = CsvLoader.parseOrder(
      "C1,Restaurant A,Chinese,abc,Weekday,30",
      columnMap,
      header.size
    )

    /** "abc" is not a valid numeric order cost so the row must be rejected */
    assert(result.isLeft)
  }

  test("CSV rejects a missing required field") {
    val header = List(
    "customer_id", "restaurant_name", "cuisine_type",
    "cost_of_the_order", "day_of_the_week", "delivery_time"
    )

    val columnMap = CsvLoader.buildColumnMap(header) match
      case Right(map) => map
      case Left(error) => fail(s"Failed to build column map: $error")

    val result = CsvLoader.parseOrder(
      "C1,,Chinese,20.0,Weekday,30",
      columnMap,
      header.size
    )

    /** Restaurant name is empty so that row must be rejected */
    assert(result.isLeft)
  }


  test("CSV loader handles messy records correctly") {
    val result = CsvLoader.loadOrders(
      "src/test/resources/fixtures/messy.csv"
    )

    result match
      case Right(data) =>
        /** 11 records: 6 valid and 5 invalid. */
        assertEquals(data.read, 11)
        assertEquals(data.accepted, 6)
        assertEquals(data.rejected, 5)

      case Left(error) =>
        fail(s"Failed to load CSV: $error")
  }

  test("CSV loader rejects malformed quotation records") {
    val result = CsvLoader.loadOrders(
      "src/test/resources/fixtures/malformed_quotes.csv"
    )

    result match
      case Right(data) =>
        /** 8 records: 4 valid and 4 invalid. */
        assertEquals(data.read, 8)
        assertEquals(data.accepted, 4)
        assertEquals(data.rejected, 4)

      case Left(error) =>
        fail(s"Failed to load CSV: $error")
  }

  test("Q1 selects four restaurants and handles rounded ties") {
    val result = CsvLoader.loadOrders(
      "src/test/resources/fixtures/ranking.csv"
    )

    result match
      case Right(data) =>
        val answer = new Q1().run(data.orders)

        /** There are 5 restaurants, but N = 4. */
        assertEquals(answer.rows.size, 4)

        /** Restaurant A = 50.001 and Restaurant B = 50.003.
         * Both round to 50.00, so A comes before B alphabetically.
         * Restaurant C = 40, D = 30 and E = 20.
         * Only the top 4 restaurants are selected. */
        val expectedNames = List(
          "Restaurant A",
          "Restaurant B",
          "Restaurant C",
          "Restaurant D"
        )

        val expected = expectedNames.zipWithIndex.map {
          case (name, index) =>
            List(
              ResultCell.WholeNumber(index + 1),
              ResultCell.Text(name)
            )
        }

        assertEquals(answer.rows.map(_.take(2)), expected)

      case Left(error) =>
        fail(s"Failed to load CSV: $error")
  }

  test("Q3 selects the correct number of restaurants") {
    val result = CsvLoader.loadOrders(
      "src/test/resources/fixtures/ranking.csv"
    )

    result match
      case Right(data) =>
        val answer = new Q3().run(data.orders)

        /** There are 5 restaurants.
         * Top 30% = ceil(5 * 0.30) = 2.
         * A and B tie at 50.00, so A comes first alphabetically.
         * Overall mean delivery time = (15 + 10 + 20 + 60 + 70) / 5 = 35.
         * Restaurant A: 10 < 35, so keep A.
         * Restaurant B: 15 < 35, so keep B.
         * Restaurant C is outside the top 2.
         * Expected results are Restaurant A and Restaurant B. */
        val expectedNames = List(
          "Restaurant A",
          "Restaurant B"
        )

        val expected = expectedNames.map { name =>
          List(ResultCell.Text(name))
        }

        assertEquals(answer.rows.map(_.take(1)), expected)

      case Left(error) =>
        fail(s"Failed to load CSV: $error")
  }

  test("Q2 calculates mean cost from CSV records") {
    val result = CsvLoader.loadOrders(
      "src/test/resources/fixtures/repeat_orders.csv"
    )

    result match
      case Right(data) =>
        val answer = new Q2().run(data.orders)

        /** Chinese = (20 + 10) / 2 = 15.
         * Italian = 15 / 1 = 15.
         * Chinese comes before Italian alphabetically. */
        val expected = AnalysisResult(List(
          List(
            ResultCell.Text("Chinese"),
            ResultCell.Decimal(15.0)
          ),
          List(
            ResultCell.Text("Italian"),
            ResultCell.Decimal(15.0)
          )
        ))

        assertEquals(answer, expected)

      case Left(error) =>
        fail(s"Failed to load CSV: $error")
  }

  test("Q4 calculates repeat rate from CSV records") {
    val result = CsvLoader.loadOrders(
      "src/test/resources/fixtures/repeat_orders.csv"
    )

    result match
      case Right(data) =>
        val answer = new Q4().run(data.orders)

        /** There are 2 distinct customers.
         C1 ordered on Weekday and Weekend.
         C2 ordered only on Weekday.
         Repeat rate = (1 / 2) * 100 = 50%. */
        val expected = AnalysisResult(List(
          List(
            ResultCell.Text("repeat_rate"),
            ResultCell.Decimal(50.0)
          )
        ))

        assertEquals(answer, expected)

      case Left(error) =>
        fail(s"Failed to load CSV: $error")
  }

  test("CSV loader preserves quoted restaurant names") {
    val result = CsvLoader.loadOrders(
      "src/test/resources/fixtures/messy.csv"
    )

    result match
      case Right(data) =>
        val names = data.orders.map(_.restaurantName)

        /** Commas inside quotes belong to the restaurant name. */
        assert(names.contains("Pizza, Pasta and More"))

        /** Doubled quotes represent one quotation mark. */
        assert(names.contains("Pizza \"Deluxe\""))

        /** Quoted line breaks are part of the restaurant name. */
        assert(names.exists { name =>
          name.replace("\r\n", "\n") == "Pizza\nHouse"
        })

      case Left(error) =>
        fail(s"Failed to load CSV: $error")
  }

  test("CSV loader rejects an exact duplicate record") {
    val result = CsvLoader.loadOrders(
      "src/test/resources/fixtures/messy.csv"
    )

    result match
      case Right(data) =>
        /** Customer 101 has an identical record twice.
         Only the first record should be accepted. */
        val count = data.orders.count { order =>
          order.customerId == "101"
        }

        assertEquals(count, 1)

        /** Check that the duplicate error was recorded. */
        assert(data.errors.exists {
          case a2.model.DuplicateRecord(_) => true
          case _ => false
        })

      case Left(error) =>
        fail(s"Failed to load CSV: $error")
  }


