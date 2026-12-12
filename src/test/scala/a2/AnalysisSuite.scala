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

    /** Restaurant A = 20 + 10, Restaurant B = 15 */
    /** Result sorted in descending order */
    val expected = AnalysisResult(List(
      List(ResultCell.Text("Restaurant A"), ResultCell.Decimal(30.0)),
      List(ResultCell.Text("Restaurant B"), ResultCell.Decimal(15.0))
      )
    )

    assertEquals(result, expected)
  }

  test("Q1 sorts restaurants alphabetically when totals tie") {
    val orders = List(
      Order("C1", "Restaurant B", "Chinese", 20.0, "Weekday", 30.0),
      Order("C2", "Restaurant A", "Italian", 20.0, "Weekend", 25.0)
    )

    val result = new Q1().run(orders)

    /** Both restaurants total cost 20 but A come first because of alphabetical order */
    val expected = AnalysisResult(List(
      List(ResultCell.Text("Restaurant A"), ResultCell.Decimal(20.0)),
      List(ResultCell.Text("Restaurant B"), ResultCell.Decimal(20.0))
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

    /** Chinese avg 15, Italian avg 15 */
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

    /** Overall average delivery time = 30, only restaurant A has an avg delivery time below 30 */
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

    /** C1 orders on both weekday and weekend */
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

    /** Both customers only order within one day */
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




