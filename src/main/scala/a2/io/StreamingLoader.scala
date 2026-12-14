
package a2.io

import a2.model.*
import scala.io.Source
import scala.util.{Using, Try}

/** Reads CSV orders one record at a time. */
object StreamingLoader:

  /** Processes orders without loading the entire file. */
  def readOrders[A](
                     path: String,
                     initial: A
                   )(process: (A, Order) => A): Either[ParseError, A] =

    /** Opens the file and closes it after processing. */
    val fileResult: Try[Either[ParseError, A]] =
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
                  /** Processes records in one pass with duplicate detection. */
                  val (_, result) =
                    records.foldLeft((Set.empty[String], initial)) {
                      case ((seen, state), record) =>
                        if seen.contains(record) then
                          (seen, state)
                        else
                          CsvLoader.parseOrder(record, columnMap, header.size) match
                            case Right(order) =>
                              (seen + record, process(state, order))

                            case Left(_) =>
                              (seen, state)
                    }

                  Right(result)

      }

    fileResult.toEither
      .left.map(error => FileReadError(path, error.toString))
      .flatMap(result => result)
