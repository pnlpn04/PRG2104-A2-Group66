package a2.io

import a2.model.Order
import scala.io.Source
import scala.util.Using

/** Reads CSV orders one record at a time */
object StreamingLoader:

  /** Processes orders without loading the entire file */
  def readOrders[A](
                     path: String,
                     initial: A
                   )(process: (A, Order) => A): Either[String, A] =

    /** Open the file and close it after processing */
    val fileResult = Using(Source.fromFile(path, "UTF-8")) { source =>

      val chars = source.iterator.buffered

      if !chars.hasNext then
        Left("Missing CSV header")
      else
        /** Read and validate the CSV header */
        val headerRecord = CsvLoader.readNextRecord(chars)

        CsvLoader.splitCsvRecord(headerRecord) match
          case None =>
            Left("Invalid CSV header")

          case Some(header) =>
            CsvLoader.buildColumnMap(header) match
              case Left(error) =>
                Left(error.toString)

              case Right(columnMap) =>
                /** Read each CSV record only once */
                val records = Iterator.continually {
                  if chars.hasNext then
                    Some(CsvLoader.readNextRecord(chars))
                  else
                    None
                }.takeWhile(_.nonEmpty).flatten

                /** Process records in a single pass */
                val result = records.foldLeft(initial) {
                  (state, record) =>
                    if record.trim.isEmpty then
                      state
                    else
                      CsvLoader.parseOrder(record, columnMap, header.size) match
                        case Right(order) =>
                          process(state, order)

                        case Left(_) =>
                          state
                }

                Right(result)
    }

    fileResult.toEither
      .left.map(error => error.toString)
      .flatMap(result => result)
