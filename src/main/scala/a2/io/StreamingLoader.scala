package a2.io

import a2.model.*
import scala.io.Source
import scala.util.{Using, Try}

/** Reads CSV orders one record at a time */
object StreamingLoader:

  /** Processes orders without loading the entire file */
  def readOrders[A](path: String, initial: A)(process: (A, Order) => A): Either[ParseError, A] =

    /** Open the file and close it after processing */
    val fileResult: Try[Either[ParseError, A]] =
      Using(Source.fromFile(path, "UTF-8")) { source =>

      val chars = source.iterator.buffered

      if !chars.hasNext then
        Left(MalformedCsvRecord("Missing CSV header"))
      else
        /** Read and validate the CSV header */
        val headerRecord = CsvLoader.readNextRecord(chars)

        CsvLoader.splitCsvRecord(headerRecord) match
          case None =>
            Left(MalformedCsvRecord(headerRecord))

          case Some(header) =>
            CsvLoader.buildColumnMap(header) match
              case Left(error) =>
                Left(error)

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
      .left.map(error => FileReadError(path, error.toString))
      .flatMap(result => result)
