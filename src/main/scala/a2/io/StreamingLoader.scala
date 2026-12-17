package a2.io

import a2.model.*
import scala.io.Source
import scala.util.{Using, Try}

/** Reads CSV orders one record at a time. */
object StreamingLoader:

  /** Processes orders and returns the final state. */
  def readOrders[A](path: String, initial: A)(process: (A, Order) => A): Either[ParseError, A] =

    readOrdersWithQuality(path, initial)(process).map(_.state)

  /** Processes orders and returns the state with data quality counts. */
  def readOrdersWithQuality[A](
                                path: String,
                                initial: A
                              )(process: (A, Order) => A): Either[ParseError, StreamingResult[A]] =

    /** Opens the file and closes it after processing. */
    val fileResult: Try[Either[ParseError, StreamingResult[A]]] =
      Using(Source.fromFile(path, "UTF-8")) { source =>

        val chars = source.iterator.buffered

        /** Reads records and skips blank lines. */
        val records = Iterator.continually {
          if chars.hasNext then
            Some(CsvLoader.readNextRecord(chars))
          else
            None
        }.takeWhile(_.nonEmpty).flatten.filter(_.trim.nonEmpty)

        if !records.hasNext then
          Left(MalformedCsvRecord("Missing CSV header"))
        else
          /** Reads and checks the CSV header. */
          val headerRecord = records.next()

          CsvLoader.splitCsvRecord(headerRecord) match
            case None =>
              Left(MalformedCsvRecord(headerRecord))

            case Some(header) =>
              CsvLoader.buildColumnMap(header) match
                case Left(error) =>
                  Left(error)

                case Right(columnMap) =>

                  // ai-assisted: #2 (E)
                  // ai-assisted: #6 (R)
                  /** Processes records in one pass with duplicate detection. */
                  val (seen, result, rejected) =
                    records.foldLeft((Set.empty[String], initial, 0)) {
                      case ((seen, state, rejected), record) =>

                        if seen.contains(record) then
                          (seen, state, rejected + 1)
                        else
                          CsvLoader.parseOrder(record, columnMap, header.size) match
                            case Right(order) =>
                              (seen + record, process(state, order), rejected)

                            case Left(_) =>
                              (seen, state, rejected + 1)
                    }

                  Right(StreamingResult(result, seen.size, rejected))
      }

    fileResult.toEither
      .left.map(error => FileReadError(path, error.toString))
      .flatMap(result => result)
