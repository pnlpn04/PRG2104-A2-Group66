package a2.io
// import all accessible members from model package
import a2.model.*
import scala.io.Source
import scala.util.Using
import scala.util.Try

/** Provides methods for loading and validating CSV records. */
object CsvLoader:
  /** Converts a field into a valid finite Double. */
  def parseNumber (column: String, value: String): Either[ParseError, Double] =
    value.trim.toDoubleOption match
      case Some(number) if number.isFinite => Right(number)
      case _ => Left(InvalidNumber(column, value))

  /** Reads the contents of a CSV file safely. */
  def readText (path: String): Try[String] =
    Using(Source.fromFile(path, "UTF-8")) {
      source => source.mkString
    }

  /** Splits one CSV record while validating quoted fields. */
  def splitCsvRecord(record: String): Option[List[String]] =
    val chars = record.iterator.buffered
    var fields = List.empty[String]
    var current = ""
    var inQuotes = false
    var closedQuote = false
    var valid = true

    while chars.hasNext && valid do
      val ch = chars.next()

      if inQuotes then
        if ch == '"' then
          if chars.hasNext && chars.head == '"' then
            current = current + chars.next()
          else
            inQuotes = false
            closedQuote = true
        else
          current = current + ch

      else if ch == ',' then
        fields = current :: fields
        current = ""
        closedQuote = false

      else if closedQuote then
        valid = false

      else if ch == '"' then
        if current.isEmpty then
          inQuotes = true
        else
          valid = false

      else if ch == '\n' || ch == '\r' then
        valid = false

      else
        current = current + ch

    if inQuotes || !valid then None
    else Some((current :: fields).reverse)


  /** Reads one complete CSV record from a character iterator. */
  private def readNextRecord(
                              chars: scala.collection.BufferedIterator[Char]
                            ): String =
    var record = List.empty[Char]
    var inQuotes = false
    var atFieldStart = true
    var finished = false

    while chars.hasNext && !finished do
      val ch = chars.next()

      if !inQuotes && (ch == '\n' || ch == '\r') then
        if ch == '\r' && chars.hasNext && chars.head == '\n' then
          val _ = chars.next()

        finished = true

      else
        record = ch :: record

        if inQuotes then
          if ch == '"' then
            if chars.hasNext && chars.head == '"' then
              record = chars.next() :: record
            else
              inQuotes = false

        else if ch == '"' && atFieldStart then
          inQuotes = true
          atFieldStart = false

        else
          atFieldStart = ch == ','

    record.reverse.mkString


  /** Separates CSV text into complete records. */
  def splitCsvRecords (text: String): List[String] =
    val chars = text.iterator.buffered
    var records = List.empty[String]

    while chars.hasNext do
      records = readNextRecord(chars) :: records

    records.reverse

  private val RequiredColumns = List("customer_id", "restaurant_name", "cuisine_type", "cost_of_the_order", "day_of_the_week", "delivery_time")

  /** Maps CSV column names to their positions. */
  def buildColumnMap (header: List[String]): Either[ParseError, Map[String, Int]] =
    val columnMap = header.zipWithIndex.toMap

    RequiredColumns.find(column => !columnMap.contains(column)) match
      case Some(column) => Left(MissingField(column))
      case None => Right(columnMap)

  /** Retrieves a required field and checks that it is not empty. */
  def getRequiredField (fields: List[String], columnMap: Map[String, Int], column: String): Either[ParseError, String] =
    columnMap.get(column).flatMap(index => fields.lift(index)) match
      case Some(value) if value.trim.nonEmpty => Right(value.trim)
      case _ => Left(MissingField(column))

  /** Parses and validates a CSV record into an Order object. */
  def parseOrder (record: String, columnMap: Map[String, Int], expectedColumnCount: Int): Either[ParseError, Order] =
    splitCsvRecord(record) match
      case None =>
        Left(MalformedCsvRecord(record))

      case Some(fields) if fields.size != expectedColumnCount =>
        Left(WrongColumnCount(expectedColumnCount, fields.size))

      case Some(fields) =>
        for
          customerId <- getRequiredField(fields, columnMap, "customer_id")
          restaurantName <- getRequiredField(fields, columnMap, "restaurant_name")
          cuisineType <- getRequiredField(fields, columnMap, "cuisine_type")
          costText <- getRequiredField(fields, columnMap, "cost_of_the_order")
          costOfTheOrder <- parseNumber("cost_of_the_order", costText)
          dayOfTheWeek <- getRequiredField(fields, columnMap, "day_of_the_week")
          deliveryText <- getRequiredField(fields, columnMap, "delivery_time")
          deliveryTime <- parseNumber("delivery_time", deliveryText)
        yield Order(customerId, restaurantName, cuisineType, costOfTheOrder, dayOfTheWeek, deliveryTime)

  /** Parses CSV text and collects valid orders and errors. */
  def parseDataset(text: String): Either[ParseError, LoadResult] =
    val records = splitCsvRecords(text).filter(_.trim.nonEmpty)

    records match
      case Nil =>
        Left(MalformedCsvRecord("Missing CSV header"))

      case headerRecord :: dataRecords =>
        splitCsvRecord(headerRecord) match
          case None =>
            Left(MalformedCsvRecord(headerRecord))

          case Some(header) =>
            buildColumnMap(header).map { columnMap =>
              val initial = (Set.empty[String], List.empty[Order], List.empty[ParseError])

              val (_, orders, errors) =
                dataRecords.foldLeft(initial) {
                  case ((seen, accepted, rejected), record) =>
                    if seen.contains(record) then
                      (seen, accepted, DuplicateRecord(record) :: rejected)
                    else
                      parseOrder(record, columnMap, header.size) match
                        case Right(order) =>
                          (seen + record, order :: accepted, rejected)

                        case Left(error) =>
                          (seen, accepted, error :: rejected)
                }

              LoadResult(orders.reverse, errors.reverse)
            }

  /** Loads and validates orders from a CSV file. */
  def loadOrders(path: String): Either[ParseError, LoadResult] =
    readText(path).toEither
      .left.map(error => FileReadError(path, error.toString))
      .flatMap(text => parseDataset(text))


